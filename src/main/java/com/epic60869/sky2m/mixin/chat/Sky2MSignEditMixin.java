package com.epic60869.sky2m.mixin.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MSignEditAccess;
import com.epic60869.sky2m.core.hook.chat.Sky2MSignEditMixinHooks;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Misc > Sign Calculator: the value above SkyBlock's number signs, and sending it.
 * Misc > Sign Autofill: the suggested bazaar/auction price or amount, filled in and selected.
 * Misc > Enter Confirms Signs: Enter sends the sign like Done instead of moving to the next line.
 */
@Mixin(AbstractSignEditScreen.class)
public abstract class Sky2MSignEditMixin extends Screen implements Sky2MSignEditAccess {
    @Shadow @Final private String[] messages;
    @Shadow private TextFieldHelper signField;

    @Shadow
    private void setMessage(String message) {}

    @Shadow
    private void onDone() {}

    protected Sky2MSignEditMixin(Component title) {
        super(title);
    }

    @Override
    public String[] sky2m$messages() {
        return messages;
    }

    @Override
    public TextFieldHelper sky2m$signField() {
        return signField;
    }

    @Override
    public void sky2m$setMessage(String message) {
        setMessage(message);
    }

    @Override
    public void sky2m$onDone() {
        onDone();
    }

    @Override
    public Font sky2m$font() {
        return font;
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void sky2m$showValue(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Sky2MSignEditMixinHooks.SLOT.get().showValue((AbstractSignEditScreen) (Object) this, graphics);
    }

    @Inject(method = "onDone", at = @At("HEAD"))
    private void sky2m$sendValue(CallbackInfo ci) {
        Sky2MSignEditMixinHooks.SLOT.get().sendValue((AbstractSignEditScreen) (Object) this);
    }

    // The menu that opened the sign is still the current screen while the sign screen is built.
    @Inject(method = "<init>(Lnet/minecraft/world/level/block/entity/SignBlockEntity;ZZLnet/minecraft/network/chat/Component;)V", at = @At("RETURN"))
    private void sky2m$prepareAutofill(SignBlockEntity sign, boolean front, boolean filtered, Component title, CallbackInfo ci) {
        Sky2MSignEditMixinHooks.SLOT.get().prepareAutofill((AbstractSignEditScreen) (Object) this);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void sky2m$autofill(CallbackInfo ci) {
        Sky2MSignEditMixinHooks.SLOT.get().autofill((AbstractSignEditScreen) (Object) this);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void sky2m$enterConfirms(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        Sky2MSignEditMixinHooks.SLOT.get().enterConfirms((AbstractSignEditScreen) (Object) this, event, cir);
    }

    // After sky2m$sendValue, so a typed sum is already worked out.
    @Inject(method = "onDone", at = @At("HEAD"))
    private void sky2m$rememberAmount(CallbackInfo ci) {
        Sky2MSignEditMixinHooks.SLOT.get().rememberAmount((AbstractSignEditScreen) (Object) this);
    }
}
