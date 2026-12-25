package com.epic60869.sky2m.mixin.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MSlotBackgroundMixinHooks;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks when an inventory screen is being drawn. The rarity background itself is drawn from
 * {@link Sky2MItemDrawBackgroundMixin} at each item draw, so it also works when another mod
 * (e.g. Skysoft's custom inventory) replaces vanilla's slot rendering and draws items itself.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class Sky2MSlotBackgroundMixin {
    @Inject(method = "extractContents", at = @At("HEAD"))
    private void sky2m$beginContainer(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        Sky2MSlotBackgroundMixinHooks.SLOT.get().beginContainer((AbstractContainerScreen<?>) (Object) this);
    }

    /** The equipped loadout's, active pet's, bestiary, Bazaar order, shard, infested plot, shopping list Bazaar search and Item List search highlights and completed commissions, behind the slot's item. */
    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void sky2m$slotBackground(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        Sky2MSlotBackgroundMixinHooks.SLOT.get().slotBackground(graphics, slot);
    }

    /** /s2 protect's star, slot labels (chest profit, pet level) and the Item List highlighter's dimming, drawn with the slot so tooltips cover them. */
    @Inject(method = "extractSlot", at = @At("TAIL"))
    private void sky2m$protectedSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        Sky2MSlotBackgroundMixinHooks.SLOT.get().slotForeground(graphics, slot);
    }

    @Inject(method = "extractContents", at = @At("RETURN"))
    private void sky2m$endContainer(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        Sky2MSlotBackgroundMixinHooks.SLOT.get().endContainer();
    }
}
