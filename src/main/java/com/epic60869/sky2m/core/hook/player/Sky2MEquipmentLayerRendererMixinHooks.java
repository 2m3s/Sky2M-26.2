package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;

public interface Sky2MEquipmentLayerRendererMixinHooks {
    HookSlot<Sky2MEquipmentLayerRendererMixinHooks> SLOT = HookSlot.of(new Sky2MEquipmentLayerRendererMixinHooks() {});

    default ResourceKey<EquipmentAsset> customArmorModel(ResourceKey<EquipmentAsset> assetKey, ItemStack stack) {
        return assetKey;
    }
}
