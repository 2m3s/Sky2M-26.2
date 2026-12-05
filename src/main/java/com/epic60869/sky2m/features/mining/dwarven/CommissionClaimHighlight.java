package com.epic60869.sky2m.features.mining.dwarven;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.core.RepoPattern;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

/**
 * In the Commissions menu (an Emissary, the Royal Pigeon or /commissions), a commission that is done and ready to hand in
 * is highlighted green. Hypixel marks those with "COMPLETED" and "Click to claim rewards!" in the lore.
 */
public final class CommissionClaimHighlight {
    private static final RepoPattern TITLE = RepoPattern.of("mining.dwarven.CommissionClaimHighlight.TITLE", "(?i)^Commissions$");
    private static final RepoPattern DONE = RepoPattern.of("mining.dwarven.CommissionClaimHighlight.DONE", "(?i)^(?:COMPLETED|Click to claim rewards!?)$");

    private CommissionClaimHighlight() {}

    /** True when this lore marks a finished commission. Public for the game test. */
    public static boolean isCompleted(java.util.List<String> lore) {
        for (String line : lore) {
            if (DONE.matcher(line.trim()).matches()) return true;
        }
        return false;
    }

    public static void renderSlot(GuiGraphicsExtractor graphics, Slot slot) {
        Sky2MConfig config = Sky2MConfig.current();
        if (config == null || !config.mining.commissions.highlightCompleted) return;
        if (slot.container instanceof Inventory) return;
        var screen = Minecraft.getInstance().gui.screen();
        if (!(screen instanceof AbstractContainerScreen<?>) || !Compat.isOnSkyblock()) return;
        if (!TITLE.matcher(Sky2MLocation.strip(screen.getTitle().getString()).trim()).matches()) return;
        ItemStack stack = slot.getItem();
        if (stack.isEmpty()) return;
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) return;
        java.util.List<String> lines = new java.util.ArrayList<>(lore.lines().size());
        for (Component line : lore.lines()) lines.add(Sky2MLocation.strip(line.getString()));
        if (!isCompleted(lines)) return;
        graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, colour(config.mining.commissions.completedColour));
    }

    private static int colour(String value) {
        try {
            return com.epic60869.sky2m.custom.util.ChromaColours.parse(value).getEffectiveColourRGB();
        } catch (Exception e) {
            return 0xAA55FF55;
        }
    }
}
