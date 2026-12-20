package com.epic60869.sky2m.features.mining.dwarven;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Crystal Nucleus run tracker, ported from SkyHanni's CrystalNucleusApi and CrystalNucleusTracker (hannibal002/SkyHanni,
 * LGPL-2.1): the "CRYSTAL NUCLEUS LOOT BUNDLE" chat message lists the loot until the next ▬ line, each loot line starting
 * with an item icon. HOTM Exp is counted on its own, powder (what Tier 10 gets instead) as loot. Counts are kept in
 * {@code sky2m/nucleus.json}. Items are tracked by their name as shown in chat and not valued.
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
    /** The key {@link #loot} gives HOTM experience. */
    public static final String HOTM_EXP = "HOTM Exp";
    /** "+3,500 Mithril Powder": what a Heart of the Mountain Tier 10 player gets instead of the HOTM Exp. */
    private static final RepoPattern POWDER = RepoPattern.of("mining.dwarven.NucleusTracker.POWDER", "^\\+?([\\d,]+) (Mithril|Gemstone|Glacite) Powder$");

    private static final class Data {
        long runs;
        long bals;
        long hotmExp;
        Map<String, Long> loot = new LinkedHashMap<>();
    }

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
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> overlay || !hidden(message));
        Sky2MHuds.setting(ID, NucleusTracker::tracking);
        Sky2MHuds.register(ID, "Crystal Nucleus Tracker", () -> tracking() && Sky2MLocation.inCrystalHollows(), NucleusTracker::lines,
            List.of(Component.literal("Crystal Nucleus Runs: ").withStyle(ChatFormatting.GRAY).append(Component.literal("12").withStyle(ChatFormatting.YELLOW)),
                Component.literal(" Flawed Ruby Gemstone: ").withStyle(ChatFormatting.GRAY).append(Component.literal("340").withStyle(ChatFormatting.WHITE))),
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
        if (c == null || !(c.tracker || c.compactChat) || !Sky2MLocation.inCrystalHollows()) return;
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
        if (c.tracker) {
            data.runs++;
            for (Map.Entry<String, Long> e : current.entrySet()) {
                if (e.getKey().equals(HOTM_EXP)) data.hotmExp += e.getValue();
                else data.loot.merge(e.getKey(), e.getValue(), Long::sum);
            }
            save();
        }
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

    private static List<Component> lines() {
        List<Component> out = new ArrayList<>();
        out.add(Component.literal("Crystal Nucleus Runs: ").withStyle(ChatFormatting.GRAY)
            .append(Component.literal(String.format(Locale.US, "%,d", data.runs)).withStyle(ChatFormatting.YELLOW)));
        if (data.bals > 0) {
            out.add(Component.literal(" Bal pets: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(String.valueOf(data.bals)).withStyle(ChatFormatting.GOLD)));
        }
        if (data.hotmExp > 0) {
            out.add(Component.literal(" HOTM Exp: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(String.format(Locale.US, "%,d", data.hotmExp)).withStyle(ChatFormatting.DARK_PURPLE)));
        }
        data.loot.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(15).forEach(e ->
            out.add(Component.literal(" " + e.getKey() + ": ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(String.format(Locale.US, "%,d", e.getValue())).withStyle(ChatFormatting.WHITE))));
        return out;
    }

    private static void load() {
        try {
            if (Files.exists(file)) {
                Data loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Data.class);
                if (loaded != null) {
                    data = loaded;
                    if (data.loot == null) data.loot = new LinkedHashMap<>();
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
