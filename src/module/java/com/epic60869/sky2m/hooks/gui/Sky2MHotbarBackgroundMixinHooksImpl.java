package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MHotbarBackgroundMixinHooks;
import com.epic60869.sky2m.features.misc.items.Sky2MItemBackgrounds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class Sky2MHotbarBackgroundMixinHooksImpl implements Sky2MHotbarBackgroundMixinHooks {
    @Override
    public void drawItemBackground(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        Sky2MItemBackgrounds.draw(graphics, stack, x, y);
    }
}
