package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MFirstPersonModelMixinHooks;
import com.epic60869.sky2m.features.misc.playasmob.PlayAsMobRender;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

public final class Sky2MFirstPersonModelMixinHooksImpl implements Sky2MFirstPersonModelMixinHooks {
    @Override
    public boolean customRightArm(PoseStack pose, SubmitNodeCollector collector, int light) {
        return !PlayAsMobRender.renderFirstPersonArm(HumanoidArm.RIGHT, pose, collector, light);
    }

    @Override
    public boolean customLeftArm(PoseStack pose, SubmitNodeCollector collector, int light) {
        return !PlayAsMobRender.renderFirstPersonArm(HumanoidArm.LEFT, pose, collector, light);
    }

    @Override
    public void armHoldingItem(AbstractClientPlayer player, InteractionHand hand, PoseStack pose, SubmitNodeCollector collector, int light) {
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        PlayAsMobRender.renderFirstPersonHeldArm(player, arm, pose, collector, light);
    }
}
