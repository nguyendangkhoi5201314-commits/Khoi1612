package com.xianxia.immortalsword.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.xianxia.immortalsword.ImmortalSwordMod;
import com.xianxia.immortalsword.cultivation.SwordFormation;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
        .getConfigDir()
        .resolve("immortal_sword_art.json");

    private static ModConfig INSTANCE = new ModConfig();

    // Configurable options (Optimized defaults for MacBook Air M2 16GB)
    public boolean enableSwordOrbit = true;
    public SwordFormation defaultFormation = SwordFormation.LOTUS_HALO;
    public int maxFloatingSwords = 8;
    public float orbitRadius = 1.65f;
    public float orbitRotationSpeed = 1.0f;
    public boolean enableSwordTrails = true;
    public float particleDensity = 1.0f;
    public float swordFlightSpeed = 1.0f;
    public boolean showCultivationHud = true;

    public static ModConfig get() {
        return INSTANCE;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                ModConfig loaded = GSON.fromJson(json, ModConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
                    INSTANCE.sanitize();
                    return;
                }
            } catch (Exception e) {
                ImmortalSwordMod.LOGGER.warn("Failed to read config, using defaults: {}", e.getMessage());
            }
        }
        save();
    }

    public static void save() {
        INSTANCE.sanitize();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            ImmortalSwordMod.LOGGER.error("Failed to save config: {}", e.getMessage());
        }
    }

    public void sanitize() {
        if (defaultFormation == null) defaultFormation = SwordFormation.LOTUS_HALO;
        maxFloatingSwords = Math.max(1, Math.min(8, maxFloatingSwords));
        orbitRadius = Math.max(1.0f, Math.min(3.5f, orbitRadius));
        orbitRotationSpeed = Math.max(0.2f, Math.min(3.0f, orbitRotationSpeed));
        particleDensity = Math.max(0.0f, Math.min(2.0f, particleDensity));
        swordFlightSpeed = Math.max(0.4f, Math.min(2.5f, swordFlightSpeed));
    }
}
