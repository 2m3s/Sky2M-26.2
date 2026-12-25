package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MMiningBlocksMixinHooks;
import com.epic60869.sky2m.features.mining.dwarven.PrecisionMining;
import com.epic60869.sky2m.features.mining.extras.PowderChestHelper;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;

public final class Sky2MMiningBlocksMixinHooksImpl implements Sky2MMiningBlocksMixinHooks {
    @Override
    public void miningBlock(ClientboundBlockUpdatePacket packet) {
        PrecisionMining.onBlockUpdate(packet.getPos(), packet.getBlockState());
        PowderChestHelper.onBlockUpdate(packet.getPos(), packet.getBlockState());
    }

    @Override
    public void miningBlocks(ClientboundSectionBlocksUpdatePacket packet) {
        packet.runUpdates((pos, state) -> {
            PrecisionMining.onBlockUpdate(pos, state);
            PowderChestHelper.onBlockUpdate(pos, state);
        });
    }
}
