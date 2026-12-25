package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MWitherDragonsMixinHooks;
import com.epic60869.sky2m.features.dungeons.WitherDragons;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;

/** Dungeons > M7 Dragons and Relics: dragon spawn particles and dragon health updates (WitherDragons). */
public final class Sky2MWitherDragonsMixinHooksImpl implements Sky2MWitherDragonsMixinHooks {
    @Override
    public void dragonParticle(ClientboundLevelParticlesPacket packet) {
        WitherDragons.onParticle(packet);
    }

    @Override
    public void dragonData(ClientboundSetEntityDataPacket packet) {
        WitherDragons.onEntityData(packet.id());
    }
}
