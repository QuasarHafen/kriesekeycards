package de.finn.kriesekeycards;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class ModItems {
    public static final KeycardItem[] KEYCARDS = new KeycardItem[KeycardItem.MAX_LEVEL];

    static {
        for (int level = 1; level <= KeycardItem.MAX_LEVEL; level++) {
            ResourceKey<Item> key = key("keycard_" + level);
            Rarity rarity = level >= 5 ? Rarity.EPIC : level >= 4 ? Rarity.RARE : level >= 3 ? Rarity.UNCOMMON : Rarity.COMMON;
            KEYCARDS[level - 1] = Registry.register(BuiltInRegistries.ITEM, key,
                    new KeycardItem(level, new Item.Properties().setId(key).stacksTo(1).rarity(rarity)));
        }
    }

    public static final Item KEYCARD_READER = Registry.register(BuiltInRegistries.ITEM, key("keycard_reader"),
            new BlockItem(ModBlocks.KEYCARD_READER, new Item.Properties()
                    .setId(key("keycard_reader")).useBlockDescriptionPrefix()));

    public static final Item SECURITY_DOOR = Registry.register(BuiltInRegistries.ITEM, key("security_door"),
            new DoubleHighBlockItem(ModBlocks.SECURITY_DOOR, new Item.Properties()
                    .setId(key("security_door")).useBlockDescriptionPrefix()));

    private static ResourceKey<Item> key(String name) {
        return ResourceKey.create(Registries.ITEM, KrieseKeycards.id(name));
    }

    private ModItems() {}

    public static void init() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> {
            for (KeycardItem card : KEYCARDS) output.accept(card);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(output -> {
            output.accept(KEYCARD_READER);
            output.accept(SECURITY_DOOR);
        });
    }
}
