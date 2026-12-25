package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MVisualArmorMixinHooks {
    HookSlot<Sky2MVisualArmorMixinHooks> SLOT = HookSlot.of(new Sky2MVisualArmorMixinHooks() {});

    default void hideArmor(EquipmentSlot slot, HumanoidRenderState state, CallbackInfo ci) {}
}
