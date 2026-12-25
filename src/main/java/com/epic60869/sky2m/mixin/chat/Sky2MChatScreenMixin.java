package com.epic60869.sky2m.mixin.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MChatScreenAccess;
import com.epic60869.sky2m.core.hook.chat.Sky2MChatScreenMixinHooks;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class Sky2MChatScreenMixin implements Sky2MChatScreenAccess {
    @Shadow
    protected EditBox input;

    @Shadow
    private ChatComponent.DisplayMode displayMode;

    @Shadow
    private boolean handleComponentClicked(Style style, boolean insert) {
        return false;
    }

    @Shadow
    private boolean insertionClickMode() {
        return false;
    }

    @Override
    public EditBox sky2m$input() {
        return input;
    }

    @Override
    public ChatComponent.DisplayMode sky2m$displayMode() {
        return displayMode;
    }

    @Override
    public boolean sky2m$insertionClickMode() {
        return insertionClickMode();
    }

    @Override
    public boolean sky2m$handleComponentClicked(Style style, boolean insert) {
        return handleComponentClicked(style, insert);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void sky2m$sendChannelMessage(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        Sky2MChatScreenMixinHooks.SLOT.get().sendChannelMessage((ChatScreen) (Object) this, event, cir);
    }

    /** Image preview when hovering an image link in chat. */
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void sky2m$currentChatDisplay(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Sky2MChatScreenMixinHooks.SLOT.get().currentChatDisplay((ChatScreen) (Object) this, graphics, mouseX, mouseY);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void sky2m$imagePreview(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Sky2MChatScreenMixinHooks.SLOT.get().imagePreview((ChatScreen) (Object) this, graphics, mouseX, mouseY);
    }

    /** Chat Tabs: clicking a tab, Ctrl+F, and Enter while searching. */
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void sky2m$chatTabsClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        Sky2MChatScreenMixinHooks.SLOT.get().chatTabsClick((ChatScreen) (Object) this, event, cir);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void sky2m$chatTabsKey(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        Sky2MChatScreenMixinHooks.SLOT.get().chatTabsKey((ChatScreen) (Object) this, event, cir);
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void sky2m$chatTabsClosed(CallbackInfo ci) {
        Sky2MChatScreenMixinHooks.SLOT.get().chatTabsClosed();
    }

    /** Side Chat: the mouse wheel scrolls it while the mouse is over it. */
    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void sky2m$sideChatScroll(double mouseX, double mouseY, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir) {
        Sky2MChatScreenMixinHooks.SLOT.get().sideChatScroll(mouseX, mouseY, scrollY, cir);
    }

    /** Side Chat: clicking a message's clickable part, like in chat. */
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void sky2m$sideChatClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        Sky2MChatScreenMixinHooks.SLOT.get().sideChatClick((ChatScreen) (Object) this, event, cir);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void sky2m$sideChatHover(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Sky2MChatScreenMixinHooks.SLOT.get().sideChatHover((ChatScreen) (Object) this, graphics, mouseX, mouseY);
    }
}
