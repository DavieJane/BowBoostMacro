package com.bowboost.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("bowboost");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bowboost.json");

    private static Config config = new Config();

    public static final class Config {
        /** Aim angle. -90 is straight up. */
        public int targetPitch = -88;
        /** Ticks to draw before firing. */
        public int chargeTicks = 5;
    }

    private ConfigManager() {}

    public static Config get() {
        return config;
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Config loaded = GSON.fromJson(Files.readString(FILE), Config.class);
            if (loaded == null) return;
            loaded.targetPitch = Math.clamp(loaded.targetPitch, -90, 90);
            loaded.chargeTicks = Math.clamp(loaded.chargeTicks, 3, 20);
            config = loaded;
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read {}, using defaults", FILE, e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(config));
        } catch (IOException e) {
            LOGGER.warn("Could not save {}", FILE, e);
        }
    }
}
