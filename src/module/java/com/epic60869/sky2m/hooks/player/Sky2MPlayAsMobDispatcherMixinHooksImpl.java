package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MPlayAsMobDispatcherMixinHooks;
import com.epic60869.sky2m.features.misc.playasmob.PlayAsMobRender;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Sky2MPlayAsMobDispatcherMixinHooksImpl implements Sky2MPlayAsMobDispatcherMixinHooks {
    @Override
    public void playAsMob(EntityRenderDispatcher dispatcher, Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir) {
        EntityRenderState original = cir.getReturnValue();
        EntityRenderState swapped = PlayAsMobRender.swap(dispatcher, entity, original, partialTick);
        if (swapped != original) cir.setReturnValue(swapped);
    }
}
