package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.core.hook.render.Sky2MFluidModelMixinHooks;
import com.epic60869.sky2m.features.fishing.FishingVisuals;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import java.util.Map;

/** Fishing > Visuals > Lava Replacement (SkyHanni's MixinFluidStateModelSet, LGPL-2.1). */
public final class Sky2MFluidModelMixinHooksImpl implements Sky2MFluidModelMixinHooks {
    @Override
    public void onModelsBaked(Map<Fluid, FluidModel> models) {
        FishingVisuals.onModelsBaked(models);
    }

    @Override
    public FluidModel replaceLava(FluidState state, FluidModel original) {
        return FishingVisuals.replacement(state, original);
    }
}
