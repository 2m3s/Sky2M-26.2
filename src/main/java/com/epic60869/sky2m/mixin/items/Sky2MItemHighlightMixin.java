package com.epic60869.sky2m.mixin.items;

import com.epic60869.sky2m.core.hook.items.Sky2MItemHighlightMixinHooks;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class Sky2MItemHighlightMixin {
    @Inject(method = "item(Lnet/minecraft/world/item/ItemStack;II)V", at = @At("TAIL"))
    private void sky2m$highlight(ItemStack stack, int x, int y, CallbackInfo ci) {
        Sky2MItemHighlightMixinHooks.SLOT.get().drawHighlight((GuiGraphicsExtractor) (Object) this, stack, x, y);
    }

    @Inject(method = "fakeItem(Lnet/minecraft/world/item/ItemStack;II)V", at = @At("TAIL"))
    private void sky2m$highlightFake(ItemStack stack, int x, int y, CallbackInfo ci) {
        Sky2MItemHighlightMixinHooks.SLOT.get().drawHighlight((GuiGraphicsExtractor) (Object) this, stack, x, y);
    }
}
