package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.core.particles.ParticleOptions;

/** Visual Tweaks > Particle Hider (Sky2MVisualParticleMixin). */
public interface Sky2MVisualParticleMixinHooks {
    HookSlot<Sky2MVisualParticleMixinHooks> SLOT = HookSlot.of(new Sky2MVisualParticleMixinHooks() {});

    default boolean hideParticle(ParticleOptions options) {
        return false;
    }
}
