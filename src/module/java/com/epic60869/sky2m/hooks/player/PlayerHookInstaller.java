package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MAvatarNameTagMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MCapeMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MCompactTabMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MEquipmentLayerRendererMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MFirstPersonModelMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MInventoryOwnNameTagMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MNameTagStateMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MOwnNameTagMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MPlayAsMobDispatcherMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MPlayAsMobRendererMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MPlayerInfoMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MPlayerNameTagMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MPlayerSizeMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MPlayerTabOverlayMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MTextDisplayNickMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MVisualArmorMixinHooks;
import com.epic60869.sky2m.core.hook.player.Sky2MWorldNickMixinHooks;

/** Fills every hook slot of the player mixins (name tags, nicks, capes, tab list, Play as Mob, Player Size). */
public final class PlayerHookInstaller {
    private PlayerHookInstaller() {}

    public static void install() {
        Sky2MAvatarNameTagMixinHooks.SLOT.set(new Sky2MAvatarNameTagMixinHooksImpl());
        Sky2MCapeMixinHooks.SLOT.set(new Sky2MCapeMixinHooksImpl());
        Sky2MCompactTabMixinHooks.SLOT.set(new Sky2MCompactTabMixinHooksImpl());
        Sky2MEquipmentLayerRendererMixinHooks.SLOT.set(new Sky2MEquipmentLayerRendererMixinHooksImpl());
        Sky2MFirstPersonModelMixinHooks.SLOT.set(new Sky2MFirstPersonModelMixinHooksImpl());
        Sky2MInventoryOwnNameTagMixinHooks.SLOT.set(new Sky2MInventoryOwnNameTagMixinHooksImpl());
        Sky2MNameTagStateMixinHooks.SLOT.set(new Sky2MNameTagStateMixinHooksImpl());
        Sky2MOwnNameTagMixinHooks.SLOT.set(new Sky2MOwnNameTagMixinHooksImpl());
        Sky2MPlayAsMobDispatcherMixinHooks.SLOT.set(new Sky2MPlayAsMobDispatcherMixinHooksImpl());
        Sky2MPlayAsMobRendererMixinHooks.SLOT.set(new Sky2MPlayAsMobRendererMixinHooksImpl());
        Sky2MPlayerInfoMixinHooks.SLOT.set(new Sky2MPlayerInfoMixinHooksImpl());
        Sky2MPlayerNameTagMixinHooks.SLOT.set(new Sky2MPlayerNameTagMixinHooksImpl());
        Sky2MPlayerSizeMixinHooks.SLOT.set(new Sky2MPlayerSizeMixinHooksImpl());
        Sky2MPlayerTabOverlayMixinHooks.SLOT.set(new Sky2MPlayerTabOverlayMixinHooksImpl());
        Sky2MTextDisplayNickMixinHooks.SLOT.set(new Sky2MTextDisplayNickMixinHooksImpl());
        Sky2MVisualArmorMixinHooks.SLOT.set(new Sky2MVisualArmorMixinHooksImpl());
        Sky2MWorldNickMixinHooks.SLOT.set(new Sky2MWorldNickMixinHooksImpl());
    }
}
