package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;

public interface Sky2MWitherDragonsMixinHooks {
    HookSlot<Sky2MWitherDragonsMixinHooks> SLOT = HookSlot.of(new Sky2MWitherDragonsMixinHooks() {});

    default void dragonParticle(ClientboundLevelParticlesPacket packet) {}

    default void dragonData(ClientboundSetEntityDataPacket packet) {}
}
