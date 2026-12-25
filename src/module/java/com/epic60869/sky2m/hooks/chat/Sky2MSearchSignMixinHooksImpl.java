package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MSearchSignMixinHooks;
import com.epic60869.sky2m.features.misc.system.SearchOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

public final class Sky2MSearchSignMixinHooksImpl implements Sky2MSearchSignMixinHooks {
    @Override
    public void searchOverlay(SignBlockEntity sign, boolean front, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        String[] lines = Arrays.stream(sign.getText(front).getMessages(false)).map(Component::getString).toArray(String[]::new);
        // The Bazaar or Auction House menu is still open when Hypixel opens its search sign.
        boolean opened = SearchOverlay.open(lines, mc.gui.screen(), search -> {
            if (mc.getConnection() != null) {
                mc.getConnection().send(new ServerboundSignUpdatePacket(sign.getBlockPos(), front, search[0], search[1],
                    lines.length > 2 ? lines[2] : "", lines.length > 3 ? lines[3] : ""));
            }
            mc.gui.setScreen(null);
        });
        if (opened) ci.cancel();
    }
}
