package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Avatar;

public interface Sky2MOwnNameTagMixinHooks {
    HookSlot<Sky2MOwnNameTagMixinHooks> SLOT = HookSlot.of(new Sky2MOwnNameTagMixinHooks() {});

    default boolean showOwnName(boolean original, Avatar entity) {
        return original;
    }

    default void ownNameTagLine(Avatar entity, AvatarRenderState state) {}

    default void submitOwnNameTagLine(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {}
}
