package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.core.hook.render.Sky2MLevelGuideMixinHooks;
import com.epic60869.sky2m.features.qol.LevelGuide;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.Slot;

public final class Sky2MLevelGuideMixinHooksImpl implements Sky2MLevelGuideMixinHooks {
    @Override
    public void renderSlot(GuiGraphicsExtractor graphics, Slot slot) {
        LevelGuide.renderSlot(graphics, slot);
    }
}
