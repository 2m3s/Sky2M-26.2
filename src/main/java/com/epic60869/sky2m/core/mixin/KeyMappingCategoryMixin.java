package com.epic60869.sky2m.core.mixin;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** A reloaded module registers its key categories again: hand back the existing one instead of failing. */
@Mixin(KeyMapping.Category.class)
public abstract class KeyMappingCategoryMixin {
    @Shadow @Final private static List<KeyMapping.Category> SORT_ORDER;

    @Inject(method = "register(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/KeyMapping$Category;", at = @At("HEAD"), cancellable = true)
    private static void sky2m$existing(Identifier id, CallbackInfoReturnable<KeyMapping.Category> cir) {
        for (KeyMapping.Category category : SORT_ORDER) {
            if (category.id().equals(id)) {
                cir.setReturnValue(category);
                return;
            }
        }
    }
}
