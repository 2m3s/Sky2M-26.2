package com.epic60869.sky2m.features.misc.chat;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.core.Sky2MChat;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.epic60869.sky2m.features.misc.system.ServerInfo;

/**
 * Lets party members run !warp, !allinvite, !pt, !promote and Odin's !f1-!f7, !m1-!m7 and !t1-!t5, and answers !fps,
 * !ping and !tps. The leader commands are always tried, never held back because Sky2M thinks someone else leads: if
 * you don't lead, Hypixel says "You are not this party's leader!" instead of the command silently doing nothing (the
 * leader is guessed from party messages, which can be wrong). The answers to !fps, !ping and !tps work (Odin's ChatCommands, https://github.com/odtheking/Odin, BSD-3-Clause)
 * whoever is leader. Leadership is tracked from Hypixel's party messages. SBO's party commands
 * (https://github.com/SkyblockOverhaul/SBO, Apache-2.0) add !demote, !carrot, !time and the Diana ones (!chim, !since,
 * !profit, ...; see {@link com.epic60869.sky2m.features.combat.DianaPartyCommands}). !dt stops Auto Requeue and
 * !missing lists the dungeon classes nobody in the party plays. !reinv reads /p list, disbands and invites everyone back
 * in one /p command.
 */
public final class PartyCommands {
    // (?:[^\w\s\[]+ )? skips a Hypixel emblem (☘, ☣, ...) before a name: "Party > [MVP++] ☘ Name: !warp".
    private static final RepoPattern PARTY_CHAT = RepoPattern.of("misc.chat.PartyCommands.PARTY_CHAT", "^Party > (?:\\[[^]]+] )?(?:[^\\w\\s\\[]+ )?(?<name>\\w+)[^:]*: !(?<command>\\w+)(?: +(?:[^\\w\\s\\[]+ )?(?<arg>\\S+))?(?<more> +\\S.*?)?\\s*$");
    private static final RepoPattern INVITED = RepoPattern.of("misc.chat.PartyCommands.INVITED", "^(?:\\[[^]]+] )?(?:[^\\w\\s\\[]+ )?(?<me>\\w+) invited (?:\\[[^]]+] )?(?:[^\\w\\s\\[]+ )?\\w+ to the party!");
    private static final RepoPattern TRANSFERRED = RepoPattern.of("misc.chat.PartyCommands.TRANSFERRED", "^The party was transferred to (?:\\[[^]]+] )?(?:[^\\w\\s\\[]+ )?(?<name>\\w+)");
    private static final RepoPattern JOINED_OTHER = RepoPattern.of("misc.chat.PartyCommands.JOINED_OTHER", "^You have joined (?:\\[[^]]+] )?(?:[^\\w\\s\\[]+ )?(?<name>\\w+)'s? party!");
    private static final RepoPattern LEADER_LIST = RepoPattern.of("misc.chat.PartyCommands.LEADER_LIST", "^Party Leader: (?:\\[[^]]+] )?(?:[^\\w\\s\\[]+ )?(?<name>\\w+)");
    // Who's in the party, for "!pt nix" -> NixJussid: joins, leaves, kicks, /p list and the list when you join.
    private static final String PLAYER = "(?:\\[[^]]+] )?(?:[^\\w\\s\\[]+ )?(?<name>\\w+)";
    private static final Pattern MEMBER_JOINED = Pattern.compile("^" + PLAYER + " joined the party\\.");
    private static final Pattern MEMBER_LEFT = Pattern.compile("^" + PLAYER + " (?:has left the party|has been removed from the party|was removed from your party because they disconnected)");
    private static final RepoPattern MEMBER_LIST = RepoPattern.of("misc.chat.PartyCommands.MEMBER_LIST", "^(?:Party (?:Leader|Moderators|Members): |You'll be partying with: )(?<names>.+)$");
    private static final RepoPattern LIST_NAME = RepoPattern.of("misc.chat.PartyCommands.LIST_NAME", "(?:\\[[^]]+] )?(?:[^\\w\\s\\[]+ )?(?<name>\\w{1,16})");
    /** A kick you send ("/p kick Name", the [KICK] buttons, auto kick), to tell your kicks from a moderator's. */
    private static final RepoPattern KICK_COMMAND = RepoPattern.of("misc.chat.PartyCommands.KICK_COMMAND", "^(?:p|party) kick (?<name>\\w{1,16})\\b", Pattern.CASE_INSENSITIVE);
    /** How long after sending a kick Hypixel's "has been removed from the party" still counts as yours. */
    private static final long KICK_CONFIRM_MS = 10_000L;

    private static final RepoPattern INSTANCE = RepoPattern.of("misc.chat.PartyCommands.INSTANCE", "([fmt])([1-7])");
    private static final String[] FLOORS = {"ENTRANCE", "ONE", "TWO", "THREE", "FOUR", "FIVE", "SIX", "SEVEN"};
    private static final String[] KUUDRA = {"NORMAL", "HOT", "BURNING", "FIERY", "INFERNAL"};

    /** Hypixel says "Woah slow down" to chat sent this soon after your last message. */
    private static final long SEND_GAP_MS = 1_200L;
    /** Like Odin, answer a moment after the ! message, not in the same tick. */
    private static final long REPLY_DELAY_MS = 250L;

    /** SBO's !carrot answers. */
    private static final List<String> CARROT = List.of("As I see it, Carrot", "It is Carrot", "It is decidedly Carrot",
        "Most likely Carrot", "Outlook Carrot", "Signs point to Carrot", "Without a Carrot", "Yes - Carrot", "Carrot - definitely",
        "You may rely on Carrot", "Ask Carrot later", "Carrot predict now", "Concentrate and ask Carrot ",
        "Don't count on it - Carrot 2024", "My reply is Carrot", "My sources say Carrot", "Outlook not so Carrot", "Very Carrot");

    private record Pending(String command, long at) {}

    private static String leader;
    /** Party members seen in party messages (not you), in the case Hypixel shows them. */
    private static final Set<String> members = new LinkedHashSet<>();
    /** A leader command that came while the leader was unknown, run if /p list shows you lead. */
    private static Pending afterLeaderKnown;
    private static long lastCommand;
    private static long lastSent;
    /** Commands waiting to be sent, one at a time so Hypixel doesn't say "Woah slow down". */
    private static final Deque<Pending> pending = new ArrayDeque<>();
    /** Lower-case name -> when you sent a kick for them. */
    private static final Map<String, Long> sentKicks = new ConcurrentHashMap<>();
    private static final List<Consumer<String>> joinListeners = new CopyOnWriteArrayList<>();
    private static final List<Consumer<String>> kickListeners = new CopyOnWriteArrayList<>();

    /** !missing and !reinv: the names /p list has shown so far (you too), or null when nobody asked. */
    private static Set<String> listed;
    /** What the /p list is for: !missing answers, !reinv disbands and invites everyone back. */
    private static boolean missingWanted, reinviteWanted;
    private static long missingAsked;
    private static long lastListLine;
    /** How long /p list gets to answer, and how long after its last line the list counts as complete. */
    private static final long LIST_WAIT_MS = 800L;
    private static final long LIST_SETTLE_MS = 150L;
    private static final String LIST_COMMAND = "party list";
    /** !reinv's invite in the queue: worked out when it's sent, leaving out anyone who invited you since the disband. */
    private static final String REINVITE_COMMAND = "\u0000reinvite";
    private static final Pattern INVITED_YOU = Pattern.compile("(?m)^" + PLAYER + " has invited you to join");
    /** !reinv: who to invite back, and who has invited you since the disband (lower case). */
    private static List<String> reinviting = List.of();
    private static final Set<String> invitedYou = new LinkedHashSet<>();
    /** How long the API gets for the classes Sky2M doesn't know; anyone slower counts as unknown. */
    private static final long LOOKUP_MS = 1_200L;

    private PartyCommands() {}

    public static void init() {
        Sky2MChat.onChat(PartyCommands::onChat);
        ClientSendMessageEvents.CHAT.register(message -> lastSent = System.currentTimeMillis());
        ClientSendMessageEvents.COMMAND.register(command -> {
            lastSent = System.currentTimeMillis();
            noteKick(command);
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            long now = System.currentTimeMillis();
            if (listed != null && (lastListLine > 0 ? now - lastListLine >= LIST_SETTLE_MS : now - missingAsked >= LIST_WAIT_MS)) finishList();
            Pending next = pending.peek();
            if (next == null || now < next.at() || now < lastSent + SEND_GAP_MS) return;
            pending.poll();
            if (next.command().equals(REINVITE_COMMAND)) {
                sendReinvite(mc);
                return;
            }
            boolean list = next.command().equals(LIST_COMMAND) && listed != null;
            if (mc.getConnection() != null) mc.getConnection().sendCommand(next.command());
            else if (list) listed = null;
            // The wait for /p list's answer starts once it's sent.
            if (list) missingAsked = now;
        });
    }

    private static String me() {
        return Minecraft.getInstance().getUser().getName();
    }

    private static void onChat(Sky2MChat.Message message) {
        String text = message.text();
        Matcher m;
        trackMembers(text);
        if ((m = INVITED_YOU.matcher(text)).find()) invitedYou.add(m.group("name").toLowerCase(Locale.ROOT));
        if ((m = INVITED.matcher(text)).find() && m.group("me").equalsIgnoreCase(me())) leader = me();
        else if ((m = TRANSFERRED.matcher(text)).find()) leader = m.group("name");
        else if ((m = JOINED_OTHER.matcher(text)).find()) leader = m.group("name");
        else if ((m = LEADER_LIST.matcher(text)).find()) {
            leader = m.group("name");
            onLeaderKnown();
        }
        else if (text.equals("You left the party.") || text.endsWith("has disbanded the party!")
            || text.startsWith("You have been kicked from the party") || text.equals("The party was disbanded because all invites expired and the party was empty.")) {
            leader = null;
            members.clear();
        }

        Sky2MConfig c = Sky2MConfig.current();
        if (c == null) return;
        FeatureConfigs.PartyCommands config = c.misc.partyCommands;
        if (!config.enabled || !(m = PARTY_CHAT.matcher(text)).find()) return;
        String sender = m.group("name");
        String command = m.group("command").toLowerCase(Locale.ROOT);
        String arg = m.group("arg");
        // Like SBO, a command with more words after it than it takes isn't one.
        if (m.group("more") != null) return;
        if (!sender.equalsIgnoreCase(me())) addMember(sender);

        if (config.diana) {
            // A short list: a party message over 256 characters gets you disconnected.
            String diana = command.equals("help") ? "Diana: !chim !inq !king !manti !sphinx !relic !stick !core !wool !mobs !burrows !profit !since <drop/mob>"
                : com.epic60869.sky2m.features.combat.DianaPartyCommands.reply(command, arg, me());
            if (diana != null) {
                run("pc " + diana);
                return;
            }
        }

        // Anyone in the party (you too) can ask these, like Odin's chat commands.
        String reply = switch (command) {
            case "fps" -> config.fps ? "Current FPS: " + ServerInfo.fps() : null;
            case "ping" -> {
                Integer ping = ServerInfo.ping();
                yield config.ping ? "Current Ping: " + (ping == null ? "?" : ping) + "ms" : null;
            }
            case "tps" -> {
                Double tps = ServerInfo.tps();
                yield config.tps ? "Current TPS: " + (tps == null ? "?" : String.format(Locale.ROOT, "%.1f", tps)) : null;
            }
            case "carrot", "c" -> config.carrot ? CARROT.get(ThreadLocalRandom.current().nextInt(CARROT.size())) : null;
            case "time" -> config.time ? LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) : null;
            case "dt", "downtime" -> config.downtime ? com.epic60869.sky2m.features.dungeons.AutoRequeue.downtime(sender) : null;
            case "missing" -> {
                if (config.missing) askList(false);
                yield null;
            }
            case "reinv", "reinvite" -> {
                if (config.reinvite) askList(true);
                yield null;
            }
            default -> null;
        };
        if (reply != null) {
            run("pc " + reply);
            return;
        }

        // Your own !warp, !allinvite and !f7 work too (like Odin); transferring or promoting yourself doesn't.
        boolean self = sender.equalsIgnoreCase(me());
        // One !kick in a hundred from someone else, while you lead, kicks them instead.
        if ((command.equals("kick") || command.equals("k")) && config.kick && arg != null && !self && me().equalsIgnoreCase(leader)
            && ThreadLocalRandom.current().nextInt(100) == 0) {
            partyChat("The !kick backfired! Bye " + sender + "!");
            run("party kick " + sender);
            return;
        }
        String toRun = switch (command) {
            case "warp", "w" -> config.warp ? "party warp" : null;
            case "allinvite", "allinv" -> config.allInvite ? "party settings allinvite" : null;
            // "!pt Name" transfers to Name (yours too); "!pt" and "!ptme" to whoever asked. A name can be just the
            // start of one: "!pt nix" transfers to NixJussid.
            case "pt", "transfer" -> config.transfer && (arg != null || !self) ? playerCommand("party transfer ", arg == null ? sender : arg) : null;
            case "ptme" -> config.transfer && !self ? "party transfer " + sender : null;
            case "promote" -> config.promote && (arg != null || !self) ? playerCommand("party promote ", arg == null ? sender : arg) : null;
            case "demote" -> config.promote && (arg != null || !self) ? playerCommand("party demote ", arg == null ? sender : arg) : null;
            // "!kick nix" / "!k nix" kicks NixJussid; "!kick" / "!k" alone kicks whoever sent it. Never you.
            case "kick", "k" -> config.kick ? kickCommand(arg, sender) : null;
            default -> instance(config, command);
        };
        if (toRun == null) return;
        // Always tried: Hypixel answers "You are not this party's leader!" when you aren't.
        run(toRun);
    }

    private static void trackMembers(String text) {
        Matcher m;
        if ((m = MEMBER_JOINED.matcher(text)).find()) {
            String name = m.group("name");
            addMember(name);
            if (!name.equalsIgnoreCase(me())) for (Consumer<String> listener : joinListeners) listener.accept(name);
        } else if ((m = MEMBER_LEFT.matcher(text)).find()) {
            String name = m.group("name");
            members.removeIf(n -> n.equalsIgnoreCase(name));
            if (text.contains("has been removed from the party") && kickedByYou(name)) {
                for (Consumer<String> listener : kickListeners) listener.accept(name);
            }
        } else if ((m = TRANSFERRED.matcher(text)).find()) addMember(m.group("name"));
        else if ((m = JOINED_OTHER.matcher(text)).find()) {
            members.clear();
            addMember(m.group("name"));
        } else if ((m = MEMBER_LIST.matcher(text)).find()) {
            // "[MVP+] Nix ● [VIP] Steve ●" or "You'll be partying with: [MVP+] Nix, Steve"
            for (String part : m.group("names").split("●|, ")) {
                Matcher n = LIST_NAME.matcher(part.trim());
                if (!n.find()) continue;
                addMember(n.group("name"));
                if (listed != null) listed.add(n.group("name"));
            }
            if (listed != null) lastListLine = System.currentTimeMillis();
        }
    }

    /** Called with the name of everyone who joins your party ("Name joined the party."), not you. */
    public static void onMemberJoined(Consumer<String> listener) {
        joinListeners.add(listener);
    }

    /**
     * Called when Hypixel says someone "has been removed from the party" after you sent a kick for them (or while you
     * lead), so a kick that failed or a moderator's kick isn't counted as yours.
     */
    public static void onMemberKicked(Consumer<String> listener) {
        kickListeners.add(listener);
    }

    private static void noteKick(String command) {
        Matcher m = KICK_COMMAND.matcher(command.startsWith("/") ? command.substring(1) : command);
        if (m.find()) sentKicks.put(m.group("name").toLowerCase(Locale.ROOT), System.currentTimeMillis());
    }

    private static boolean kickedByYou(String name) {
        Long sent = sentKicks.remove(name.toLowerCase(Locale.ROOT));
        return sent != null && System.currentTimeMillis() - sent <= KICK_CONFIRM_MS || me().equalsIgnoreCase(leader);
    }

    /** The party members Sky2M knows of (not you), for Best Friends. */
    public static java.util.List<String> members() {
        return java.util.List.copyOf(members);
    }

    /** The party leader's name if known (it may be you), else null. */
    public static String leader() {
        return leader;
    }

    private static void addMember(String name) {
        if (name == null || name.equalsIgnoreCase(me())) return;
        members.removeIf(n -> n.equalsIgnoreCase(name));
        members.add(name);
    }

    /**
     * The command for the party member a typed name means: the exact name, else the one member whose name starts
     * with it ("nix" -> NixJussid). Null when it would kick you or several members match (said in party chat); the
     * name as typed when no member matches (Hypixel then says who it couldn't find).
     */
    /**
     * !kick / !k: the player named after it ({@link #playerCommand}), or with no name the one who sent it. Null when
     * that would kick you (your own "!k" with no name).
     */
    public static String kickCommand(String arg, String sender) {
        if (arg != null) return playerCommand("party kick ", arg);
        return sender.equalsIgnoreCase(me()) ? null : "party kick " + sender;
    }

    private static String playerCommand(String command, String typed) {
        boolean kick = command.equals("party kick ");
        if (typed.equalsIgnoreCase(me())) return kick ? null : command + me();
        for (String member : members) if (member.equalsIgnoreCase(typed)) return command + member;
        String start = typed.toLowerCase(Locale.ROOT);
        List<String> matches = members.stream().filter(n -> n.toLowerCase(Locale.ROOT).startsWith(start)).toList();
        if (matches.size() == 1) return command + matches.getFirst();
        if (matches.size() > 1) {
            run("pc More than one player starts with " + typed + ": " + String.join(", ", matches));
            return null;
        }
        // Never kick yourself by the start of your name ("!kick 2m" when you're 2m3s).
        if (kick && me().toLowerCase(Locale.ROOT).startsWith(start)) return null;
        return command + typed;
    }

    /** Called when "Party Leader:" says who leads: runs the command that was waiting for it, if you lead. */
    private static void onLeaderKnown() {
        Pending waiting = afterLeaderKnown;
        afterLeaderKnown = null;
        if (waiting == null || System.currentTimeMillis() - waiting.at() > 8_000L || !me().equalsIgnoreCase(leader)) return;
        long now = System.currentTimeMillis();
        lastCommand = now;
        Minecraft.getInstance().execute(() -> pending.add(new Pending(waiting.command(), now + REPLY_DELAY_MS)));
    }

    /**
     * !missing and !reinv: sends /p list, so the answer goes by who's in the party now (a kicked player isn't listed,
     * so their class counts as missing). The list is read by {@link #trackMembers} and used in {@link #finishList}.
     */
    private static void askList(boolean reinvite) {
        if (reinvite) reinviteWanted = true;
        else missingWanted = true;
        if (listed != null) return;
        listed = new LinkedHashSet<>();
        // Not timed out before it's sent: the tick sets this when /p list goes.
        missingAsked = Long.MAX_VALUE;
        lastListLine = 0;
        // First in the queue, but a chat gap after your own !reinv: sent straight away it got "Woah slow down".
        Minecraft.getInstance().execute(() -> pending.addFirst(new Pending(LIST_COMMAND, 0)));
    }

    private static void finishList() {
        Set<String> names = listed;
        listed = null;
        boolean missing = missingWanted, reinvite = reinviteWanted;
        missingWanted = reinviteWanted = false;
        if (missing) finishMissing(names);
        if (reinvite) finishReinvite(names);
    }

    /**
     * !reinv once /p list has answered: disbands and invites everyone it listed back with one "/p A B C". Only while
     * the list shows you lead (disbanding someone else's party fails, and the invites would go to their party).
     */
    private static void finishReinvite(Set<String> names) {
        if (reinviteCommand(names, me()) == null || !me().equalsIgnoreCase(leader)) return;
        long now = System.currentTimeMillis();
        lastCommand = now;
        reinviting = List.copyOf(names);
        invitedYou.clear();
        // Sent from the tick, the invite a chat gap after the disband.
        pending.add(new Pending("party disband", now + REPLY_DELAY_MS));
        pending.add(new Pending(REINVITE_COMMAND, now + REPLY_DELAY_MS));
    }

    /**
     * !reinv's "/p A B C". Anyone who invited you since the disband is left out: inviting them back would accept their
     * invite and put you in their party.
     */
    private static void sendReinvite(Minecraft mc) {
        String invite = reinviteCommand(reinviting, me(), invitedYou);
        List<String> skipped = reinviting.stream().filter(n -> invitedYou.contains(n.toLowerCase(Locale.ROOT))).toList();
        if (!skipped.isEmpty()) com.epic60869.sky2m.sim.util.ModChat.send("S2M", com.epic60869.sky2m.sim.util.ModChat.text(
            "Not reinviting " + String.join(", ", skipped) + ": they invited you, and inviting them back would join their party."));
        reinviting = List.of();
        if (invite != null && mc.getConnection() != null) mc.getConnection().sendCommand(invite);
    }

    /** "p A B C": everyone the party list showed except you, or null when nobody else is in it. */
    public static String reinviteCommand(java.util.Collection<String> names, String me) {
        return reinviteCommand(names, me, Set.of());
    }

    /** {@link #reinviteCommand(java.util.Collection, String)} leaving out the lower-case names in {@code skip}. */
    public static String reinviteCommand(java.util.Collection<String> names, String me, Set<String> skip) {
        List<String> others = names.stream().filter(n -> !n.equalsIgnoreCase(me) && !skip.contains(n.toLowerCase(Locale.ROOT))).distinct().toList();
        return others.isEmpty() ? null : "p " + String.join(" ", others);
    }

    /**
     * Once /p list has answered: each member's class from their Party Finder join or the dungeon tab list (more up to
     * date), else their selected class from the API, looked up together. Without a list, what Sky2M already knows.
     */
    private static void finishMissing(Set<String> names) {
        if (names.isEmpty()) {
            run("pc " + missingClasses());
            return;
        }
        String mine = com.epic60869.sky2m.features.dungeons.DupeClass.myClass();
        List<java.util.concurrent.CompletableFuture<String>> classes = new java.util.ArrayList<>();
        for (String name : names) {
            boolean self = name.equalsIgnoreCase(me());
            String known = self ? (mine.isEmpty() ? null : mine) : com.epic60869.sky2m.features.dungeons.DupeClass.classOf(name);
            classes.add(known != null ? java.util.concurrent.CompletableFuture.completedFuture(known)
                : com.epic60869.sky2m.features.dungeons.DupeClass.selectedClass(name).exceptionally(e -> null)
                    .completeOnTimeout(null, LOOKUP_MS, java.util.concurrent.TimeUnit.MILLISECONDS));
        }
        java.util.concurrent.CompletableFuture.allOf(classes.toArray(java.util.concurrent.CompletableFuture[]::new)).thenRun(() -> {
            List<String> found = classes.stream().map(java.util.concurrent.CompletableFuture::join).toList();
            long unknown = found.stream().filter(java.util.Objects::isNull).count();
            List<String> missing = com.epic60869.sky2m.features.dungeons.DupeClass.missing("", found.stream().filter(java.util.Objects::nonNull).toList());
            Minecraft.getInstance().execute(() -> run("pc " + answer(missing, unknown)));
        });
    }

    /** !missing without /p list: the classes nobody plays, with how many teammates' classes aren't known yet. */
    private static String missingClasses() {
        List<String> missing = com.epic60869.sky2m.features.dungeons.DupeClass.missing();
        long unknown = members.stream().filter(n -> !com.epic60869.sky2m.features.dungeons.DupeClass.knowsClass(n)).count();
        return answer(missing, unknown);
    }

    private static String answer(List<String> missing, long unknown) {
        String answer = missing.isEmpty() ? "No missing classes!" : "Missing: " + String.join(", ", missing);
        return unknown > 0 ? answer + " (" + unknown + " player" + (unknown == 1 ? "'s" : "s'") + " class unknown)" : answer;
    }

    /** !f1-!f7, !m1-!m7 and !t1-!t5: Hypixel's /joininstance for that floor or tier (Odin's queue commands). */
    private static String instance(FeatureConfigs.PartyCommands config, String command) {
        Matcher m = INSTANCE.matcher(command);
        if (!m.matches()) return null;
        int n = Integer.parseInt(m.group(2));
        return switch (m.group(1)) {
            case "f" -> config.floors ? "joininstance CATACOMBS_FLOOR_" + FLOORS[n] : null;
            case "m" -> config.masterFloors ? "joininstance MASTER_CATACOMBS_FLOOR_" + FLOORS[n] : null;
            default -> config.kuudra && n <= 5 ? "joininstance KUUDRA_" + KUUDRA[n - 1] : null;
        };
    }

    private static void run(String command) {
        // Small cooldown so a spammed command is only run once.
        if (System.currentTimeMillis() - lastCommand <= 1500) return;
        long now = System.currentTimeMillis();
        lastCommand = now;
        // Sent from the tick, once it's been long enough since the last message you sent.
        Minecraft.getInstance().execute(() -> pending.add(new Pending(command, now + REPLY_DELAY_MS)));
    }

    /** Whether you might lead the party: true unless party messages showed someone else leads. */
    public static boolean maybeLeader() {
        return leader == null || leader.equalsIgnoreCase(me());
    }

    /** Sends a command through the same queue, so it doesn't trip Hypixel's "slow down". */
    public static void queueCommand(String command) {
        long now = System.currentTimeMillis();
        noteKick(command);
        Minecraft.getInstance().execute(() -> pending.add(new Pending(command, now + 300)));
    }

    /** Says something in party chat, queued behind anything else waiting to be sent (Diana drop announcements). */
    public static void partyChat(String message) {
        long now = System.currentTimeMillis();
        Minecraft.getInstance().execute(() -> pending.add(new Pending("pc " + message, now)));
    }
}
