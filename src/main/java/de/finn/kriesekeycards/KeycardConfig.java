package de.finn.kriesekeycards;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Einstellungen in config/kriesekeycards.json (wird beim ersten Start angelegt). */
public final class KeycardConfig {
    /** Ein Reader oeffnet Sicherheitstueren im Umkreis von so vielen Bloecken. */
    public int readerRange = 2;
    /** Nach so vielen Ticks schliesst eine geoeffnete Sicherheitstuer wieder (20 Ticks = 1 Sekunde). */
    public int autoCloseTicks = 60;
    /** Admins (OP-Stufe 2+) duerfen fremde Reader und Tueren abbauen und einstellen. */
    public boolean adminsBypass = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static KeycardConfig instance = new KeycardConfig();

    public static KeycardConfig get() {
        return instance;
    }

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(KrieseKeycards.MOD_ID + ".json");
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file)) {
                    KeycardConfig loaded = GSON.fromJson(reader, KeycardConfig.class);
                    if (loaded != null) instance = loaded;
                }
            }
            instance.readerRange = Math.clamp(instance.readerRange, 1, 8);
            instance.autoCloseTicks = Math.clamp(instance.autoCloseTicks, 10, 1200);
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException | RuntimeException e) {
            KrieseKeycards.LOGGER.error("Konnte {} nicht laden, nutze Standardwerte", file, e);
            instance = new KeycardConfig();
        }
    }
}
