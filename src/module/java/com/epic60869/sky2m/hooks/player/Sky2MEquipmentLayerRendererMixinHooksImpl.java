package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MEquipmentLayerRendererMixinHooks;
import com.epic60869.sky2m.custom.CustomConfigManager;
import com.epic60869.sky2m.custom.util.Compat;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** Custom armor models. Ported from Skyblocker's EquipmentLayerRendererMixin (LGPL-3.0). */
public final class Sky2MEquipmentLayerRendererMixinHooksImpl implements Sky2MEquipmentLayerRendererMixinHooks {
    @Override
    public ResourceKey<EquipmentAsset> customArmorModel(ResourceKey<EquipmentAsset> assetKey, ItemStack stack) {
        if (!CustomConfigManager.get().general.customArmorModel.isEmpty() && Compat.isOnSkyblock()) {
            String uuid = Compat.uuid(stack);
            if (!uuid.isEmpty()) {
                Identifier identifier = CustomConfigManager.get().general.customArmorModel.get(uuid);
                return identifier == null ? assetKey : ResourceKey.create(EquipmentAssets.ROOT_ID, identifier);
            }
        }

        return assetKey;
    }
}
