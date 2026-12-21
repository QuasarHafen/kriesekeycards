package de.finn.kriesekeycards;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    /** Explosionsresistenz wie Grundgestein. */
    private static final float BLAST_PROOF = 3_600_000.0f;

    public static final ResourceKey<Block> READER_KEY = key("keycard_reader");
    public static final ResourceKey<Block> DOOR_KEY = key("security_door");

    public static final KeycardReaderBlock KEYCARD_READER = Registry.register(BuiltInRegistries.BLOCK, READER_KEY,
            new KeycardReaderBlock(BlockBehaviour.Properties.of()
                    .setId(READER_KEY)
                    .mapColor(MapColor.METAL)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(3.0f, BLAST_PROOF)
                    .noOcclusion()
                    .pushReaction(PushReaction.IMMOVEABLE)));

    public static final SecurityDoorBlock SECURITY_DOOR = Registry.register(BuiltInRegistries.BLOCK, DOOR_KEY,
            new SecurityDoorBlock(BlockBehaviour.Properties.of()
                    .setId(DOOR_KEY)
                    .mapColor(MapColor.METAL)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(5.0f, BLAST_PROOF)
                    .noOcclusion()
                    .pushReaction(PushReaction.IMMOVEABLE)));

    public static final BlockEntityType<KeycardReaderBlockEntity> READER_BE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, KrieseKeycards.id("keycard_reader"),
            FabricBlockEntityTypeBuilder.create(KeycardReaderBlockEntity::new, KEYCARD_READER).build());

    public static final BlockEntityType<SecurityDoorBlockEntity> DOOR_BE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, KrieseKeycards.id("security_door"),
            FabricBlockEntityTypeBuilder.create(SecurityDoorBlockEntity::new, SECURITY_DOOR).build());

    private static ResourceKey<Block> key(String name) {
        return ResourceKey.create(Registries.BLOCK, KrieseKeycards.id(name));
    }

    private ModBlocks() {}

    public static void init() {}
}
