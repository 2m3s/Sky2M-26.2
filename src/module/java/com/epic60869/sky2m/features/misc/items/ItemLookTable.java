package com.epic60869.sky2m.features.misc.items;

import com.epic60869.sky2m.custom.LegacyMaterials;
import com.epic60869.sky2m.custom.util.Compat;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Icons for SkyBlock item ids, for screens that build items from ids (the profile viewer) when neither the NEU repo nor
 * Hypixel's item list can draw them (newer items come out as a barrier or plain paper). Hypixel's model when its pack is
 * loaded, else the item's head skin, vanilla item or a texture of ours.
 * <p>
 * The item table and textures come from Killer560's Mod (packdisabler/), MIT License, Copyright (c) 2026 Killer560
 * (made from Hypixel's item API and the NotEnoughUpdates-REPO, MIT). Old 1.8 item ids go through Sky2M's
 * LegacyMaterials. This was the item table of the removed Pack Disabler.
 */
public final class ItemLookTable {
    /** One item's look: a head skin hash, a modern vanilla id, a 1.8 "id:damage", or a texture of our own; plus Hypixel's model and its glint. */
    private record Look(String skin, String vanilla, String legacy, String own, String hypixel, boolean glint) {}

    private static volatile Map<String, Look> looks;
    private static final Map<String, ItemStack> ICONS = new ConcurrentHashMap<>();

    private ItemLookTable() {}

    private static Map<String, Look> looks() {
        Map<String, Look> map = looks;
        if (map != null) return map;
        synchronized (ItemLookTable.class) {
            if (looks != null) return looks;
            Map<String, Look> loaded = new HashMap<>();
            try (InputStream in = ItemLookTable.class.getResourceAsStream("/assets/sky2m/skyblock/item_looks.json")) {
                if (in != null) {
                    JsonObject items = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("items");
                    for (Map.Entry<String, JsonElement> e : items.entrySet()) {
                        JsonObject o = e.getValue().getAsJsonObject();
                        loaded.put(e.getKey(), new Look(str(o, "s"), str(o, "i"), str(o, "l"), str(o, "o"), str(o, "m"),
                            o.has("e") && o.get("e").getAsInt() != 0));
                    }
                }
            } catch (Exception e) {
                System.err.println("[Sky2M] Couldn't read the item look table: " + e.getMessage());
            }
            looks = loaded;
            return loaded;
        }
    }

    private static String str(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : null;
    }

    /** An icon for a SkyBlock id, or null if the table doesn't know it. */
    public static ItemStack icon(String id) {
        if (id == null || id.isEmpty()) return null;
        Look look = look(id);
        if (look == null) return null;
        Identifier hypixel = look.hypixel() == null ? null : Identifier.tryParse(look.hypixel());
        boolean hypixelLoaded = hypixel != null && com.epic60869.sky2m.custom.RepoItems.hasItemModel(hypixel);
        ItemStack cached = ICONS.get(id);
        // Hypixel's models come and go with its pack: rebuild when that changed.
        if (cached != null && hypixel != null && hypixel.equals(cached.get(DataComponents.ITEM_MODEL)) != hypixelLoaded) cached = null;
        if (cached == null) {
            cached = buildIcon(id, look, hypixelLoaded ? hypixel : null);
            ICONS.put(id, cached);
        }
        return cached.isEmpty() ? null : cached.copy();
    }

    private static ItemStack buildIcon(String id, Look look, Identifier hypixel) {
        ItemStack stack;
        if (hypixel != null) {
            stack = new ItemStack(Items.PAPER);
            stack.set(DataComponents.ITEM_MODEL, hypixel);
        } else if (look.skin() != null) {
            stack = new ItemStack(Items.PLAYER_HEAD);
            stack.set(DataComponents.PROFILE, profile(look.skin()));
        } else {
            Item item = vanillaItem(look);
            if (item != null) {
                stack = new ItemStack(item);
            } else if (look.own() != null) {
                stack = new ItemStack(Items.PAPER);
                stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("sky2m", "packdisabler/" + look.own()));
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (look.glint()) stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id);
        stack.set(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
        return stack;
    }

    private static ResolvableProfile profile(String skin) {
        String json = "{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/" + skin + "\"}}}";
        String texture = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        // The same skin always gets the same id, so the game's skin cache treats it as one head.
        UUID uuid = UUID.nameUUIDFromBytes(skin.getBytes(StandardCharsets.UTF_8));
        return ResolvableProfile.createResolved(new GameProfile(uuid, "sky2m", Compat.propertyMapWithTexture(texture)));
    }

    /** The row for "INK_SACK:3", or NEU's "INK_SACK-3". */
    private static Look look(String id) {
        Map<String, Look> map = looks();
        Look look = map.get(id);
        if (look == null && id.indexOf('-') >= 0) look = map.get(id.replace('-', ':'));
        return look;
    }

    private static Item vanillaItem(Look look) {
        if (look.vanilla() != null) {
            Identifier id = Identifier.tryParse("minecraft:" + look.vanilla());
            Item item = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (item != null && item != Items.AIR) return item;
        }
        if (look.legacy() != null) {
            // "minecraft:ink_sack:3", "minecraft:gold_sword"
            String legacy = look.legacy().startsWith("minecraft:") ? look.legacy().substring("minecraft:".length()) : look.legacy();
            int colon = legacy.lastIndexOf(':');
            String name = colon > 0 ? legacy.substring(0, colon) : legacy;
            int damage = 0;
            try {
                if (colon > 0) damage = Integer.parseInt(legacy.substring(colon + 1));
            } catch (NumberFormatException ignored) {}
            if (name.equals("paper") || name.equals("skull") || name.equals("skull_item")) return null;
            Identifier id = Identifier.tryParse(LegacyMaterials.modern(name, damage));
            Item item = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (item != null && item != Items.AIR && item != Items.PAPER && item != Items.PLAYER_HEAD) return item;
        }
        return null;
    }
}
