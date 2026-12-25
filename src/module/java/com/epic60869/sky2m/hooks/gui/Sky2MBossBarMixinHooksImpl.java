package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MBossBarMixinHooks;
import com.epic60869.sky2m.features.dungeons.BloodCamp;
import com.epic60869.sky2m.features.dungeons.BossBarHealth;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;

public final class Sky2MBossBarMixinHooksImpl implements Sky2MBossBarMixinHooks {
    @Override
    public Component barName(Component name, LerpingBossEvent event) {
        Component watcher = BloodCamp.watcherBarName(name, event.getProgress());
        return watcher != name ? watcher : BossBarHealth.barName(name, event.getProgress());
    }
}
