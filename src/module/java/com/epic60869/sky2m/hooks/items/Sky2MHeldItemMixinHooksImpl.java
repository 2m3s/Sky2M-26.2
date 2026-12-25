package com.epic60869.sky2m.hooks.items;

import com.epic60869.sky2m.core.hook.items.Sky2MHeldItemMixinHooks;
import com.epic60869.sky2m.features.helditem.HeldItemSwing;
import com.epic60869.sky2m.features.helditem.HeldItemTextures;
import com.epic60869.sky2m.features.helditem.HeldItemTransforms;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class Sky2MHeldItemMixinHooksImpl implements Sky2MHeldItemMixinHooks {
    @Override
    public boolean keepUpdatedItemVisible(boolean original, ItemStack currentlyVisible, ItemStack expected) {
        if (original) return true;
        try {
            return HeldItemTextures.shouldPreserveUpdate(currentlyVisible, expected);
        } catch (Throwable e) {
            return false;
        }
    }

    @Override
    public void transformHeldItem(ItemStack stack, ItemDisplayContext context, PoseStack pose) {
        if (context != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND && context != ItemDisplayContext.FIRST_PERSON_LEFT_HAND) return;
        try {
            HeldItemTransforms.apply(stack, pose);
        } catch (Throwable ignored) {}
        try {
            HeldItemSwing.apply(stack, pose);
        } catch (Throwable ignored) {}
    }

    @Override
    public void renderWithHeldItemSwing(AbstractClientPlayer player, float frameInterp, float xRot, InteractionHand hand,
                                        float attack, ItemStack stack, float inverseArmHeight, PoseStack pose,
                                        SubmitNodeCollector collector, int light, Operation<Void> original) {
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        HeldItemSwing.renderWithSwing(stack, attack, arm,
            () -> original.call(player, frameInterp, xRot, hand, attack, stack, inverseArmHeight, pose, collector, light));
    }

    @Override
    public void swingInPlace(PoseStack pose, float x, float y, float z, Operation<Void> original) {
        boolean skip;
        try {
            skip = HeldItemSwing.skipSwingSlide();
        } catch (Throwable e) {
            skip = false;
        }
        if (!skip) original.call(pose, x, y, z);
    }

    @Override
    public void replaceHeldItemSwing(CallbackInfo ci) {
        boolean replaced;
        try {
            replaced = HeldItemSwing.replaceVanillaSwing();
        } catch (Throwable e) {
            replaced = false;
        }
        if (replaced) ci.cancel();
    }
}
