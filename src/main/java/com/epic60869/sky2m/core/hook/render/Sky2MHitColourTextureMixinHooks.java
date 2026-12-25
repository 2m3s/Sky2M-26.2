package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.renderer.texture.DynamicTexture;

/** Hands the entity overlay (hurt flash) texture to Hit Colour (Sky2MHitColourTextureMixin). */
public interface Sky2MHitColourTextureMixinHooks {
    HookSlot<Sky2MHitColourTextureMixinHooks> SLOT = HookSlot.of(new Sky2MHitColourTextureMixinHooks() {});

    default void init(DynamicTexture texture) {}

    /** The last overlay texture made, so a freshly loaded module gets it (the texture is made once, at startup). */
    final class Last {
        public static volatile DynamicTexture texture;

        private Last() {}
    }
}
