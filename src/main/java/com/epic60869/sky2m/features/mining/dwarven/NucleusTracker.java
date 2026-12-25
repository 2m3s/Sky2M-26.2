package com.epic60869.sky2m.features.mining.dwarven;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.custom.RepoItems;
import com.epic60869.sky2m.features.misc.items.SackTracker;
import com.epic60869.sky2m.features.misc.profit.ProfitTracker;
import com.epic60869.sky2m.features.misc.profit.SessionTracker;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Crystal Nucleus run tracker, ported from SkyHanni's CrystalNucleusApi and CrystalNucleusTracker (hannibal002/SkyHanni,
 * LGPL-2.1): the "CRYSTAL NUCLEUS LOOT BUNDLE" chat message lists the loot until the next ▬ line, each loot line starting
 * with an item icon. HOTM Exp is counted on its own, powder (what Tier 10 gets instead) as loot. Counts are kept in
 * {@code sky2m/nucleus.json}. Items are tracked by their name as shown in chat.
 *
 * <p>The message comes when the fifth crystal is placed, before the bundle is picked up at the Nucleus Vault, so its loot
 * waits in {@code pending} and is only counted (here and in /s2 session) once you pick it up: every bundle has one of
 * every Fine gemstone, so their arrival in your sacks or inventory is the pickup.
 */
public final class NucleusTracker {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String ID = "nucleus_tracker";
    private static final RepoPattern START = RepoPattern.of("mining.dwarven.NucleusTracker.START", "^\\s*CRYSTAL NUCLEUS LOOT BUNDLE.*$");
    private static final RepoPattern END = RepoPattern.of("mining.dwarven.NucleusTracker.END", "^▬{20,}$");
    /** "Flawed Ruby Gemstone x20", "Enchanted Book (Lapidary I)", "3x Jungle Key". */
    private static final RepoPattern LOOT = RepoPattern.of("mining.dwarven.NucleusTracker.LOOT", "^(?:(\\d[\\d,]*)x )?(.+?)(?: x(\\d[\\d,]*))?$");
    private static final RepoPattern BAL = RepoPattern.of("mining.dwarven.NucleusTracker.BAL", "^(?:\\[[^]]*] )?(\\w{1,16}) has obtained \\[Lvl 1] Bal!$");
    /** "+800 HOTM Exp": counted on its own, not as an item. */
    private static final RepoPattern HOTM = RepoPattern.of("mining.dwarven.NucleusTracker.HOTM", "^\\+([\\d,]+) HOTM Exp(?:erience)?$");
    private static final RepoPattern BOOK = RepoPattern.of("mining.dwarven.NucleusTracker.BOOK", "^Enchanted Book \\((.+) ([IVX]+)\\)$");
    /** The key {@link #loot} gives HOTM experience. */
    public static final String HOTM_EXP = "HOTM Exp";
    /** "+3,500 Mithril Powder": what a Heart of the Mountain Tier 10 player gets instead of the HOTM Exp. */
    private static final RepoPattern POWDER = RepoPattern.of("mining.dwarven.NucleusTracker.POWDER", "^\\+?([\\d,]+) (Mithril|Gemstone|Glacite) Powder$");

    private static final class Data {
        long runs;
        long bals;
        long hotmExp;
        Map<String, Long> loot = new LinkedHashMap<>();
        /** The loot of a bundle not picked up yet. */
        Map<String, Long> pending = new LinkedHashMap<>();
    }

    /** How many loot lines the HUD shows at once; the rest are scrolled to. */
    private static final int HUD_ROWS = 5;
    private static final List<String> ROMAN = List.of("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X");
    private static final List<String> TIERS = List.of("COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY", "MYTHIC", "DIVINE", "SPECIAL", "VERY_SPECIAL");
    private static int scroll;
    /** The pending bundle's Fine gemstones that have arrived. */
    private static final Set<String> arrived = new HashSet<>();
    private static Map<String, Integer> lastInventory;
    private static int ticks;

    private static Data data = new Data();
    private static Path file;
    private static boolean inLoop;
    private static final Map<String, Long> current = new LinkedHashMap<>();
    /** Chat lines of the loot bundle that the chat compactor still has to hide, in order. */
    private static final Deque<String> hide = new ArrayDeque<>();

    private NucleusTracker() {}

    private static boolean tracking() {
        DwarvenConfig.Nucleus c = DwarvenMining.nucleus();
        return c != null && c.tracker;
    }

    public static void init(Path configDir) {
        file = configDir.resolve("sky2m").resolve("nucleus.json");
        load();
        Sky2MChat.onChat(message -> onChat(message.text()));
        Sky2MLocation.onAreaChange(area -> {
            inLoop = false;
            current.clear();
            hide.clear();
        });
        SackTracker.onSackChange((name, delta) -> {
            if (delta > 0) gained(name);
        });
        ClientTickEvents.END_CLIENT_TICK.register(NucleusTracker::watchInventory);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof com.epic60869.sky2m.gui.Sky2MHudEditorScreen) return;
            ScreenMouseEvents.allowMouseScroll(screen).register((s, x, y, horizontal, vertical) -> !scroll(x, y, vertical));
        });
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> overlay || !hidden(message));
        Sky2MHuds.setting(ID, NucleusTracker::tracking);
        Sky2MHuds.register(ID, "Crystal Nucleus Tracker", () -> tracking() && Sky2MLocation.inCrystalHollows(), NucleusTracker::lines,
            List.of(Component.literal(" Divan's Alloy: ").withStyle(ChatFormatting.GOLD).append(Component.literal("1").withStyle(ChatFormatting.WHITE)),
                Component.literal(" Flawed Ruby Gemstone: ").withStyle(ChatFormatting.GREEN).append(Component.literal("340").withStyle(ChatFormatting.WHITE)),
                Component.literal("Crystal Nucleus Runs: ").withStyle(ChatFormatting.GRAY).append(Component.literal("12").withStyle(ChatFormatting.YELLOW))),
            8, 250);
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> {
            for (String root : Compat.COMMAND_ROOTS) {
                dispatcher.register(ClientCommands.literal(root).then(ClientCommands.literal("resetnucleus").executes(c -> {
                    data = new Data();
                    save();
                    Sky2MAlerts.chat(Component.literal("Crystal Nucleus tracker reset.").withStyle(ChatFormatting.YELLOW));
                    return 1;
                })));
            }
        });
    }

    private static boolean hidden(Component message) {
        if (hide.isEmpty()) return false;
        String text = Sky2MLocation.strip(message.getString()).trim();
        if (hide.peekFirst().equals(text)) {
            hide.removeFirst();
            return true;
        }
        return false;
    }

    private static void onChat(String raw) {
        DwarvenConfig.Nucleus c = DwarvenMining.nucleus();
        if (c == null || !(c.tracker || c.compactChat || SessionTracker.counting()) || !Sky2MLocation.inCrystalHollows()) return;
        String text = raw.trim();
        Minecraft mc = Minecraft.getInstance();

        if (START.matcher(text).matches()) {
            inLoop = true;
            current.clear();
            if (c.compactChat) hide.addLast(text);
            return;
        }
        if (c.tracker && mc.player != null) {
            Matcher bal = BAL.matcher(text);
            if (bal.matches() && bal.group(1).equalsIgnoreCase(mc.player.getGameProfile().name())) {
                data.bals++;
                save();
            }
        }
        if (!inLoop) return;

        if (END.matcher(text).matches()) {
            inLoop = false;
            if (c.compactChat) hide.addLast(text);
            finish(c);
            return;
        }
        if (c.compactChat) hide.addLast(text);
        Map.Entry<String, Long> item = loot(text);
        if (item != null) current.merge(item.getKey(), item.getValue(), Long::sum);
    }

    /**
     * One line inside the Loot Bundle as {name, amount}, or null for the "REWARDS" heading and blank lines.
     * Hypixel puts an item icon (its own glyph) in front of most lines, which is left out of the name; "+800 HOTM Exp"
     * comes back as {@link #HOTM_EXP}. Public for the game tests.
     */
    public static Map.Entry<String, Long> loot(String line) {
        String text = line.trim();
        int start = 0;
        while (start < text.length() && !Character.isLetterOrDigit(text.charAt(start)) && text.charAt(start) != '+') start++;
        text = text.substring(start).trim();
        if (text.isEmpty() || text.equalsIgnoreCase("REWARDS")) return null;
        Matcher hotm = HOTM.matcher(text);
        if (hotm.matches()) return Map.entry(HOTM_EXP, number(hotm.group(1)));
        Matcher powder = POWDER.matcher(text);
        if (powder.matches()) return Map.entry(powder.group(2) + " Powder", number(powder.group(1)));
        Matcher m = LOOT.matcher(text);
        if (!m.matches()) return null;
        String amount = m.group(1) != null ? m.group(1) : m.group(3);
        return Map.entry(m.group(2).trim(), amount == null ? 1L : number(amount));
    }

    private static long number(String digits) {
        try {
            return Long.parseLong(digits.replace(",", ""));
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private static void finish(DwarvenConfig.Nucleus c) {
        if (c.tracker || SessionTracker.counting()) hold(current);
        // The rare loot goes on the RNG HUD as soon as the Loot Bundle message is in chat; the tracker still counts it
        // only once the bundle is picked up.
        showRare(current);
        rareShown = true;
        if (c.compactChat) {
            List<String> parts = new ArrayList<>();
            for (Map.Entry<String, Long> e : current.entrySet()) {
                if (e.getKey().equals(HOTM_EXP)) parts.add("+" + String.format(Locale.US, "%,d", e.getValue()) + " " + HOTM_EXP);
                else parts.add((e.getValue() > 1 ? e.getValue() + "x " : "") + e.getKey());
            }
            Component summary = Component.literal("Crystal Nucleus loot: ").withStyle(ChatFormatting.DARK_AQUA)
                .append(Component.literal(parts.isEmpty() ? "nothing recognised" : String.join(", ", parts)).withStyle(ChatFormatting.WHITE));
            Minecraft mc = Minecraft.getInstance();
            mc.execute(() -> {
                if (mc.player == null) return;
                mc.gui.hud.getChat().addClientSystemMessage(summary);
                mc.gui.hud.getChat().addClientSystemMessage(Component.literal("▬".repeat(64)).withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.BOLD));
            });
        }
        current.clear();
    }

    /** Keeps a bundle's loot until it's picked up. One still waiting by now was picked up without being seen. */
    public static void hold(Map<String, Long> loot) {
        if (!data.pending.isEmpty()) collect(false);
        data.pending = new LinkedHashMap<>(loot);
        arrived.clear();
        rareShown = false;
        lastInventory = null;
        save();
        if (!SessionTracker.counting()) return;
        // The session has these under Nucleus, so they aren't counted as mined too when they arrive.
        for (Map.Entry<String, Long> e : data.pending.entrySet()) {
            String id = itemId(e.getKey());
            if (id != null) ProfitTracker.expectElsewhere(id, e.getValue());
        }
    }

    /** Something came into your sacks or inventory: the pending bundle is picked up once enough of it has. */
    public static void gained(String itemName) {
        if (data.pending.isEmpty()) return;
        String gain = loose(itemName);
        int fine = 0;
        String match = null;
        for (String name : data.pending.keySet()) {
            if (name.startsWith("Fine ")) fine++;
            if (loose(name).equals(gain)) match = name;
        }
        if (match == null) return;
        // Normally already shown when the Loot Bundle message came; otherwise the bundle's own rare loot (or its
        // Pickonimbus) arriving means it was just picked up, rather than once the [Sacks] message comes up to 30 s later.
        if (!rareShown && (isRare(match) || match.equals("Pickonimbus 2000"))) {
            rareShown = true;
            showRare(data.pending);
        }
        // Three different Fine gemstones: one /gfs or a lucky drop on its own isn't the bundle.
        if (fine > 0) {
            if (!match.startsWith("Fine ")) return;
            arrived.add(match);
            if (arrived.size() < Math.min(3, fine)) return;
        }
        collect(true);
    }

    /** The bundle's rare loot, shown on the RNG HUD (like a RARE DROP!) when the Loot Bundle message appears. */
    private static final Set<String> RARE = Set.of("Divan's Alloy", "Quick Claw", "Jaderald", "Divan Fragment");
    /** How long the rare loot stays on the RNG HUD (longer than a normal drop's 3 seconds). */
    private static final long RARE_MILLIS = 8000L;
    /** The pending bundle's rare loot is already on the RNG HUD. */
    private static boolean rareShown;

    /** {@code seen}: picked up just now (not a bundle found still waiting when the next one came). */
    private static void collect(boolean seen) {
        Map<String, Long> loot = data.pending;
        data.pending = new LinkedHashMap<>();
        arrived.clear();
        if (seen && !rareShown) showRare(loot);
        rareShown = false;
        if (tracking()) {
            data.runs++;
            for (Map.Entry<String, Long> e : loot.entrySet()) {
                if (e.getKey().equals(HOTM_EXP)) data.hotmExp += e.getValue();
                else data.loot.merge(e.getKey(), e.getValue(), Long::sum);
            }
        }
        save();
        SessionTracker.nucleusRun(loot);
    }

    /** Divan's Alloy, Quick Claw, Jaderalds and Divan Fragments in a bundle, on the RNG HUD. */
    private static void showRare(Map<String, Long> loot) {
        DwarvenConfig.Nucleus c = DwarvenMining.nucleus();
        if (c == null || !c.rareTitle) return;
        for (Map.Entry<String, Long> e : loot.entrySet()) {
            if (!isRare(e.getKey())) continue;
            var rgb = net.minecraft.network.chat.TextColor.fromLegacyFormat(colour(e.getKey()));
            com.epic60869.sky2m.features.misc.tools.RngHud.get().showDrop(e.getKey(), (int) Math.min(Integer.MAX_VALUE, e.getValue()),
                rgb == null ? 0xFFFFFFFF : 0xFF000000 | rgb.getValue(), RARE_MILLIS);
        }
    }

    /** Whether a loot name is one of the rare drops shown on the RNG HUD ("Divan Fragments" counts too). Public for the game tests. */
    public static boolean isRare(String name) {
        String plain = Sky2MLocation.strip(name).trim();
        if (plain.endsWith("s") && RARE.contains(plain.substring(0, plain.length() - 1))) return true;
        return RARE.contains(plain);
    }

    /** For players without the sacks: a pending item turning up in the inventory. */
    private static void watchInventory(Minecraft mc) {
        if (++ticks % 5 != 0) return;
        if (data.pending.isEmpty() || mc.player == null || mc.gui.screen() instanceof AbstractContainerScreen<?>) {
            lastInventory = null;
            return;
        }
        Map<String, Integer> counts = new HashMap<>();
        var inventory = mc.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var stack = inventory.getItem(i);
            if (!stack.isEmpty()) counts.merge(loose(stack.getHoverName().getString()), stack.getCount(), Integer::sum);
        }
        if (lastInventory != null) {
            for (Map.Entry<String, Integer> e : counts.entrySet()) {
                if (e.getValue() > lastInventory.getOrDefault(e.getKey(), 0)) gained(e.getKey());
            }
        }
        lastInventory = counts;
    }

    /** A name without colour codes or Hypixel's item glyphs, in lower case. */
    private static String loose(String name) {
        return Sky2MLocation.strip(name).replaceAll("[^\\p{Alnum}()' ]", "").trim().toLowerCase(Locale.ROOT);
    }

    /** Every bundle's loot picked up so far (all time, HOTM Exp left out), for /s2 tracker's Mining tab. */
    public static Map<String, Long> allLoot() {
        Map<String, Long> out = new LinkedHashMap<>(data.loot);
        out.remove(HOTM_EXP);
        return out;
    }

    /** How many bundles have been picked up, all time. */
    public static long runs() {
        return data.runs;
    }

    /** The item id of a loot line's name ("Enchanted Book (Fortune IV)" is FORTUNE;4), or null. Public for the game tests. */
    public static String itemId(String name) {
        // The item list lookup goes through every item: remember each name's answer (a miss is tried again later,
        // in case the item list hadn't loaded yet). Asking every time cost several ms a frame.
        String known = ID_CACHE.get(name);
        if (known != null) return known.isEmpty() ? null : known;
        Long missed = ID_MISSES.get(name);
        if (missed != null && System.currentTimeMillis() - missed < 30_000L) return null;
        String id = findItemId(name);
        if (id != null) ID_CACHE.put(name, id);
        else if (name.equals(HOTM_EXP) || name.endsWith(" Powder")) ID_CACHE.put(name, "");
        else ID_MISSES.put(name, System.currentTimeMillis());
        return id;
    }

    private static final Map<String, String> ID_CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<String, Long> ID_MISSES = new java.util.concurrent.ConcurrentHashMap<>();

    private static String findItemId(String name) {
        if (name.equals(HOTM_EXP) || name.endsWith(" Powder")) return null;
        if (name.endsWith(" Essence")) return "ESSENCE_" + name.substring(0, name.length() - 8).toUpperCase(Locale.ROOT);
        Matcher book = BOOK.matcher(name);
        if (book.matches() && ROMAN.contains(book.group(2))) {
            return book.group(1).toUpperCase(Locale.ROOT).replace(' ', '_') + ";" + (ROMAN.indexOf(book.group(2)) + 1);
        }
        return RepoItems.idByLooseName(name);
    }

    /** The colour a loot name is shown in: its rarity's, or the powder's. */
    public static ChatFormatting colour(String name) {
        if (name.equals("Mithril Powder")) return ChatFormatting.DARK_GREEN;
        if (name.equals("Gemstone Powder")) return ChatFormatting.LIGHT_PURPLE;
        if (name.equals("Glacite Powder")) return ChatFormatting.AQUA;
        String id = itemId(name);
        if (id == null) return ChatFormatting.WHITE;
        String repo = RepoItems.displayName(id);
        if (repo != null && repo.length() > 1 && repo.charAt(0) == '\u00a7') {
            ChatFormatting own = ChatFormatting.getByCode(repo.charAt(1));
            if (own != null && net.minecraft.network.chat.TextColor.fromLegacyFormat(own) != null) return own;
        }
        return RepoItems.tierColour(RepoItems.tier(id));
    }

    /** How rare a loot name is: higher is rarer, powder and unknown items lowest. */
    public static int rarity(String name) {
        String id = itemId(name);
        String tier = id == null ? null : RepoItems.tier(id);
        return tier == null ? -1 : TIERS.indexOf(tier);
    }

    /** Rarest first, then the most of them. Public for /s2 session's Nucleus tab. */
    public static final java.util.Comparator<Map.Entry<String, Long>> RAREST_FIRST =
        java.util.Comparator.<Map.Entry<String, Long>>comparingInt(e -> rarity(e.getKey())).reversed()
            .thenComparing(Map.Entry.<String, Long>comparingByValue().reversed());

    private static boolean scroll(double mouseX, double mouseY, double amount) {
        if (amount == 0 || !tracking() || !Sky2MLocation.inCrystalHollows() || data.loot.size() <= HUD_ROWS) return false;
        List<Component> lines = lines();
        var p = Sky2MHuds.placement(ID);
        int[] at = Sky2MHuds.screenPosition(ID, lines);
        if (mouseX < at[0] || mouseY < at[1] || mouseX >= at[0] + Sky2MHuds.width(lines, p.scale)
            || mouseY >= at[1] + Sky2MHuds.height(lines, p.scale)) return false;
        scroll = Math.clamp(scroll + (amount < 0 ? 1 : -1), 0, data.loot.size() - HUD_ROWS);
        shownLines = null;
        return true;
    }

    /** The HUD's lines, built again only when the counts or the scroll change (or every few seconds, for the colours). */
    private static List<Component> shownLines;
    private static long shownAt;
    private static String shownKey;

    private static List<Component> lines() {
        String key = data.runs + "|" + data.bals + "|" + data.loot.size() + "|" + scroll + "|" + System.identityHashCode(data);
        long now = System.currentTimeMillis();
        if (shownLines == null || !key.equals(shownKey) || now - shownAt > 5_000L) {
            shownLines = buildLines();
            shownKey = key;
            shownAt = now;
        }
        return shownLines;
    }

    /** Bal pets, five loot lines (rarest first) and the run count at the bottom. */
    private static List<Component> buildLines() {
        List<Component> out = new ArrayList<>();
        if (data.bals > 0) {
            out.add(Component.literal(" Bal pets: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(String.valueOf(data.bals)).withStyle(ChatFormatting.GOLD)));
        }
        scroll = Math.clamp(scroll, 0, Math.max(0, data.loot.size() - HUD_ROWS));
        data.loot.entrySet().stream().sorted(RAREST_FIRST).skip(scroll).limit(HUD_ROWS).forEach(e ->
            out.add(Component.literal(" " + e.getKey() + ": ").withStyle(colour(e.getKey()))
                .append(Component.literal(String.format(Locale.US, "%,d", e.getValue())).withStyle(ChatFormatting.WHITE))));
        if (data.loot.size() > HUD_ROWS) {
            out.add(Component.literal(" " + (scroll + 1) + "-" + (scroll + HUD_ROWS) + " of " + data.loot.size() + " (scroll)")
                .withStyle(ChatFormatting.DARK_GRAY));
        }
        out.add(Component.literal("Crystal Nucleus Runs: ").withStyle(ChatFormatting.GRAY)
            .append(Component.literal(String.format(Locale.US, "%,d", data.runs)).withStyle(ChatFormatting.YELLOW)));
        return out;
    }

    private static void load() {
        try {
            if (Files.exists(file)) {
                Data loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Data.class);
                if (loaded != null) {
                    data = loaded;
                    if (data.loot == null) data.loot = new LinkedHashMap<>();
                    if (data.pending == null) data.pending = new LinkedHashMap<>();
                }
            }
        } catch (Exception e) {
            System.err.println("[Sky2M] Could not read the Crystal Nucleus tracker: " + e);
        }
    }

    private static void save() {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("[Sky2M] Could not save the Crystal Nucleus tracker: " + e);
        }
    }
}
