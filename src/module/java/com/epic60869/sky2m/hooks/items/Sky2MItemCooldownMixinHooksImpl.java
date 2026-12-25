package com.epic60869.sky2m.hooks.items;

import com.epic60869.sky2m.core.hook.items.Sky2MItemCooldownMixinHooks;
import com.epic60869.sky2m.features.misc.items.EnchantedBookLabels;
import com.epic60869.sky2m.features.misc.items.ItemCooldowns;
import com.epic60869.sky2m.features.qol.SlotLabels;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class Sky2MItemCooldownMixinHooksImpl implements Sky2MItemCooldownMixinHooks {
    @Override
    public void drawOverlay(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        ItemCooldowns.drawOverlay(graphics, stack, x, y);
        EnchantedBookLabels.drawOverlay(graphics, stack, x, y);
        SlotLabels.drawOverlay(graphics, stack, x, y);
    }
}
