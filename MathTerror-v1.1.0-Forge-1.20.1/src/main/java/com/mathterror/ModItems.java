package com.mathterror;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MathTerror.MOD_ID);

    /** Troféu que o Wendigo dropa quando morre. */
    public static final RegistryObject<Item> WENDIGO_ANTLER = ITEMS.register("wendigo_antler",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> WENDIGO_SPAWN_EGG = ITEMS.register("wendigo_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.WENDIGO, 0x3A3532, 0xD6CCAA, new Item.Properties()));

    private ModItems() {}
}
