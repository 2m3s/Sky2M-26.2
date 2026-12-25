// Moved out of the sb mixins (ported from Skyblocker, LGPL-3.0) so the feature module can be reloaded.
package com.epic60869.sky2m.hooks.sb;

import com.epic60869.sky2m.core.hook.sb.ClientPacketListenerMixinHooks;
import com.epic60869.sky2m.sb.skyblock.dungeon.DungeonScore;
import com.epic60869.sky2m.sb.skyblock.dungeon.puzzle.TeleportMaze;
import com.epic60869.sky2m.sb.skyblock.dungeon.secrets.DungeonManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The mixin catches every exception and linkage error these throw, so a failing hook never disconnects you. */
public class ClientPacketListenerMixinHooksImpl implements ClientPacketListenerMixinHooks {
	@Override
	public void onTeleport(ClientboundPlayerPositionPacket packet, BlockPos beforeTeleport) {
		Minecraft minecraft = Minecraft.getInstance();
		if (beforeTeleport != null) {
			TeleportMaze.INSTANCE.onTeleport(minecraft, beforeTeleport, minecraft.player.blockPosition().immutable());
		}
		com.epic60869.sky2m.features.dungeons.OdinPuzzleSolvers.onTeleport(packet, beforeTeleport);
		com.epic60869.sky2m.features.misc.visual.CustomSounds.onTeleportPacket();
	}

	@Override
	public void onItemPickup(ItemEntity itemEntity) {
		DungeonManager.onItemPickup(itemEntity);
		com.epic60869.sky2m.features.dungeons.SecretChime.onItemPickup(itemEntity);
	}

	@Override
	public void onEntityDeath(Entity entity) {
		DungeonScore.handleEntityDeath(entity);
		com.epic60869.sky2m.features.dungeons.WitherBladeBats.onBatGone(entity);
		com.epic60869.sky2m.features.combat.ZealotCounter.onEntityDeath(entity);
		com.epic60869.sky2m.features.misc.visual.CustomSounds.onEntityDeath(entity);
		com.epic60869.sky2m.features.misc.social.CarryTracker.onEntityDeath(entity);
	}

	@Override
	public void onMapItemData(ClientboundMapItemDataPacket packet) {
		com.epic60869.sky2m.sb.skyblock.dungeon.DungeonMapTexture.onMapItemDataUpdate(packet.mapId(), packet.colorPatch().isPresent());
	}

	@Override
	public void onSound(ClientboundSoundPacket packet, CallbackInfo ci) {
		com.epic60869.sky2m.features.dungeons.DungeonRoutes.onSound(packet.getSound().value(), packet.getX(), packet.getY(), packet.getZ());
		com.epic60869.sky2m.features.dungeons.SecretChime.onSound(packet.getSound().value(), packet.getX(), packet.getY(), packet.getZ(), packet.getVolume());
		com.epic60869.sky2m.features.dungeons.RagAxe.onSound(packet.getSound().value(), packet.getPitch());
		// Custom Sounds: your teleport and leap sounds swapped for your own.
		if (com.epic60869.sky2m.features.misc.visual.CustomSounds.onSound(packet.getSound().value(), packet.getX(), packet.getY(), packet.getZ(), packet.getVolume(), packet.getPitch())) ci.cancel();
	}
}
