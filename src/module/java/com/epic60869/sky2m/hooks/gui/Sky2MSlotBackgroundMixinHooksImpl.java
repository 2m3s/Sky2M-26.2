package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MSlotBackgroundMixinHooks;
import com.epic60869.sky2m.features.combat.BestiaryOverlay;
import com.epic60869.sky2m.features.dungeons.DungeonChestProfit;
import com.epic60869.sky2m.features.dungeons.DupeClass;
import com.epic60869.sky2m.features.dungeons.PartyFinderHelper;
import com.epic60869.sky2m.features.foraging.ForagingBeaconSolver;
import com.epic60869.sky2m.features.garden.PestFinder;
import com.epic60869.sky2m.features.garden.visitor.GardenVisitors;
import com.epic60869.sky2m.features.itemlist.ItemList;
import com.epic60869.sky2m.features.mining.dwarven.CommissionClaimHighlight;
import com.epic60869.sky2m.features.mining.dwarven.HotxOverlay;
import com.epic60869.sky2m.features.misc.items.ActivePetHighlight;
import com.epic60869.sky2m.features.misc.items.AuctionHighlight;
import com.epic60869.sky2m.features.misc.items.ItemQuality;
import com.epic60869.sky2m.features.misc.items.LoadoutHighlight;
import com.epic60869.sky2m.features.misc.items.ShardLevelUpHighlight;
import com.epic60869.sky2m.features.misc.items.Sky2MItemBackgrounds;
import com.epic60869.sky2m.features.misc.items.SlotLocking;
import com.epic60869.sky2m.features.portfolio.BazaarNotifications;
import com.epic60869.sky2m.features.skills.SkillProgress;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

public final class Sky2MSlotBackgroundMixinHooksImpl implements Sky2MSlotBackgroundMixinHooks {
    @Override
    public void beginContainer(AbstractContainerScreen<?> screen) {
        Sky2MItemBackgrounds.beginContainer(screen);
    }

    @Override
    public void slotBackground(GuiGraphicsExtractor graphics, Slot slot) {
        LoadoutHighlight.renderSlot(graphics, slot);
        ActivePetHighlight.renderSlot(graphics, slot);
        BestiaryOverlay.renderSlot(graphics, slot);
        DungeonChestProfit.renderSlotBackground(graphics, slot);
        BazaarNotifications.renderSlot(graphics, slot);
        ShardLevelUpHighlight.renderSlot(graphics, slot);
        AuctionHighlight.renderSlot(graphics, slot);
        PestFinder.renderSlot(graphics, slot);
        GardenVisitors.renderSlot(graphics, slot);
        DupeClass.renderSlot(graphics, slot);
        PartyFinderHelper.renderSlot(graphics, slot);
        ItemList.renderSlot(graphics, slot);
        ForagingBeaconSolver.renderSlotBackground(graphics, slot);
        HotxOverlay.renderSlotBackground(graphics, slot);
        CommissionClaimHighlight.renderSlot(graphics, slot);
    }

    @Override
    public void slotForeground(GuiGraphicsExtractor graphics, Slot slot) {
        SlotLocking.renderSlot(graphics, slot);
        DungeonChestProfit.renderSlotLabel(graphics, slot);
        ActivePetHighlight.renderSlotLabel(graphics, slot);
        ItemQuality.renderSlot(graphics, slot);
        ItemList.renderSlotDim(graphics, slot);
        ForagingBeaconSolver.renderSlotLabel(graphics, slot);
        HotxOverlay.renderSlotLabel(graphics, slot);
        SkillProgress.renderSlotLabel(graphics, slot);
        PartyFinderHelper.renderSlotLabel(graphics, slot);
        GardenVisitors.renderSlotOverlay(graphics, slot);
    }

    @Override
    public void endContainer() {
        Sky2MItemBackgrounds.endContainer();
    }
}
