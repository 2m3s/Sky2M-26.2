// Ported from Skyblocker (https://github.com/SkyblockerMod/Skyblocker, v6.10.4+26.2), licensed under LGPL-3.0.
package com.epic60869.sky2m.custom.util;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.LightCoordsUtil;


public class GuiEquipmentRenderer<S> extends PictureInPictureRenderer<GuiEquipmentRenderState<S>> {

	private GuiEquipmentRenderer(PictureInPictureRendererRegistry.Context context) {}
	// Lives in the core: Fabric only takes these renderers at startup, so a reloaded module reuses this one.
	private static boolean registered;

	public static void init() {
		if (registered) return;
		registered = true;
		PictureInPictureRendererRegistry.register(GuiEquipmentRenderer::new);
	}

	@SuppressWarnings("unchecked")
	@Override
	public Class<GuiEquipmentRenderState<S>> getRenderStateClass() {
		return (Class<GuiEquipmentRenderState<S>>) (Object) GuiEquipmentRenderState.class;
	}

	@Override
	protected void renderToTexture(GuiEquipmentRenderState<S> state, PoseStack matrices, SubmitNodeCollector submitNodeCollector) {
		Minecraft client = Minecraft.getInstance();

		matrices.pushPose();
		matrices.translate(0, state.offset() / state.scale(), 0);
		matrices.mulPose(Axis.XN.rotationDegrees(-5));
		matrices.mulPose(Axis.YN.rotationDegrees(state.rotation()));

		client.gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
		state.equipmentRenderer().renderLayers(
				state.layerType(),
				state.assetKey(),
				state.model(),
				state.state(),
				state.stack(),
				matrices,
				submitNodeCollector,
				LightCoordsUtil.FULL_BRIGHT,
				0
		);

		matrices.popPose();
	}

	@Override
	protected float getTranslateY(int height, int guiScale) {
		return height / 2;
	}

	@Override
	protected String getTextureLabel() {
		return "sky2m equipment renderer";
	}
}
