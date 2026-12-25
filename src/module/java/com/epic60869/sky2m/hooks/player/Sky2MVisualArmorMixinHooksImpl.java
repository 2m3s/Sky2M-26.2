package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MVisualArmorMixinHooks;
import com.epic60869.sky2m.features.qol.VisualTweaks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class Sky2MVisualArmorMixinHooksImpl implements Sky2MVisualArmorMixinHooks {
    @Override
    public void hideArmor(EquipmentSlot slot, HumanoidRenderState state, CallbackInfo ci) {
        if (!(state instanceof AvatarRenderState avatar)) return;
        var player = Minecraft.getInstance().player;
        boolean self = player != null && avatar.id == player.getId();
        if (VisualTweaks.hideArmor(slot, self)) ci.cancel();
    }
}
