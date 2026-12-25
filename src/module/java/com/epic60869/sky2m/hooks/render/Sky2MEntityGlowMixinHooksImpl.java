package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.core.hook.render.Sky2MEntityGlowMixinHooks;
import com.epic60869.sky2m.features.core.EntityGlow;
import net.minecraft.world.entity.Entity;

public final class Sky2MEntityGlowMixinHooksImpl implements Sky2MEntityGlowMixinHooks {
    @Override
    public boolean glowing(Entity entity) {
        return EntityGlow.colour(entity) != -1;
    }
}
