package com.fallysn.renderer.gui;

import com.fallysn.renderer.config.RenderConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class FallysnRendererScreen extends Screen {
    private final Screen parent;
    private Category selectedCategory = Category.LIGHTING_WORLD;

    public enum Category {
        LIGHTING_WORLD("Lighting & World"),
        CHUNKS_CULLING("Chunks & Culling"),
        ENTITIES("Entities & Shading"),
        EFFECTS_HUD("Blocks, FX & HUD");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public FallysnRendererScreen(Screen parent) {
        super(Text.literal("Fallysn Renderer Ultimate"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        RenderConfig cfg = RenderConfig.INSTANCE;

        int tabWidth = 112;
        int tabSpacing = 4;
        int totalTabWidth = Category.values().length * tabWidth + (Category.values().length - 1) * tabSpacing;
        int startTabX = (this.width - totalTabWidth) / 2;

        for (int i = 0; i < Category.values().length; i++) {
            Category cat = Category.values()[i];
            boolean active = cat == selectedCategory;
            Text tabText = active
                    ? Text.literal("> " + cat.getLabel() + " <").formatted(Formatting.AQUA, Formatting.BOLD)
                    : Text.literal(cat.getLabel()).formatted(Formatting.GRAY);

            this.addDrawableChild(ButtonWidget.builder(tabText, btn -> {
                this.selectedCategory = cat;
                this.init();
            }).dimensions(startTabX + i * (tabWidth + tabSpacing), 26, tabWidth, 20).build());
        }

        int colWidth = 215;
        int colGap = 10;
        int leftX = (this.width - (colWidth * 2 + colGap)) / 2;
        int rightX = leftX + colWidth + colGap;
        int startY = 54;
        int rowHeight = 22;

        switch (selectedCategory) {
            case LIGHTING_WORLD -> {
                addToggle(leftX, startY, colWidth, "Smooth Lighting (AO)", () -> cfg.smoothLighting, v -> { cfg.smoothLighting = v; reloadChunks(); });
                addToggle(rightX, startY, colWidth, "Max Fullbright (No Light Math)", () -> cfg.fullbright, v -> { cfg.fullbright = v; reloadChunks(); });
                addToggle(leftX, startY + rowHeight, colWidth, "Biome Color Blending", () -> cfg.biomeBlend, v -> { cfg.biomeBlend = v; reloadChunks(); });
                addToggle(rightX, startY + rowHeight, colWidth, "Render Fog & Shader", () -> cfg.renderFog, v -> cfg.renderFog = v);
                addToggle(leftX, startY + rowHeight * 2, colWidth, "Render Sky & Sun/Moon", () -> cfg.renderSky, v -> cfg.renderSky = v);
                addToggle(rightX, startY + rowHeight * 2, colWidth, "Render Clouds", () -> cfg.renderClouds, v -> cfg.renderClouds = v);
                addToggle(leftX, startY + rowHeight * 3, colWidth, "Render Weather", () -> cfg.renderWeather, v -> cfg.renderWeather = v);
                addToggle(rightX, startY + rowHeight * 3, colWidth, "Render World Border", () -> cfg.renderWorldBorder, v -> cfg.renderWorldBorder = v);
            }
            case CHUNKS_CULLING -> {
                addToggle(leftX, startY, colWidth, "Freeze Chunk Rebuilds", () -> cfg.freezeChunkRebuilds, v -> cfg.freezeChunkRebuilds = v);
                addToggle(rightX, startY, colWidth, "Animated Block Textures", () -> cfg.animatedTextures, v -> cfg.animatedTextures = v);
                addToggle(leftX, startY + rowHeight, colWidth, "Opaque Leaves (No Alpha Math)", () -> cfg.fastLeavesAndFoliage, v -> { cfg.fastLeavesAndFoliage = v; reloadChunks(); });
                addToggle(rightX, startY + rowHeight, colWidth, "Aggressive FOV Frustum Cull", () -> cfg.aggressiveFrustumCulling, v -> cfg.aggressiveFrustumCulling = v);
                addToggle(leftX, startY + rowHeight * 2, colWidth, "Block Selection Outline", () -> cfg.renderBlockOutline, v -> cfg.renderBlockOutline = v);

                this.addDrawableChild(ButtonWidget.builder(getDistanceText("Entity Cull Dist", cfg.entityMaxDistance), btn -> {
                    cfg.entityMaxDistance = nextDist(cfg.entityMaxDistance);
                    RenderConfig.save();
                    btn.setMessage(getDistanceText("Entity Cull Dist", cfg.entityMaxDistance));
                }).dimensions(rightX, startY + rowHeight * 2, colWidth, 20).build());

                this.addDrawableChild(ButtonWidget.builder(getDistanceText("BlockEntity Cull Dist", cfg.blockEntityMaxDistance), btn -> {
                    cfg.blockEntityMaxDistance = nextDist(cfg.blockEntityMaxDistance);
                    RenderConfig.save();
                    btn.setMessage(getDistanceText("BlockEntity Cull Dist", cfg.blockEntityMaxDistance));
                }).dimensions(leftX, startY + rowHeight * 3, colWidth, 20).build());
            }
            case ENTITIES -> {
                addToggle(leftX, startY, colWidth, "Master: All Entities", () -> cfg.renderEntities, v -> cfg.renderEntities = v);
                addToggle(rightX, startY, colWidth, "Entity Shading (Lit)", () -> cfg.entityShading, v -> cfg.entityShading = v);
                addToggle(leftX, startY + rowHeight, colWidth, "Render Other Players", () -> cfg.renderPlayers, v -> cfg.renderPlayers = v);
                addToggle(rightX, startY + rowHeight, colWidth, "Render Dropped Items", () -> cfg.renderDroppedItems, v -> cfg.renderDroppedItems = v);
                addToggle(leftX, startY + rowHeight * 2, colWidth, "Render Projectiles", () -> cfg.renderProjectiles, v -> cfg.renderProjectiles = v);
                addToggle(rightX, startY + rowHeight * 2, colWidth, "Render Item Frames", () -> cfg.renderItemFrames, v -> cfg.renderItemFrames = v);
                addToggle(leftX, startY + rowHeight * 3, colWidth, "Render Entity Shadows", () -> cfg.renderEntityShadows, v -> cfg.renderEntityShadows = v);
                addToggle(rightX, startY + rowHeight * 3, colWidth, "Render Armor Layers", () -> cfg.renderArmor, v -> cfg.renderArmor = v);
                addToggle(leftX, startY + rowHeight * 4, colWidth, "Render Name Tags", () -> cfg.renderNameTags, v -> cfg.renderNameTags = v);
            }
            case EFFECTS_HUD -> {
                addToggle(leftX, startY, colWidth, "Master: Block Entities", () -> cfg.renderBlockEntities, v -> cfg.renderBlockEntities = v);
                addToggle(rightX, startY, colWidth, "Chests & Shulker Boxes", () -> cfg.renderChests, v -> cfg.renderChests = v);
                addToggle(leftX, startY + rowHeight, colWidth, "Signs & Hanging Signs", () -> cfg.renderSigns, v -> cfg.renderSigns = v);
                addToggle(rightX, startY + rowHeight, colWidth, "Banners & Beacon Beams", () -> cfg.renderBanners, v -> { cfg.renderBanners = v; cfg.renderBeacons = v; });
                addToggle(leftX, startY + rowHeight * 2, colWidth, "End Portals & Gateways", () -> cfg.renderEndPortals, v -> cfg.renderEndPortals = v);
                addToggle(rightX, startY + rowHeight * 2, colWidth, "Enchantment Glint", () -> cfg.renderEnchantGlint, v -> cfg.renderEnchantGlint = v);
                addToggle(leftX, startY + rowHeight * 3, colWidth, "Master: All Particles", () -> cfg.renderParticles, v -> cfg.renderParticles = v);
                addToggle(rightX, startY + rowHeight * 3, colWidth, "Block Break Particles", () -> cfg.renderBlockBreakParticles, v -> cfg.renderBlockBreakParticles = v);
                addToggle(leftX, startY + rowHeight * 4, colWidth, "First-Person Hand/Item", () -> cfg.renderHeldItems, v -> cfg.renderHeldItems = v);
                addToggle(rightX, startY + rowHeight * 4, colWidth, "Fire Overlay & Scoreboard", () -> cfg.renderFireOverlay, v -> { cfg.renderFireOverlay = v; cfg.renderScoreboard = v; });
            }
        }

        // Bottom Controls (4 Action Buttons)
        int btnW = 106;
        int gap = 4;
        int startBottomX = (this.width - (btnW * 4 + gap * 3)) / 2;
        int bottomY = this.height - 28;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("MAX FPS").formatted(Formatting.GOLD, Formatting.BOLD), btn -> {
            cfg.applyMaxFpsPreset();
            reloadChunks();
            this.init();
        }).dimensions(startBottomX, bottomY, btnW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reload Chunks"), btn -> reloadChunks())
                .dimensions(startBottomX + (btnW + gap), bottomY, btnW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset All"), btn -> {
            cfg.resetDefaults();
            reloadChunks();
            this.init();
        }).dimensions(startBottomX + (btnW + gap) * 2, bottomY, btnW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), btn -> this.close())
                .dimensions(startBottomX + (btnW + gap) * 3, bottomY, btnW, 20).build());
    }

    private int nextDist(int current) {
        return switch (current) {
            case 64 -> 32;
            case 32 -> 16;
            case 16 -> 8;
            default -> 64;
        };
    }

    private void reloadChunks() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.worldRenderer != null) {
            client.worldRenderer.reload();
        }
    }

    private Text getDistanceText(String label, int dist) {
        return Text.literal(label + ": ")
                .append(Text.literal(dist + "m").formatted(Formatting.YELLOW, Formatting.BOLD));
    }

    private void addToggle(int x, int y, int width, String name, BooleanSupplier getter, Consumer<Boolean> setter) {
        this.addDrawableChild(ButtonWidget.builder(formatToggleText(name, getter.getAsBoolean()), btn -> {
            boolean newState = !getter.getAsBoolean();
            setter.accept(newState);
            RenderConfig.save();
            btn.setMessage(formatToggleText(name, newState));
        }).dimensions(x, y, width, 20).build());
    }

    private Text formatToggleText(String label, boolean state) {
        return Text.literal(label + ": ")
                .append(state
                        ? Text.literal("ON").formatted(Formatting.GREEN, Formatting.BOLD)
                        : Text.literal("OFF").formatted(Formatting.RED, Formatting.BOLD));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Fallysn Renderer — Deep Pipeline Optimizer").formatted(Formatting.AQUA, Formatting.BOLD),
                this.width / 2, 8, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        RenderConfig.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
