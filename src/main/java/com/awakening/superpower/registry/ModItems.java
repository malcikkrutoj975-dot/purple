package com.awakening.superpower.registry;

import com.awakening.superpower.SuperpowerMod;
import com.awakening.superpower.item.CrimsonSigilItem;
import com.awakening.superpower.item.VioletCoreItem;
import com.awakening.superpower.item.AetherShardItem;
import net.minecraft.item.Item;
import net.minecraft.item.Rarity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModItems {
    public static final Item VIOLET_CORE = register("violet_core", new VioletCoreItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC)));
    public static final Item CRIMSON_SIGIL = register("crimson_sigil", new CrimsonSigilItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC)));
    public static final Item AETHER_SHARD = register("aether_shard", new AetherShardItem(new Item.Settings().maxCount(1).rarity(Rarity.RARE)));

    private ModItems() { }

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(SuperpowerMod.MOD_ID, name), item);
    }

    public static void register() { SuperpowerMod.LOGGER.info("Registering Superpower artifacts"); }
}
