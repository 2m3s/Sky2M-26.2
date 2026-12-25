package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.core.hook.render.Sky2MEntityGlowColourMixinHooks;
import com.epic60869.sky2m.features.core.EntityGlow;
import net.minecraft.world.entity.Entity;

public final class Sky2MEntityGlowColourMixinHooksImpl implements Sky2MEntityGlowColourMixinHooks {
    @Override
    public int colour(Entity entity) {
        return EntityGlow.colour(entity);
    }
}
