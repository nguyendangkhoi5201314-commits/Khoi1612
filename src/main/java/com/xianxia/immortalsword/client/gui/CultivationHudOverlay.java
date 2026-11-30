package com.xianxia.immortalsword.client.gui;

import com.xianxia.immortalsword.config.ModConfig;
import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import com.xianxia.immortalsword.cultivation.SwordType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class CultivationHudOverlay {

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!ModConfig.get().showCultivationHud) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        CultivationData data = CultivationManager.getClientData(mc.player.getUUID(), true);
        SwordType sword = data.getActiveSword();

        int x = 10;
        int y = graphics.guiHeight() - 48;
        int barWidth = 132;
        int barHeight = 7;

        // Subtle dark Xianxia panel backdrop
        graphics.fill(x - 4, y - 16, x + barWidth + 4, y + 26, 0x770B132B);

        // Attuned Sword Title
        graphics.drawString(mc.font, sword.getDisplayName(), x, y - 12, sword.getPrimaryColor(), true);

        // Spiritual Qi Gauge
        float ratio = Math.max(0.0f, Math.min(1.0f, data.getSpiritualQi() / data.getMaxSpiritualQi()));
        int filled = (int) (barWidth * ratio);
        graphics.fill(x, y, x + barWidth, y + barHeight, 0xAA1C2541);
        graphics.fill(x, y, x + filled, y + barHeight, 0xFF000000 | sword.getPrimaryColor());

        String qiText = String.format("Qi: %d/%d | Swords: %d%s",
            (int) data.getSpiritualQi(),
            (int) data.getMaxSpiritualQi(),
            data.getSwordCount(),
            data.isSwordRiding() ? " [FLYING]" : (data.areSwordsSummoned() ? " [ACTIVE]" : "")
        );
        graphics.drawString(mc.font, qiText, x, y + 11, 0xE0FBFC, true);
    }
}
