package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MEmblemFontMixinHooks;
import com.epic60869.sky2m.features.sbc.SbcEmblems;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.resources.Identifier;

public final class Sky2MEmblemFontMixinHooksImpl implements Sky2MEmblemFontMixinHooks {
    @Override
    public GlyphSource source(Identifier font) {
        return SbcEmblems.source(font);
    }
}
