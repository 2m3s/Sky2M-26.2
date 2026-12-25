package com.epic60869.sky2m.price;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

/**
 * SkyOcean-style recipe command.
 *
 * Uses the public Hypixel item list for autocomplete and the public
 * NotEnoughUpdates repository for recipe layouts. The recipe is rendered
 * locally instead of sending /viewrecipe to Hypixel, avoiding server GUI
 * crashes and allowing the requested amount to be shown.
 */
public final class Sky2MRecipeCommand {
    private static final List<ItemEntry> ITEMS = new ArrayList<>();

    /** Item names by lower-case id: the Craft Helper asks for every line's name each tick. */
    private static volatile java.util.Map<String, String> NAME_BY_ID = java.util.Map.of();

    private record ItemEntry(String id, String name) {}

    private Sky2MRecipeCommand() {}

    public static void init() {
        // The item list is downloaded once, by PriceService, and shared.
        PriceService.onItems(Sky2MRecipeCommand::loadItems);
    }

    private static void loadItems(java.util.Map<String, JsonObject> items) {
        try {
            List<ItemEntry> next = new ArrayList<>();
            for (JsonObject item : items.values()) {
                if (!item.has("id") || !item.has("name")) continue;
                String id = item.get("id").getAsString().trim();
                String name = item.get("name").getAsString().trim();
                if (!id.isEmpty() && !name.isEmpty()) next.add(new ItemEntry(id, name));
            }
            next.sort(Comparator.comparing(ItemEntry::name, String.CASE_INSENSITIVE_ORDER));
            java.util.Map<String, String> byId = new java.util.HashMap<>();
            // The first in name order wins, as the old list search did.
            for (ItemEntry item : next) byId.putIfAbsent(item.id().toLowerCase(Locale.ROOT), item.name());
            synchronized (ITEMS) {
                ITEMS.clear();
                ITEMS.addAll(next);
                NAME_BY_ID = byId;
            }
            System.out.println("[Sky2M] Loaded " + next.size() + " Hypixel items for recipe autocomplete.");
        } catch (Exception e) {
            System.err.println("[Sky2M] Recipe item list load failed: " + e.getMessage());
        }
    }

    /** /s2 recipe, following SkyOcean's /skyocean recipe: item (with optional amount), amount, clear. */
    public static com.mojang.brigadier.builder.LiteralArgumentBuilder<FabricClientCommandSource> command() {
        return literal("recipe")
            .then(literal("clear").executes(context -> {
                Sky2MCraftHelper.clear();
                message("Cleared current recipe!", 0xFFFFFF);
                return 1;
            }))
            .then(literal("amount").then(argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1))
                .executes(context -> {
                    if (!Sky2MCraftHelper.active()) {
                        message("No recipe selected. Use /s2 recipe <item>.", 0xFF5555);
                        return 0;
                    }
                    Sky2MCraftHelper.setAmount(com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "amount"));
                    return 1;
                })))
            .then(argument("item", StringArgumentType.greedyString())
                .suggests(Sky2MRecipeCommand::suggestItems)
                .executes(Sky2MRecipeCommand::run));
    }

    /** /s2 pricegraph [item]: the item's price history graph; with no item, the one in your hand. */
    public static com.mojang.brigadier.builder.LiteralArgumentBuilder<FabricClientCommandSource> priceGraphCommand() {
        return literal("pricegraph")
            .executes(context -> {
                var player = Minecraft.getInstance().player;
                String id = player == null ? "" : com.epic60869.sky2m.price.Sky2MPriceTooltip.marketId(player.getMainHandItem());
                if (id.isEmpty()) {
                    message("Hold a SkyBlock item or use /s2 pricegraph <item>.", 0xFF5555);
                    return 0;
                }
                return openPriceGraph(id);
            })
            .then(argument("item", StringArgumentType.greedyString())
                .suggests(Sky2MRecipeCommand::suggestItems)
                .executes(context -> {
                    String raw = StringArgumentType.getString(context, "item").trim();
                    String id = resolveId(raw);
                    if (id == null) {
                        message("Unknown SkyBlock item: " + raw, 0xFF5555);
                        return 0;
                    }
                    return openPriceGraph(id);
                }));
    }

    /** Opens the price graph for a price id; pets, books and runes ("WOLF;4") have no Coflnet history under that id. */
    public static int openPriceGraph(String id) {
        if (id.contains(";")) {
            message("No price history for pets, enchanted books or runes yet.", 0xFF5555);
            return 0;
        }
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.gui.setScreen(new com.epic60869.sky2m.features.economy.PriceGraphScreen(mc.gui.screen(), id)));
        return 1;
    }

    private static CompletableFuture<Suggestions> suggestItems(
        CommandContext<FabricClientCommandSource> context, SuggestionsBuilder builder) {
        String input = builder.getRemaining().toLowerCase(Locale.ROOT);
        int shown = 0;
        synchronized (ITEMS) {
            for (ItemEntry item : ITEMS) {
                if (item.name().toLowerCase(Locale.ROOT).contains(input)) {
                    builder.suggest(item.name());
                    if (++shown >= 200) break;
                }
            }
        }
        return builder.buildFuture();
    }

    private static int run(CommandContext<FabricClientCommandSource> context) {
        String raw = StringArgumentType.getString(context, "item").trim();
        // "<item>" or "<item> <amount>", as in SkyOcean.
        String id = resolveId(raw);
        int amount = 1;
        if (id == null || !knownId(id)) {
            int split = raw.lastIndexOf(' ');
            if (split > 0) {
                try {
                    amount = Math.max(1, Integer.parseInt(raw.substring(split + 1)));
                    String byName = resolveId(raw.substring(0, split).trim());
                    if (byName != null) id = byName;
                } catch (NumberFormatException ignored) {}
            }
        }
        if (id == null) {
            message("Unknown SkyBlock item: " + raw, 0xFF5555);
            return 0;
        }
        Sky2MCraftHelper.select(id, amount, true);
        return 1;
    }

    private static boolean knownId(String id) {
        return NAME_BY_ID.containsKey(id.toLowerCase(Locale.ROOT));
    }

    private static void message(String text, int colour) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.gui.hud.getChat().addClientSystemMessage(com.epic60869.sky2m.custom.util.Compat.PREFIX.get()
                .append(Component.literal(text).withColor(colour)));
        }
    }

    private static String resolveId(String input) {
        String normalized = input.toLowerCase(Locale.ROOT).replace(' ', '_');
        synchronized (ITEMS) {
            for (ItemEntry item : ITEMS) if (item.id().equalsIgnoreCase(input)) return item.id();
            for (ItemEntry item : ITEMS) if (item.name().equalsIgnoreCase(input)) return item.id();
            for (ItemEntry item : ITEMS) if (item.id().equalsIgnoreCase(normalized)) return item.id();
        }
        return input.matches("[A-Za-z0-9_:.\\-]+") ? input.toUpperCase(Locale.ROOT) : null;
    }

    /** The id of the item called {@code input} (its name or id, any case), or null when there's no such item. */
    public static String knownItem(String input) {
        String normalized = input.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        synchronized (ITEMS) {
            for (ItemEntry item : ITEMS) if (item.name().equalsIgnoreCase(input.trim())) return item.id();
            for (ItemEntry item : ITEMS) if (item.id().equalsIgnoreCase(normalized)) return item.id();
        }
        return null;
    }

    /** Every SkyBlock item as {id, name}, for search suggestions. */
    public static java.util.List<String[]> items() {
        synchronized (ITEMS) {
            return ITEMS.stream().map(i -> new String[]{i.id(), i.name()}).toList();
        }
    }

    public static String displayName(String id) {
        java.util.Map<String, String> byId = NAME_BY_ID;
        String lower = id.toLowerCase(Locale.ROOT);
        String name = byId.get(lower);
        // NEU repo ids use "-" for variants (INK_SACK-4) where Hypixel uses ":" (INK_SACK:4).
        if (name == null) name = byId.get(lower.replace('-', ':'));
        return name != null ? name : id.replace('_', ' ');
    }

}
