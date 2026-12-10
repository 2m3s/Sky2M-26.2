package com.epic60869.sky2m.features.misc.playasmob;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.fish.Salmon;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.item.DyeColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The variants a Play as Mob mob can be drawn as: an axolotl's colour, a cat's coat, a sheep's wool and so on. A look
 * with a variant is stored as "{@code mob:variant}" ("axolotl:blue"); the variant is set on the stand-in with the same
 * data component a spawn egg or a bucket uses. Fixed variants come from their enum; data-driven ones (cat, wolf, frog,
 * pig, cow, chicken) from the registries of the world you're in, so a menu opened outside a world only lists the fixed ones.
 */
public final class PlayAsMobVariants {

    /** A variant: its key in the stored look ("blue") and its name in the menu ("Blue"). */
    public record Choice(String key, String name) {}

    private record Kind<T>(DataComponentType<T> component, Supplier<List<Map.Entry<String, T>>> values) {
        List<Choice> choices() {
            List<Choice> out = new ArrayList<>();
            for (Map.Entry<String, T> e : values.get()) out.add(new Choice(e.getKey(), title(e.getKey())));
            return out;
        }

        boolean apply(LivingEntity entity, String key) {
            for (Map.Entry<String, T> e : values.get()) {
                if (e.getKey().equals(key)) {
                    entity.setComponent(component, e.getValue());
                    return true;
                }
            }
            return false;
        }
    }

    private static final Map<String, Kind<?>> KINDS = Map.ofEntries(
        Map.entry("axolotl", fixed(DataComponents.AXOLOTL_VARIANT, Axolotl.Variant.values())),
        Map.entry("fox", fixed(DataComponents.FOX_VARIANT, Fox.Variant.values())),
        Map.entry("parrot", fixed(DataComponents.PARROT_VARIANT, Parrot.Variant.values())),
        Map.entry("mooshroom", fixed(DataComponents.MOOSHROOM_VARIANT, MushroomCow.Variant.values())),
        Map.entry("rabbit", fixed(DataComponents.RABBIT_VARIANT, Rabbit.Variant.values())),
        Map.entry("horse", fixed(DataComponents.HORSE_VARIANT, net.minecraft.world.entity.animal.equine.Variant.values())),
        Map.entry("llama", fixed(DataComponents.LLAMA_VARIANT, Llama.Variant.values())),
        Map.entry("trader_llama", fixed(DataComponents.LLAMA_VARIANT, Llama.Variant.values())),
        Map.entry("salmon", fixed(DataComponents.SALMON_SIZE, Salmon.Variant.values())),
        Map.entry("tropical_fish", fixed(DataComponents.TROPICAL_FISH_PATTERN, TropicalFish.Pattern.values())),
        Map.entry("sheep", fixed(DataComponents.SHEEP_COLOR, DyeColor.values())),
        Map.entry("cat", registry(DataComponents.CAT_VARIANT, Registries.CAT_VARIANT)),
        Map.entry("wolf", registry(DataComponents.WOLF_VARIANT, Registries.WOLF_VARIANT)),
        Map.entry("frog", registry(DataComponents.FROG_VARIANT, Registries.FROG_VARIANT)),
        Map.entry("pig", registry(DataComponents.PIG_VARIANT, Registries.PIG_VARIANT)),
        Map.entry("cow", registry(DataComponents.COW_VARIANT, Registries.COW_VARIANT)),
        Map.entry("chicken", registry(DataComponents.CHICKEN_VARIANT, Registries.CHICKEN_VARIANT)),
        Map.entry("villager", builtIn(DataComponents.VILLAGER_VARIANT, BuiltInRegistries.VILLAGER_TYPE)),
        Map.entry("zombie_villager", builtIn(DataComponents.VILLAGER_VARIANT, BuiltInRegistries.VILLAGER_TYPE)));

    private PlayAsMobVariants() {}

    private static <T extends StringRepresentable> Kind<T> fixed(DataComponentType<T> component, T[] values) {
        List<Map.Entry<String, T>> list = new ArrayList<>();
        for (T v : values) list.add(Map.entry(v.getSerializedName(), v));
        List<Map.Entry<String, T>> fixed = List.copyOf(list);
        return new Kind<>(component, () -> fixed);
    }

    /** Variants from the world's registries (data-driven: a server could add its own). */
    private static <T> Kind<Holder<T>> registry(DataComponentType<Holder<T>> component, ResourceKey<Registry<T>> key) {
        return new Kind<>(component, () -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return List.of();
            List<Map.Entry<String, Holder<T>>> out = new ArrayList<>();
            mc.level.registryAccess().lookup(key).ifPresent(reg -> reg.listElements()
                .forEach(h -> out.add(Map.<String, Holder<T>>entry(h.key().identifier().getPath(), h))));
            return out;
        });
    }

    private static <T> Kind<Holder<T>> builtIn(DataComponentType<Holder<T>> component, Registry<T> registry) {
        return new Kind<>(component, () -> {
            List<Map.Entry<String, Holder<T>>> out = new ArrayList<>();
            registry.listElements().forEach(h -> out.add(Map.<String, Holder<T>>entry(h.key().identifier().getPath(), h)));
            return out;
        });
    }

    /** The variants {@code mob} can be picked in, empty for a mob without any (or none known yet). */
    public static List<Choice> choices(String mob) {
        Kind<?> kind = KINDS.get(mob);
        if (kind == null) return List.of();
        try {
            return kind.choices();
        } catch (Throwable t) {
            return List.of();
        }
    }

    /** Whether {@code mob} has variants at all (cat, axolotl...), without needing a world. */
    public static boolean hasVariants(String mob) {
        return KINDS.containsKey(mob);
    }

    /** Sets {@code variant} on the stand-in; false (left as it is) when the mob doesn't have it. */
    public static boolean apply(LivingEntity entity, String mob, String variant) {
        Kind<?> kind = KINDS.get(mob);
        if (kind == null || variant == null || variant.isEmpty()) return false;
        try {
            return kind.apply(entity, variant);
        } catch (Throwable t) {
            return false;
        }
    }

    /** "all_black" -> "All Black". Public for the game test. */
    public static String title(String key) {
        StringBuilder out = new StringBuilder();
        for (String word : key.split("_")) {
            if (word.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1).toLowerCase(Locale.ROOT));
        }
        return out.toString();
    }
}
