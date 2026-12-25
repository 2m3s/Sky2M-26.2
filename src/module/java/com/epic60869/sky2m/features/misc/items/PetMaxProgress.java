package com.epic60869.sky2m.features.misc.items;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.profileviewer.ProfileStats;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

/**
 * A pet's tooltip also shows how far it is to its max level (100, or 200 for a Golden Dragon) at its rarity. Once it's
 * maxed below Legendary, it shows how far its XP is to level 100 as a Legendary instead, the level it keeps when Kat
 * upgrades it. From the pet's petInfo exp and NEU's pet XP tables.
 */
public final class PetMaxProgress {
    private static final List<String> BELOW_LEGENDARY = List.of("COMMON", "UNCOMMON", "RARE", "EPIC");

    private PetMaxProgress() {}

    public static void init() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            Sky2MConfig config = Sky2MConfig.current();
            if (config == null || !config.misc.pets.maxProgress || !Compat.isOnSkyblock()) return;
            try {
                add(stack, lines);
            } catch (Exception ignored) {
                // A pet with odd petInfo just gets no extra lines.
            }
        });
    }

    private static void add(ItemStack stack, List<Component> lines) {
        String petInfo = Compat.customDataView(stack).getStringOr("petInfo", "");
        if (petInfo.isBlank()) return;
        JsonObject pet = JsonParser.parseString(petInfo).getAsJsonObject();
        if (!pet.has("exp") || !pet.has("type") || !pet.has("tier")) return;
        String type = pet.get("type").getAsString();
        String tier = pet.get("tier").getAsString().toUpperCase(Locale.ROOT);
        double exp = pet.get("exp").getAsDouble();
        long[] max = ProfileStats.petMaxXp(type, tier);
        if (max == null || max[0] <= 0) return;
        List<Component> extra;
        if (exp < max[0]) {
            // Hypixel already shows this when the next level is the max.
            String label = "Progress to Level " + max[1];
            if (lines.stream().anyMatch(l -> l.getString().startsWith(label))) return;
            extra = progress(label + ": ", exp, max[0]);
        } else {
            if (!BELOW_LEGENDARY.contains(tier)) return;
            long[] legendary = ProfileStats.petMaxXp(type, "LEGENDARY");
            if (legendary == null || legendary[0] <= 0) return;
            if (exp >= legendary[0]) {
                extra = List.of(Component.literal("Legendary Level " + legendary[1] + " reached when upgraded").withStyle(ChatFormatting.GOLD));
            } else {
                extra = progress("Progress to Legendary Level " + legendary[1] + ": ", exp, legendary[0]);
            }
        }
        int at = insertAt(lines);
        lines.addAll(at, extra);
    }

    /** "Progress to Level 100: 1.2%" and "12.3k/5.6M" under it, like Hypixel's own progress lines. */
    public static List<Component> progress(String label, double exp, long total) {
        double percent = Math.min(100, exp / total * 100);
        return List.of(
            Component.literal(label).withStyle(ChatFormatting.GRAY)
                .append(Component.literal(String.format(Locale.US, "%.1f%%", percent)).withStyle(ChatFormatting.YELLOW)),
            Component.literal(shortNumber(exp)).withStyle(ChatFormatting.YELLOW)
                .append(Component.literal("/").withStyle(ChatFormatting.GOLD))
                .append(Component.literal(shortNumber(total)).withStyle(ChatFormatting.YELLOW)));
    }

    /** Below Hypixel's progress bar (or MAX LEVEL line), else before the click hints at the bottom. */
    private static int insertAt(List<Component> lines) {
        for (int i = 0; i < lines.size(); i++) {
            String text = lines.get(i).getString().trim();
            if (text.startsWith("Progress to Level")) return Math.min(lines.size(), i + 2);
            if (text.equals("MAX LEVEL")) return Math.min(lines.size(), i + 1 + (i + 1 < lines.size() && lines.get(i + 1).getString().contains("XP") ? 1 : 0));
        }
        for (int i = 1; i < lines.size(); i++) {
            String text = lines.get(i).getString();
            if (text.startsWith("Click") || text.startsWith("Right-click") || text.startsWith("Shift") || text.startsWith("Can be upgraded")) {
                return i > 1 && lines.get(i - 1).getString().isBlank() ? i - 1 : i;
            }
        }
        return lines.size();
    }

    /** 1,234 -> "1.2k", 5,624,785 -> "5.6M". Public for the game test. */
    public static String shortNumber(double value) {
        if (value >= 1_000_000) return trim(value / 1_000_000) + "M";
        if (value >= 1_000) return trim(value / 1_000) + "k";
        return trim(value);
    }

    private static String trim(double value) {
        String s = String.format(Locale.US, "%.1f", value);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }
}
