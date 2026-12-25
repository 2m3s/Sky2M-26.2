package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MCapeMixinHooks;
import com.epic60869.sky2m.features.sbc.SbcCosmetics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Sky2MCapeMixinHooksImpl implements Sky2MCapeMixinHooks {
    @Override
    public void cape(AbstractClientPlayer player, CallbackInfoReturnable<PlayerSkin> cir) {
        PlayerSkin skin = cir.getReturnValue();
        if (skin == null) return;
        Identifier cape = SbcCosmetics.capeTexture(player.getUUID());
        if (cape == null) return;
        ClientAsset.Texture texture = new ClientAsset.ResourceTexture(cape, cape);
        cir.setReturnValue(new PlayerSkin(skin.body(), texture, skin.elytra(), skin.model(), skin.secure()));
    }
}
