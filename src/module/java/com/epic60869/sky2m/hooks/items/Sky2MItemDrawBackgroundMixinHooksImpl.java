package com.epic60869.sky2m.hooks.items;

import com.epic60869.sky2m.core.hook.items.Sky2MItemDrawBackgroundMixinHooks;
import com.epic60869.sky2m.features.misc.items.Sky2MItemBackgrounds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class Sky2MItemDrawBackgroundMixinHooksImpl implements Sky2MItemDrawBackgroundMixinHooks {
    @Override
    public void drawRarityBackground(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        Sky2MItemBackgrounds.drawInContainer(graphics, stack, x, y);
    }
}
