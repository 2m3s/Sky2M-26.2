package com.epic60869.sky2m.mixin.player;

import com.epic60869.sky2m.core.hook.player.Sky2MPlayerNameTagMixinHooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Shows Sky2M nicknames above players' heads (the nametag uses the player's display name). */
@Mixin(Player.class)
public abstract class Sky2MPlayerNameTagMixin {
    @ModifyReturnValue(method = "getDisplayName", at = @At("RETURN"))
    private Component sky2m$nickNameTag(Component original) {
        return Sky2MPlayerNameTagMixinHooks.SLOT.get().nickNameTag((Player) (Object) this, original);
    }
}
