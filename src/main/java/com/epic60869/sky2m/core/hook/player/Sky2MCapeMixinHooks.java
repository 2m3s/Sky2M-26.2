package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface Sky2MCapeMixinHooks {
    HookSlot<Sky2MCapeMixinHooks> SLOT = HookSlot.of(new Sky2MCapeMixinHooks() {});

    default void cape(AbstractClientPlayer player, CallbackInfoReturnable<PlayerSkin> cir) {}
}
