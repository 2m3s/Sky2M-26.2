package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.core.hook.render.Sky2MVisualCloudMixinHooks;
import com.epic60869.sky2m.core.hook.render.Sky2MVisualEntityFireMixinHooks;
import com.epic60869.sky2m.core.hook.render.Sky2MVisualEntityMixinHooks;
import com.epic60869.sky2m.core.hook.render.Sky2MVisualFireMixinHooks;
import com.epic60869.sky2m.core.hook.render.Sky2MVisualFogMixinHooks;
import com.epic60869.sky2m.core.hook.render.Sky2MVisualLightmapMixinHooks;
import com.epic60869.sky2m.core.hook.render.Sky2MVisualParticleMixinHooks;
import com.epic60869.sky2m.features.qol.VisualTweaks;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;

/** Misc > Visual Tweaks: one implementation for the seven Visual*Mixin hooks, each a straight call into VisualTweaks. */
public final class Sky2MVisualTweaksHooksImpl implements Sky2MVisualCloudMixinHooks, Sky2MVisualEntityFireMixinHooks,
        Sky2MVisualEntityMixinHooks, Sky2MVisualFireMixinHooks, Sky2MVisualFogMixinHooks, Sky2MVisualLightmapMixinHooks,
        Sky2MVisualParticleMixinHooks {
    @Override public boolean hideClouds() { return VisualTweaks.hideClouds(); }
    @Override public boolean hideEntityFire() { return VisualTweaks.hideEntityFire(); }
    @Override public boolean hideEntity(Entity entity) { return VisualTweaks.hideEntity(entity); }
    @Override public boolean hideFireOverlay() { return VisualTweaks.hideFireOverlay(); }
    @Override public float fogFactor() { return VisualTweaks.fogFactor(); }
    @Override public boolean ambientLight() { return VisualTweaks.ambientLight(); }
    @Override public boolean gammaLight() { return VisualTweaks.gammaLight(); }
    @Override public boolean hideParticle(ParticleOptions options) { return VisualTweaks.hideParticle(options); }
}
