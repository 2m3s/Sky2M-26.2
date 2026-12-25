package com.epic60869.sky2m.mixin.player;

import com.epic60869.sky2m.core.hook.player.Sky2MCapeMixinHooks;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sky2M capes: players in the cosmetics table wear their cape (downloaded once and cached). */
@Mixin(AbstractClientPlayer.class)
public abstract class Sky2MCapeMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void sky2m$cape(CallbackInfoReturnable<PlayerSkin> cir) {
        Sky2MCapeMixinHooks.SLOT.get().cape((AbstractClientPlayer) (Object) this, cir);
    }
}
