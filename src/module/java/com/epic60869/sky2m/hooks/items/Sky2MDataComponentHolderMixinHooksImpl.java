package com.epic60869.sky2m.hooks.items;

import com.epic60869.sky2m.core.hook.items.Sky2MDataComponentHolderMixinHooks;
import com.epic60869.sky2m.custom.CustomAnimatedHelmetTextures;
import com.epic60869.sky2m.custom.CustomArmorTrims;
import com.epic60869.sky2m.custom.CustomConfigManager;
import com.epic60869.sky2m.custom.CustomHelmetTextures;
import com.epic60869.sky2m.custom.util.Compat;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.equipment.trim.ArmorTrim;

/** Ported from Skyblocker's DataComponentHolderMixin (LGPL-3.0). */
public final class Sky2MDataComponentHolderMixinHooksImpl implements Sky2MDataComponentHolderMixinHooks {
    @Override
    @SuppressWarnings("unchecked")
    public <T> T customComponents(Object self, T original, DataComponentType<? extends T> dataComponentType) {
        // This runs for every item model/glint/profile read, every frame: nothing is customised for most players.
        CustomConfigManager.GeneralConfig general = CustomConfigManager.get().general;
        if (dataComponentType == DataComponents.TRIM ? general.customArmorTrims.isEmpty()
            : dataComponentType == DataComponents.PROFILE ? general.customHelmetTextures.isEmpty() && general.customAnimatedHelmetTextures.isEmpty()
            : dataComponentType == DataComponents.ENCHANTMENT_GLINT_OVERRIDE ? general.customGlint.isEmpty()
            : general.customItemModel.isEmpty()) {
            return original;
        }
        if (!(self instanceof ItemStack stack) || !Compat.isOnSkyblock()) return original;

        String itemUuid = Compat.uuid(stack);
        if (itemUuid.isEmpty()) return original;

        if (dataComponentType == DataComponents.TRIM) {
            CustomArmorTrims.ArmorTrimId trimKey = general.customArmorTrims.get(itemUuid);

            if (trimKey != null) {
                return (T) CustomArmorTrims.getTrim(trimKey, (ArmorTrim) original);
            }
        } else if (dataComponentType == DataComponents.PROFILE && stack.is(Items.PLAYER_HEAD)) {
            // Normal head textures
            String tex = general.customHelmetTextures.get(itemUuid);

            if (tex != null) {
                return (T) CustomHelmetTextures.getProfile(tex);
            }

            // Animated heads
            String animatedTexId = general.customAnimatedHelmetTextures.get(itemUuid);
            ResolvableProfile frame = animatedTexId != null ? CustomAnimatedHelmetTextures.animateHeadTexture(animatedTexId) : null;

            if (frame != null) {
                return (T) frame;
            }
        } else if (dataComponentType == DataComponents.ENCHANTMENT_GLINT_OVERRIDE) {
            if (general.customGlint.containsKey(itemUuid)) {
                return (T) (Boolean) general.customGlint.getBoolean(itemUuid);
            }
        } else if (dataComponentType == DataComponents.ITEM_MODEL) {
            Identifier id = general.customItemModel.get(itemUuid);

            if (id != null) {
                return (T) id;
            }
        }
        return original;
    }
}
