package de.finn.kriesekeycards;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KrieseKeycards implements ModInitializer {
    public static final String MOD_ID = "kriesekeycards";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        KeycardConfig.load();
        ModComponents.init();
        ModBlocks.init();
        ModItems.init();
        Protection.init();
        LOGGER.info("Kriese Keycards geladen (Reader-Reichweite {}, Auto-Schliessen nach {} Ticks)",
                KeycardConfig.get().readerRange, KeycardConfig.get().autoCloseTicks);
    }
}
