package com.epic60869.sky2m.features.tracker;

import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.combat.extra.DragonTracker;
import com.epic60869.sky2m.features.combat.extra.EnderNodeTracker;
import com.epic60869.sky2m.features.combat.extra.GhostTracker;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.garden.visitor.GardenVisitors;
import com.epic60869.sky2m.features.hunting.HuntingProfitTracker;
import com.epic60869.sky2m.features.mining.GemstoneTracker;
import com.epic60869.sky2m.features.mining.ScathaTracker;
import com.epic60869.sky2m.features.mining.extras.ExcavatorProfit;
import com.epic60869.sky2m.features.mining.extras.PowderTrackerHud;
import com.epic60869.sky2m.features.misc.profit.ProfitTracker;
import com.epic60869.sky2m.features.slayer.SlayerXpHud;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * /s2 trackers: every Sky2M tracker in one list, grouped by activity, each with a Reset button, and
 * /s2 trackers reset all. The trackers keep their own counting, HUDs and save files; this only gives them one place
 * to find and reset them. A reset always asks first: the button in chat has to be clicked within a minute.
 */
public final class TrackerHub {
    /** A tracker: its reset is either a method or the tracker's own reset command (which may print its own line). */
    public record Tracker(String id, String name, String group, Runnable reset, String command) {}

    private static final Map<String, Tracker> TRACKERS = new LinkedHashMap<>();
    private static String askedFor;
    private static long askedAt;

    static {
        // Slayer
        add("slayer_xp", "Slayer XP HUD", "Slayer", SlayerXpHud::reset);
        for (ProfitTracker.Preset preset : ProfitTracker.Preset.values()) {
            String group = switch (preset) {
                case FARMING -> "Farming";
                case FISHING -> "Fishing";
                case FORAGING -> "Foraging";
                case MINING -> "Mining";
                case MYTHOLOGICAL_RITUAL -> "Diana";
                default -> "Slayer";
            };
            add("profit_" + preset.name().toLowerCase(Locale.ROOT), preset.displayName + " Profit Tracker", group,
                () -> ProfitTracker.resetAll(preset));
        }
        // Dungeons
        command("drops", "Drop Tracker (/s2 tracker)", "Dungeons", "s2 tracker reset");
        // Diana
        command("diana_profit", "Diana Profit Tracker (the period shown)", "Diana", "s2 dianatracker reset");
        command("diana_mobs", "Mythological Creature Tracker (the period shown)", "Diana", "s2 mobtracker reset");
        // Mining
        add("powder", "Powder Tracker", "Mining", PowderTrackerHud::reset);
        add("gemstones", "Gemstone Tracker", "Mining", GemstoneTracker::resetAll);
        add("scatha", "Scatha Tracker", "Mining", ScathaTracker::resetCounts);
        command("nucleus", "Crystal Nucleus Tracker", "Mining", "s2 resetnucleus");
        add("fossils", "Fossil Excavation Profit", "Mining", ExcavatorProfit::reset);
        // Combat
        add("ghosts", "Ghost Counter", "Combat", GhostTracker::reset);
        add("dragons", "Dragon Profit Tracker", "Combat", DragonTracker::reset);
        add("ender_nodes", "Ender Node Tracker", "Combat", EnderNodeTracker::reset);
        // Fishing, Foraging, Farming, Hunting
        command("sea_creatures", "Sea Creature Tracker", "Fishing", "s2fishingreset");
        command("foraging", "Foraging Tracker", "Foraging", "s2foragingreset");
        command("pest_profit", "Pest Profit Tracker", "Farming", "s2 pestprofit reset");
        add("visitor_drops", "Visitor Drop Statistics", "Farming", GardenVisitors::resetDropStatistics);
        add("hunting", "Hunting Profit Tracker", "Hunting", HuntingProfitTracker::reset);
        // Events
        command("gifts", "Gift Profit Tracker", "Events", "s2 resetgifttracker");
        command("frozen_treasure", "Frozen Treasure Tracker", "Events", "s2 resetfrozentreasure");
        command("hoppity_eggs", "Hoppity Eggs Found", "Events", "s2 resethoppityeggs");
        command("beach_balls", "Beach Ball Tracker", "Events", "s2 resetbeachballtracker");
    }

    private TrackerHub() {}

    private static void add(String id, String name, String group, Runnable reset) {
        TRACKERS.put(id, new Tracker(id, name, group, reset, null));
    }

    private static void command(String id, String name, String group, String command) {
        TRACKERS.put(id, new Tracker(id, name, group, null, command));
    }

    /** Every tracker, in list order. Public for the game test. */
    public static List<Tracker> trackers() {
        return List.copyOf(TRACKERS.values());
    }

    public static void init() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> {
            for (String root : Compat.COMMAND_ROOTS) {
                dispatcher.register(ClientCommands.literal(root).then(ClientCommands.literal("trackers")
                    .executes(ctx -> {
                        ctx.getSource().sendFeedback(list());
                        return 1;
                    })
                    .then(ClientCommands.literal("reset")
                        .then(ClientCommands.argument("tracker", StringArgumentType.word())
                            .suggests((c, b) -> {
                                List<String> ids = new ArrayList<>(TRACKERS.keySet());
                                ids.add("all");
                                return SharedSuggestionProvider.suggest(ids, b);
                            })
                            .executes(ctx -> ask(StringArgumentType.getString(ctx, "tracker")))
                            .then(ClientCommands.literal("confirm")
                                .executes(ctx -> confirm(StringArgumentType.getString(ctx, "tracker"))))))));
            }
        });
    }

    private static Component list() {
        MutableComponent out = Component.literal("[S2M] Trackers").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)
            .append(Component.literal(" (move their HUDs in /s2 gui)").withStyle(ChatFormatting.GRAY).withStyle(s -> s.withBold(false)));
        String group = null;
        for (Tracker t : TRACKERS.values()) {
            if (!t.group().equals(group)) {
                group = t.group();
                out.append(Component.literal("\n" + group).withStyle(ChatFormatting.GOLD));
            }
            out.append(Component.literal("\n  " + t.name() + " ").withStyle(ChatFormatting.WHITE))
                .append(button("[Reset]", "/s2 trackers reset " + t.id(), "Reset " + t.name() + " (asks first)"));
        }
        return out.append(Component.literal("\n")).append(button("[Reset all]", "/s2 trackers reset all", "Reset every tracker above (asks first)"));
    }

    private static Component button(String label, String command, String hover) {
        return Component.literal(label).withStyle(s -> s.withColor(ChatFormatting.RED)
            .withClickEvent(new ClickEvent.RunCommand(command))
            .withHoverEvent(new HoverEvent.ShowText(Component.literal(hover))));
    }

    private static int ask(String id) {
        String key = id.toLowerCase(Locale.ROOT);
        if (!key.equals("all") && !TRACKERS.containsKey(key)) {
            Sky2MAlerts.chat(Component.literal("No tracker called " + id + ". /s2 trackers lists them.").withStyle(ChatFormatting.RED));
            return 0;
        }
        askedFor = key;
        askedAt = System.currentTimeMillis();
        String what = key.equals("all") ? "every tracker" : TRACKERS.get(key).name();
        Sky2MAlerts.chat(Component.literal("Reset " + what + "? ").withStyle(ChatFormatting.YELLOW)
            .append(button("[Click to reset]", "/s2 trackers reset " + key + " confirm", "Can't be undone")));
        return 1;
    }

    private static int confirm(String id) {
        String key = id.toLowerCase(Locale.ROOT);
        if (!key.equals(askedFor) || System.currentTimeMillis() - askedAt > 60_000) {
            Sky2MAlerts.chat(Component.literal("Type /s2 trackers reset " + key + " first, then click the button in chat.").withStyle(ChatFormatting.GRAY));
            return 0;
        }
        askedFor = null;
        Minecraft.getInstance().execute(() -> {
            if (key.equals("all")) {
                // The Drop Tracker asks again on its own; leave it to its button.
                for (Tracker t : TRACKERS.values()) if (!t.id().equals("drops")) reset(t);
                Sky2MAlerts.chat(Component.literal("Reset every tracker. The Drop Tracker asks separately: /s2 tracker reset.").withStyle(ChatFormatting.YELLOW));
            } else {
                Tracker t = TRACKERS.get(key);
                reset(t);
                if (t.reset() != null) Sky2MAlerts.chat(Component.literal(t.name() + " reset.").withStyle(ChatFormatting.YELLOW));
            }
        });
        return 1;
    }

    private static void reset(Tracker t) {
        if (t.reset() != null) {
            t.reset().run();
        } else {
            var connection = Minecraft.getInstance().getConnection();
            if (connection != null) connection.sendCommand(t.command());
        }
    }
}
