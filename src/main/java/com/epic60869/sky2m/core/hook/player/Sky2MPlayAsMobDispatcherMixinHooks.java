package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface Sky2MPlayAsMobDispatcherMixinHooks {
    HookSlot<Sky2MPlayAsMobDispatcherMixinHooks> SLOT = HookSlot.of(new Sky2MPlayAsMobDispatcherMixinHooks() {});

    default void playAsMob(EntityRenderDispatcher dispatcher, Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir) {}
}
