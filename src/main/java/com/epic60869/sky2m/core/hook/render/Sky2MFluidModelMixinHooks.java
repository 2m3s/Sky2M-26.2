package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import java.util.Map;

/** Fishing > Visuals > Lava Replacement (Sky2MFluidModelMixin). */
public interface Sky2MFluidModelMixinHooks {
    HookSlot<Sky2MFluidModelMixinHooks> SLOT = HookSlot.of(new Sky2MFluidModelMixinHooks() {});

    default void onModelsBaked(Map<Fluid, FluidModel> models) {}

    default FluidModel replaceLava(FluidState state, FluidModel original) {
        return original;
    }

    /** The last baked fluid models, so a freshly loaded module gets them without waiting for a resource reload. */
    final class Last {
        public static volatile Map<Fluid, FluidModel> models;

        private Last() {}
    }
}
