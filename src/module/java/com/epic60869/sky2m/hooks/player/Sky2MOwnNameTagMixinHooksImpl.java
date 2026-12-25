package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MOwnNameTagMixinHooks;
import com.epic60869.sky2m.features.misc.visual.OwnNameTag;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Avatar;

public final class Sky2MOwnNameTagMixinHooksImpl implements Sky2MOwnNameTagMixinHooks {
    @Override
    public boolean showOwnName(boolean original, Avatar entity) {
        return original || OwnNameTag.showName(entity);
    }

    @Override
    public void ownNameTagLine(Avatar entity, AvatarRenderState state) {
        // Render states are reused, so this is always set (null when there's no line).
        state.setData(OwnNameTag.LINE, state.nameTag == null ? null : OwnNameTag.line(entity));
        state.setData(OwnNameTag.BOARD_LINE, state.nameTag == null ? null : OwnNameTag.boardLine(entity));
    }

    @Override
    public void submitOwnNameTagLine(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.nameTag == null || state.nameTagAttachment == null) return;
        // Bottom to top: the name (and a scoreboard line under it), the stats line, then the leaderboard line.
        int lines = state.scoreText != null ? 1 : 0;
        Component stats = state.getData(OwnNameTag.LINE);
        if (stats != null) submitLine(state, poseStack, collector, camera, stats, ++lines);
        Component board = state.getData(OwnNameTag.BOARD_LINE);
        if (board != null) submitLine(state, poseStack, collector, camera, board, ++lines);
    }

    /** One line {@code linesUp} name-tag lines (vanilla's spacing) above the name. */
    private static void submitLine(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
                                   Component line, int linesUp) {
        poseStack.pushPose();
        float step = 9 * 1.15f * 0.025f;
        poseStack.translate(0, step * linesUp, 0);
        collector.submitNameTag(poseStack, state.nameTagAttachment, state.showExtraEars ? -10 : 0, line, !state.isDiscrete, state.lightCoords, camera);
        poseStack.popPose();
    }
}
