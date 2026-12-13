package com.epic60869.sky2m.features.mining.extras;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.custom.util.Compat;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Mining > Prehistoric Egg: a Prehistoric Egg counts the blocks you walk with it ({@code blocks_walked} in its item
 * data) and rolls for an Armadillo at 4,000, 10,000, 20,000, 40,000 and 100,000 blocks; its tooltip says neither how
 * far it has walked nor how far the next roll is, so this adds both.
 */
public final class PrehistoricEggTracker {
    /** The blocks walked at each Armadillo roll, and the rarity it rolls for. */
    private static final long[] STEPS = {4_000, 10_000, 20_000, 40_000, 100_000};
    private static final String[] RARITIES = {"Common", "Uncommon", "Rare", "Epic", "Legendary"};
    private static final ChatFormatting[] COLOURS = {ChatFormatting.WHITE, ChatFormatting.GREEN, ChatFormatting.BLUE,
        ChatFormatting.DARK_PURPLE, ChatFormatting.GOLD};

    private PrehistoricEggTracker() {}

    public static void init() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            Sky2MConfig c = Sky2MConfig.current();
            if (c == null || !c.mining.prehistoricEgg.tooltip || stack.isEmpty()) return;
            CompoundTag data = Compat.customDataView(stack);
            if (!"PREHISTORIC_EGG".equals(data.getStringOr("id", ""))) return;
            if (!lines.isEmpty()) lines.addAll(1, lines(data.getLongOr("blocks_walked", 0)));
        });
    }

    /** The tooltip lines for an egg that has walked {@code walked} blocks. Public for the game test. */
    public static List<Component> lines(long walked) {
        MutableComponent steps = Component.literal("Blocks Walked: ").withStyle(ChatFormatting.GRAY)
            .append(Component.literal(format(walked)).withStyle(ChatFormatting.AQUA));
        int next = 0;
        while (next < STEPS.length && walked >= STEPS[next]) next++;
        if (next >= STEPS.length) {
            return List.of(steps, Component.literal("Every Armadillo roll is done.").withStyle(ChatFormatting.DARK_GRAY), Component.empty());
        }
        steps.append(Component.literal(" / " + format(STEPS[next])).withStyle(ChatFormatting.DARK_GRAY));
        MutableComponent left = Component.literal(format(STEPS[next] - walked)).withStyle(ChatFormatting.YELLOW)
            .append(Component.literal(" more to the ").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(RARITIES[next]).withStyle(COLOURS[next]))
            .append(Component.literal(" Armadillo roll").withStyle(ChatFormatting.GRAY));
        return List.of(steps, left, Component.empty());
    }

    private static String format(long n) {
        return NumberFormat.getIntegerInstance(Locale.US).format(n);
    }
}
