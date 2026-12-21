package de.finn.kriesekeycards;

import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.UUID;

public final class ModComponents {
    /** Eindeutige ID jeder Keycard, damit Reader einzelne Karten anlernen koennen. */
    public static final DataComponentType<UUID> CARD_ID = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            KrieseKeycards.id("card_id"),
            DataComponentType.<UUID>builder()
                    .persistent(UUIDUtil.CODEC)
                    .networkSynchronized(UUIDUtil.STREAM_CODEC)
                    .build());

    private ModComponents() {}

    public static void init() {}
}
