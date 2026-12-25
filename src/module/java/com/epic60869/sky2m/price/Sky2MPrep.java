package com.epic60869.sky2m.price;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

/**
 * /s2 prep: what you need for a number of runs of something ("Nucleus Runs 10") or of any item ("Skeleton Key 5"),
 * broken down like the Craft Helper ({@link Sky2MPrepScreen}). The activities are Sky2M-REPO's PrepPresets.json
 * (bundled, then the downloaded copy): each lists what one run uses up.
 */
public final class Sky2MPrep {
    /** One activity: what one {@code unit} (a run, a summon, a key) uses up, and the coins it costs. */
    public record Preset(String name, List<String> aliases, String unit, Map<String, Double> items, double coins, String notes) {
        /** The items for {@code runs} runs, rounded up. */
        public Map<String, Integer> forRuns(int runs) {
            Map<String, Integer> out = new LinkedHashMap<>();
            items.forEach((id, each) -> out.put(id, (int) Math.min(Integer.MAX_VALUE, Math.ceil(each * runs - 1e-9))));
            return out;
        }

        boolean matches(String text) {
            if (name.equalsIgnoreCase(text)) return true;
            for (String alias : aliases) if (alias.equalsIgnoreCase(text)) return true;
            return false;
        }

        boolean contains(String lower) {
            if (name.toLowerCase(Locale.ROOT).contains(lower)) return true;
            for (String alias : aliases) if (alias.toLowerCase(Locale.ROOT).contains(lower)) return true;
            return false;
        }
    }

    private static volatile List<Preset> presets = List.of();

    private Sky2MPrep() {}

    public static void init() {
        com.epic60869.sky2m.features.core.Sky2MRepo.load("PrepPresets", json -> presets = read(json));
    }

    /** PrepPresets.json: {"presets": [{"name", "aliases", "unit", "items": {"ID": per run}, "coins", "notes"}]}. Public for the game test. */
    public static List<Preset> read(JsonObject json) {
        List<Preset> out = new ArrayList<>();
        if (json == null || !json.has("presets")) return out;
        for (JsonElement e : json.getAsJsonArray("presets")) {
            if (!e.isJsonObject()) continue;
            JsonObject p = e.getAsJsonObject();
            if (!p.has("name")) continue;
            List<String> aliases = new ArrayList<>();
            if (p.has("aliases")) for (JsonElement a : p.getAsJsonArray("aliases")) aliases.add(a.getAsString());
            Map<String, Double> items = new LinkedHashMap<>();
            if (p.has("items") && p.get("items").isJsonObject()) {
                for (Map.Entry<String, JsonElement> i : p.getAsJsonObject("items").entrySet()) {
                    double each = i.getValue().getAsDouble();
                    if (each > 0) items.put(i.getKey(), each);
                }
            }
            out.add(new Preset(p.get("name").getAsString(), aliases, p.has("unit") ? p.get("unit").getAsString() : "run", items,
                p.has("coins") ? p.get("coins").getAsDouble() : 0, p.has("notes") ? p.get("notes").getAsString() : ""));
        }
        return out;
    }

    public static List<Preset> presets() {
        return presets;
    }

    /** The activity called {@code text} (its name or an alias, any case), or null. */
    public static Preset preset(String text) {
        String t = text.trim();
        for (Preset p : presets) if (p.matches(t)) return p;
        return null;
    }

    /** What to offer for typed text: matching activities first, then SkyBlock items, by name. */
    public static List<String> suggestions(String text, int max) {
        String lower = text.trim().toLowerCase(Locale.ROOT);
        Set<String> out = new LinkedHashSet<>();
        for (Preset p : presets) {
            if (out.size() >= max) break;
            if (lower.isEmpty() || p.contains(lower)) out.add(p.name());
        }
        if (lower.isEmpty()) return new ArrayList<>(out);
        // Names that start with the text before ones that only contain it.
        List<String[]> items = Sky2MRecipeCommand.items();
        for (String[] item : items) {
            if (out.size() >= max) break;
            if (item[1].toLowerCase(Locale.ROOT).startsWith(lower)) out.add(item[1]);
        }
        for (String[] item : items) {
            if (out.size() >= max) break;
            if (item[1].toLowerCase(Locale.ROOT).contains(lower)) out.add(item[1]);
        }
        return new ArrayList<>(out);
    }

    /** "Nucleus Runs 10" -> {"Nucleus Runs", 10}; no number at the end -> {text, 0}. Public for the game test. */
    public static Object[] split(String raw) {
        String text = raw.trim();
        int space = text.lastIndexOf(' ');
        if (space > 0) {
            String last = text.substring(space + 1).replace(",", "").replaceFirst("^[xX]", "");
            try {
                int amount = Integer.parseInt(last);
                if (amount > 0) return new Object[]{text.substring(0, space).trim(), amount};
            } catch (NumberFormatException ignored) {}
        }
        return new Object[]{text, 0};
    }

    /** /s2 prep [what amount]: opens the planner, filled in when something is given. */
    public static com.mojang.brigadier.builder.LiteralArgumentBuilder<FabricClientCommandSource> command() {
        return literal("prep")
            .executes(context -> open(""))
            .then(argument("what", StringArgumentType.greedyString())
                .suggests((context, builder) -> {
                    for (String s : suggestions(builder.getRemaining(), 100)) builder.suggest(s);
                    return builder.buildFuture();
                })
                .executes(context -> open(StringArgumentType.getString(context, "what"))));
    }

    private static int open(String what) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.gui.setScreen(new Sky2MPrepScreen(null, what)));
        return 1;
    }
}
