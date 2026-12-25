package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MCustomFontMixinHooks;
import com.epic60869.sky2m.features.misc.visual.CustomFonts;
import com.mojang.blaze3d.font.GlyphProvider;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;

public final class Sky2MCustomFontMixinHooksImpl implements Sky2MCustomFontMixinHooks {
    @Override
    public Map<Identifier, List<GlyphProvider.Conditional>> resolveProviders(Map<Identifier, List<GlyphProvider.Conditional>> fonts) {
        return CustomFonts.apply(fonts);
    }

    @Override
    public void afterApply(FontManager fonts) {
        CustomFonts.afterApply(fonts);
    }
}
