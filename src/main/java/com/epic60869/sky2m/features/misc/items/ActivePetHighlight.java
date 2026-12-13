package com.epic60869.sky2m.features.misc.items;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.misc.Sky2MNopoFeatures;
import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Highlights your summoned pet in the Pets menu. The pet's petInfo data says {@code "active":true}, and its lore
 * says "Click to despawn!" instead of "Click to summon!".
 */
public final class ActivePetHighlight {
    private static final RepoPattern INVENTORY = RepoPattern.of("misc.items.ActivePetHighlight.INVENTORY", "^(?:\\(\\d+/\\d+\\) )?Pets\\b");
    private static final RepoPattern ACTIVE_INFO = RepoPattern.of("misc.items.ActivePetHighlight.ACTIVE_INFO", "\"active\"\\s*:\\s*true");
    /** "[Lvl 87] Ender Dragon", or "⭐ [Lvl 87] Ender Dragon" when favourited. */
    private static final RepoPattern LEVEL = RepoPattern.of("misc.items.ActivePetHighlight.LEVEL", "\\[Lvl (\\d+)]");
    private static final float LABEL_SCALE = 0.75f;

    /** Per-stack results, so the pet data isn't re-read and re-parsed for every slot every frame. */
    private static final Map<ItemStack, PetData> CACHE = new WeakHashMap<>();
    /** The last screen title checked against {@link #INVENTORY}, by identity, and whether it matched. */
    private static Component lastTitle;
    private static boolean lastTitleMatches;

    private record PetData(boolean active, int level, int overflow) {}

    private ActivePetHighlight() {}

    public static boolean inPetsMenu(net.minecraft.client.gui.screens.Screen screen) {
        // No menu open: Slot Labels asks this for a pet in the hotbar (it crashed when a pet drop landed there).
        if (screen == null) return false;
        Component title = screen.getTitle();
        if (title != lastTitle) {
            lastTitle = title;
            lastTitleMatches = INVENTORY.matcher(Sky2MLocation.strip(title.getString())).find();
        }
        return lastTitleMatches;
    }

    private static PetData data(ItemStack stack) {
        return CACHE.computeIfAbsent(stack, s -> {
            Matcher m = LEVEL.matcher(Sky2MLocation.strip(s.getHoverName().getString()));
            int level = m.find() ? Integer.parseInt(m.group(1)) : -1;
            // Golden Dragons and other level 200 pets max at 200, the rest at 100.
            int overflow = level == 100 || level == 200 ? overflowLevel(s) : -1;
            return new PetData(isActivePet(s), level, overflow);
        });
    }

    /** Drawn behind the slot's item, from Sky2MSlotBackgroundMixin. */
    public static void renderSlot(GuiGraphicsExtractor graphics, Slot slot) {
        Sky2MConfig config = Sky2MConfig.current();
        if (config == null || !config.misc.pets.highlightActive) return;
        if (!Compat.isOnSkyblock() || slot.container instanceof Inventory) return;
        var screen = Minecraft.getInstance().gui.screen();
        if (!(screen instanceof AbstractContainerScreen<?>)) return;
        if (!inPetsMenu(screen)) return;
        ItemStack stack = slot.getItem();
        if (stack == null || stack.isEmpty() || !data(stack).active()) return;
        graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, colour(config.misc.pets.activeColor));
    }

    /** The pet's level over its item (bottom right, like a stack count), from Sky2MSlotBackgroundMixin. */
    public static void renderSlotLabel(GuiGraphicsExtractor graphics, Slot slot) {
        Sky2MConfig config = Sky2MConfig.current();
        if (config == null || !config.gui.slotLabels.petLevel || !slot.hasItem()) return;
        if (!Compat.isOnSkyblock() || slot.container instanceof Inventory) return;
        var screen = Minecraft.getInstance().gui.screen();
        if (!(screen instanceof AbstractContainerScreen<?>)) return;
        if (!inPetsMenu(screen)) return;
        PetData pet = data(slot.getItem());
        if (pet.level() < 0) return;
        int level = pet.level();
        // Golden Dragons and other level 200 pets max at 200, the rest at 100.
        boolean maxed = level == 100 || level == 200;
        if (maxed && config.misc.pets.showOverflowLevel) level = Math.max(level, pet.overflow());
        String text = String.valueOf(level);
        var font = Minecraft.getInstance().font;
        graphics.pose().pushMatrix();
        graphics.pose().translate(slot.x + 17, slot.y + 17);
        graphics.pose().scale(LABEL_SCALE, LABEL_SCALE);
        graphics.text(font, text, -font.width(text), -8, maxed ? 0xFFFFAA00 : 0xFFFFFFFF, true);
        graphics.pose().popMatrix();
    }

    /** The pet's level from its petInfo exp, past 100/200; -1 if it has no petInfo. */
    private static int overflowLevel(ItemStack stack) {
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) return -1;
        try {
            String petInfo = Compat.customDataView(stack).getStringOr("petInfo", "");
            if (petInfo.isBlank()) return -1;
            JsonObject json = JsonParser.parseString(petInfo).getAsJsonObject();
            if (!json.has("exp")) return -1;
            String tier = json.has("tier") ? json.get("tier").getAsString() : "LEGENDARY";
            return Sky2MNopoFeatures.petLevel(json.get("exp").getAsFloat(), tier);
        } catch (Exception e) {
            return -1;
        }
    }

    private static boolean isActivePet(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom != null) {
            String petInfo = Compat.customDataView(stack).getStringOr("petInfo", "");
            if (!petInfo.isBlank()) return ACTIVE_INFO.matcher(petInfo).find();
        }
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) return false;
        for (Component line : lore.lines()) {
            if (line.getString().contains("Click to despawn")) return true;
        }
        return false;
    }

    private static int colour(String value) {
        try {
            return com.epic60869.sky2m.custom.util.ChromaColours.parse(value).getEffectiveColourRGB();
        } catch (Exception e) {
            return 0xAA55FF55;
        }
    }
}
