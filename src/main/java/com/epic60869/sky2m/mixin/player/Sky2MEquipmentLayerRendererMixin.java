package com.epic60869.sky2m.mixin.player;

import com.epic60869.sky2m.core.hook.player.Sky2MEquipmentLayerRendererMixinHooks;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Custom armor models. Ported from Skyblocker's EquipmentLayerRendererMixin (LGPL-3.0). */
@Mixin(EquipmentLayerRenderer.class)
public class Sky2MEquipmentLayerRendererMixin {

    @ModifyVariable(method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V", at = @At("HEAD"), argsOnly = true)
    private ResourceKey<EquipmentAsset> sky2m$customArmorModel(ResourceKey<EquipmentAsset> assetKey, @Local(argsOnly = true) ItemStack stack) {
        return Sky2MEquipmentLayerRendererMixinHooks.SLOT.get().customArmorModel(assetKey, stack);
    }
}
