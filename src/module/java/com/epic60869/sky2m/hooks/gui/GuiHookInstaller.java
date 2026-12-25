package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.*;

/** Puts the feature module's code in every hook slot of the {@code gui} mixins. */
public final class GuiHookInstaller {
    private GuiHookInstaller() {}

    public static void install() {
        Sky2MAutoScaleMixinHooks.SLOT.set(new Sky2MAutoScaleMixinHooksImpl());
        Sky2MAutoScaleScreenMixinHooks.SLOT.set(new Sky2MAutoScaleScreenMixinHooksImpl());
        Sky2MBeforeContainerTooltipMixinHooks.SLOT.set(new Sky2MBeforeContainerTooltipMixinHooksImpl());
        Sky2MBossBarMixinHooks.SLOT.set(new Sky2MBossBarMixinHooksImpl());
        Sky2MButtonStyleMixinHooks.SLOT.set(new Sky2MButtonStyleMixinHooksImpl());
        Sky2MChromaTextMixinHooks.SLOT.set(new Sky2MChromaTextMixinHooksImpl());
        Sky2MContainerTooltipMixinHooks.SLOT.set(new Sky2MContainerTooltipMixinHooksImpl());
        Sky2MCroesusSlotMixinHooks.SLOT.set(new Sky2MCroesusSlotMixinHooksImpl());
        Sky2MCustomFontMixinHooks.SLOT.set(new Sky2MCustomFontMixinHooksImpl());
        Sky2MCustomGuiContainerMixinHooks.SLOT.set(new Sky2MCustomGuiContainerMixinHooksImpl());
        Sky2MCustomGuiScreenMixinHooks.SLOT.set(new Sky2MCustomGuiScreenMixinHooksImpl());
        Sky2MCustomWardrobeBackgroundMixinHooks.SLOT.set(new Sky2MCustomWardrobeBackgroundMixinHooksImpl());
        Sky2MCustomWardrobeMixinHooks.SLOT.set(new Sky2MCustomWardrobeMixinHooksImpl());
        Sky2MEffectsInInventoryMixinHooks.SLOT.set(new Sky2MEffectsInInventoryMixinHooksImpl());
        Sky2MEmblemFontMixinHooks.SLOT.set(new Sky2MEmblemFontMixinHooksImpl());
        Sky2MHideMenuMixinHooks.SLOT.set(new Sky2MHideMenuMixinHooksImpl());
        Sky2MHotbarBackgroundMixinHooks.SLOT.set(new Sky2MHotbarBackgroundMixinHooksImpl());
        Sky2MLeapMenuBackgroundMixinHooks.SLOT.set(new Sky2MLeapMenuBackgroundMixinHooksImpl());
        Sky2MLeapMenuMixinHooks.SLOT.set(new Sky2MLeapMenuMixinHooksImpl());
        Sky2MQuickNavMixinHooks.SLOT.set(new Sky2MQuickNavMixinHooksImpl());
        Sky2MScreenChangeMixinHooks.SLOT.set(new Sky2MScreenChangeMixinHooksImpl());
        Sky2MSlotBackgroundMixinHooks.SLOT.set(new Sky2MSlotBackgroundMixinHooksImpl());
        Sky2MStorageOverlayBackgroundMixinHooks.SLOT.set(new Sky2MStorageOverlayBackgroundMixinHooksImpl());
        Sky2MTooltipMixinHooks.SLOT.set(new Sky2MTooltipMixinHooksImpl());
        Sky2MTooltipScrollMixinHooks.SLOT.set(new Sky2MTooltipScrollMixinHooksImpl());
    }
}
