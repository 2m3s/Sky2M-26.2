package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface Sky2MHideFireballsMixinHooks {
    HookSlot<Sky2MHideFireballsMixinHooks> SLOT = HookSlot.of(new Sky2MHideFireballsMixinHooks() {});

    default void hideEntity(Entity entity, CallbackInfoReturnable<Boolean> cir) {}
}
