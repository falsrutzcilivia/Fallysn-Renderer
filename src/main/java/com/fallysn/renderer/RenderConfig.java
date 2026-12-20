package com.fallysn.renderer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class RenderConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("fallysn-renderer.json");

    public static RenderConfig INSTANCE = new RenderConfig();

    // --- Section 1: Lighting & World Math ---
    public boolean smoothLighting = true;
    public boolean fullbright = false;
    public boolean biomeBlend = true;
    public boolean renderFog = true;
    public boolean renderSky = true;
    public boolean renderClouds = true;
    public boolean renderWeather = true;
    public boolean renderWorldBorder = true;

    // --- Section 2: Chunks, Geometry & Culling ---
    public boolean freezeChunkRebuilds = false;
    public boolean animatedTextures = true;
    public boolean fastLeavesAndFoliage = false;
    public boolean aggressiveFrustumCulling = false;
    public boolean renderBlockOutline = true;
    public int entityMaxDistance = 64; // 8, 16, 32, 64
    public int blockEntityMaxDistance = 64; // 8, 16, 32, 64

    // --- Section 3: Entities & Shading ---
    public boolean renderEntities = true;
    public boolean entityShading = true;
    public boolean renderPlayers = true;
    public boolean renderDroppedItems = true;
    public boolean renderProjectiles = true;
    public boolean renderItemFrames = true;
    public boolean renderEntityShadows = true;
    public boolean renderArmor = true;
    public boolean renderNameTags = true;

    // --- Section 4: Block Entities, Effects & HUD ---
    public boolean renderBlockEntities = true;
    public boolean renderChests = true;
    public boolean renderSigns = true;
    public boolean renderBanners = true;
    public boolean renderBeacons = true;
    public boolean renderEndPortals = true;
    public boolean renderEnchantGlint = true;
    public boolean renderParticles = true;
    public boolean renderBlockBreakParticles = true;
    public boolean renderHeldItems = true;
    public boolean renderFireOverlay = true;
    public boolean renderStatusEffectsHud = true;
    public boolean renderScoreboard = true;

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                RenderConfig loaded = GSON.fromJson(json, RenderConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void resetDefaults() {
        INSTANCE = new RenderConfig();
        save();
    }

    public void applyMaxFpsPreset() {
        smoothLighting = false;
        fullbright = true;
        biomeBlend = false;
        renderFog = false;
        renderSky = false;
        renderClouds = false;
        renderWeather = false;
        renderWorldBorder = false;
        freezeChunkRebuilds = false;
        animatedTextures = false;
        fastLeavesAndFoliage = true;
        aggressiveFrustumCulling = true;
        renderBlockOutline = true;
        entityMaxDistance = 16;
        blockEntityMaxDistance = 16;
        renderEntities = true;
        entityShading = false;
        renderPlayers = true;
        renderDroppedItems = true;
        renderProjectiles = true;
        renderItemFrames = false;
        renderEntityShadows = false;
        renderArmor = false;
        renderNameTags = true;
        renderBlockEntities = true;
        renderChests = true;
        renderSigns = false;
        renderBanners = false;
        renderBeacons = false;
        renderEndPortals = false;
        renderEnchantGlint = false;
        renderParticles = false;
        renderBlockBreakParticles = false;
        renderHeldItems = true;
        renderFireOverlay = false;
        renderStatusEffectsHud = true;
        renderScoreboard = true;
        save();
    }
}
