package com.xianxia.immortalsword.client.gui;

import com.xianxia.immortalsword.config.ModConfig;
import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import com.xianxia.immortalsword.network.SwordActionC2SPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CultivationConfigScreen extends Screen {
    private final Screen parent;

    public CultivationConfigScreen(Screen parent) {
        super(Component.literal("Xianxia Cultivation — Immortal Sword Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModConfig cfg = ModConfig.get();
        int centerX = this.width / 2;
        int y = 42;
        int btnWidth = 220;
        int btnHeight = 20;
        int gap = 24;

        // 1. Enable / Disable Sword Orbit
        addRenderableWidget(Button.builder(
            Component.literal("Sword Orbit Display: " + (cfg.enableSwordOrbit ? "ON" : "OFF")),
            btn -> {
                cfg.enableSwordOrbit = !cfg.enableSwordOrbit;
                btn.setMessage(Component.literal("Sword Orbit Display: " + (cfg.enableSwordOrbit ? "ON" : "OFF")));
            }
        ).bounds(centerX - btnWidth / 2, y, btnWidth, btnHeight).build());
        y += gap;

        // 2. Active Formation selector
        addRenderableWidget(Button.builder(
            Component.literal("Cycle Sword Formation"),
            btn -> {
                if (Minecraft.getInstance().player != null) {
                    ClientPlayNetworking.send(new SwordActionC2SPayload(
                        SwordActionC2SPayload.ActionType.CYCLE_FORMATION, 0, 0.0f, 0.0f
                    ));
                }
            }
        ).bounds(centerX - btnWidth / 2, y, btnWidth, btnHeight).build());
        y += gap;

        // 3. Active Sword Count selector (1, 2, 4, 6, 8)
        addRenderableWidget(Button.builder(
            Component.literal("Cycle Active Swords (1/2/4/6/8)"),
            btn -> {
                if (Minecraft.getInstance().player != null) {
                    ClientPlayNetworking.send(new SwordActionC2SPayload(
                        SwordActionC2SPayload.ActionType.CYCLE_COUNT, 0, 0.0f, 0.0f
                    ));
                }
            }
        ).bounds(centerX - btnWidth / 2, y, btnWidth, btnHeight).build());
        y += gap;

        // 4. Orbit Radius Slider (1.0 - 3.5)
        addRenderableWidget(new FloatSlider(
            centerX - btnWidth / 2, y, btnWidth, btnHeight,
            "Orbit Radius", cfg.orbitRadius, 1.0f, 3.5f,
            val -> cfg.orbitRadius = val
        ));
        y += gap;

        // 5. Rotation Speed Slider (0.2 - 3.0)
        addRenderableWidget(new FloatSlider(
            centerX - btnWidth / 2, y, btnWidth, btnHeight,
            "Orbit Rotation Speed", cfg.orbitRotationSpeed, 0.2f, 3.0f,
            val -> cfg.orbitRotationSpeed = val
        ));
        y += gap;

        // 6. Enable / Disable Sword Trails
        addRenderableWidget(Button.builder(
            Component.literal("Spiritual Sword Trails: " + (cfg.enableSwordTrails ? "ON" : "OFF")),
            btn -> {
                cfg.enableSwordTrails = !cfg.enableSwordTrails;
                btn.setMessage(Component.literal("Spiritual Sword Trails: " + (cfg.enableSwordTrails ? "ON" : "OFF")));
            }
        ).bounds(centerX - btnWidth / 2, y, btnWidth, btnHeight).build());
        y += gap;

        // 7. Particle Density Slider (0.0 - 2.0)
        addRenderableWidget(new FloatSlider(
            centerX - btnWidth / 2, y, btnWidth, btnHeight,
            "Particle Density (M2 Tuned)", cfg.particleDensity, 0.0f, 2.0f,
            val -> cfg.particleDensity = val
        ));
        y += gap;

        // 8. Sword Flying Speed Slider (0.4 - 2.5)
        addRenderableWidget(new FloatSlider(
            centerX - btnWidth / 2, y, btnWidth, btnHeight,
            "Sword Flight Speed", cfg.swordFlightSpeed, 0.4f, 2.5f,
            val -> cfg.swordFlightSpeed = val
        ));
        y += gap + 6;

        // Save & Close
        addRenderableWidget(Button.builder(
            Component.literal("Save & Return"),
            btn -> {
                ModConfig.save();
                Minecraft.getInstance().setScreen(parent);
            }
        ).bounds(centerX - 100, y, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 16, 0x64DFDF);
        if (Minecraft.getInstance().player != null) {
            CultivationData data = CultivationManager.getClientData(Minecraft.getInstance().player.getUUID(), true);
            String status = String.format(
                "Sword: %s | Formation: %s | Count: %d",
                data.getActiveSword().getDisplayName(),
                data.getFormation().getDisplayName(),
                data.getSwordCount()
            );
            graphics.drawCenteredString(this.font, status, this.width / 2, 28, 0xFFD166);
        }
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        ModConfig.save();
        Minecraft.getInstance().setScreen(parent);
    }

    private static class FloatSlider extends AbstractSliderButton {
        private final String label;
        private final float min;
        private final float max;
        private final java.util.function.Consumer<Float> onChange;

        public FloatSlider(int x, int y, int width, int height, String label, float current, float min, float max, java.util.function.Consumer<Float> onChange) {
            super(x, y, width, height, Component.empty(), (current - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            updateMessage();
        }

        private float currentValue() {
            return min + (float) this.value * (max - min);
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(String.format("%s: %.2fx", label, currentValue())));
        }

        @Override
        protected void applyValue() {
            onChange.accept(currentValue());
        }
    }
}
