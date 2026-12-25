package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.resources.Identifier;

public interface Sky2MEmblemFontMixinHooks {
    HookSlot<Sky2MEmblemFontMixinHooks> SLOT = HookSlot.of(new Sky2MEmblemFontMixinHooks() {});

    /** The glyphs of a font that isn't a resource (image emblems), or null for vanilla's. */
    default GlyphSource source(Identifier font) {
        return null;
    }
}
