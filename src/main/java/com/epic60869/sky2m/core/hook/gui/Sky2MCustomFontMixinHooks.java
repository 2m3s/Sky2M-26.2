package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.mojang.blaze3d.font.GlyphProvider;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;

public interface Sky2MCustomFontMixinHooks {
    HookSlot<Sky2MCustomFontMixinHooks> SLOT = HookSlot.of(new Sky2MCustomFontMixinHooks() {});

    /** The fonts FontManager resolved from the resource packs. */
    default Map<Identifier, List<GlyphProvider.Conditional>> resolveProviders(Map<Identifier, List<GlyphProvider.Conditional>> fonts) {
        return fonts;
    }

    /** After FontManager applied a font reload. */
    default void afterApply(FontManager fonts) {}
}
