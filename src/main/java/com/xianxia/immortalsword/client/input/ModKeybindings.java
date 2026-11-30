package com.xianxia.immortalsword.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.xianxia.immortalsword.client.gui.CultivationConfigScreen;
import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import com.xianxia.immortalsword.cultivation.SkillType;
import com.xianxia.immortalsword.flight.SwordFlightController;
import com.xianxia.immortalsword.network.SwordActionC2SPayload;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class ModKeybindings {
    private static final String CATEGORY = "key.categories.immortal_sword_art";

    public static KeyMapping KEY_TOGGLE_SUMMON;
    public static KeyMapping KEY_TOGGLE_RIDING;
    public static KeyMapping KEY_CYCLE_FORMATION;
    public static KeyMapping KEY_CYCLE_COUNT;
    public static KeyMapping KEY_SKILL_QI_SLASH;
    public static KeyMapping KEY_SKILL_FORMATION_ATTACK;
    public static KeyMapping KEY_SKILL_SHIELD_DOMAIN;
    public static KeyMapping KEY_SKILL_RAIN_RIFT;
    public static KeyMapping KEY_INSTANT_STEP;
    public static KeyMapping KEY_OPEN_CONFIG;

    private static int flightSyncTicker = 0;

    public static void register() {
        KEY_TOGGLE_SUMMON = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.immortal_sword_art.toggle_summon", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY
        ));
        KEY_TOGGLE_RIDING = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.immortal_sword_art.toggle_riding", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY
        ));
        KEY_CYCLE_FORMATION = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.immortal_sword_art.cycle_formation", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY
        ));
        KEY_CYCLE_COUNT = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.immortal_sword_art.cycle_count", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY
        ));
        KEY_SKILL_QI_SLASH = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.immortal_sword_art.skill_qi_slash", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY
        ));
        KEY_SKILL_FORMATION_ATTACK = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.immortal_sword_art.skill_formation", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY
        ));
        KEY_SKILL_SHIELD_DOMAIN = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.immortal_sword_art.skill_shield_domain", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY
        ));
        KEY_SKILL_RAIN_RIFT = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.immortal_sword_art.skill_rain_rift", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY
        ));
        KEY_INSTANT_STEP = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.immortal_sword_art.instant_step", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, CATEGORY
        ));
        KEY_OPEN_CONFIG = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.immortal_sword_art.open_config", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY
        ));
    }

    public static void tick(Minecraft client) {
        if (client.player == null) return;

        while (KEY_OPEN_CONFIG.consumeClick()) {
            client.setScreen(new CultivationConfigScreen(client.screen));
        }

        while (KEY_TOGGLE_SUMMON.consumeClick()) {
            ClientPlayNetworking.send(new SwordActionC2SPayload(
                SwordActionC2SPayload.ActionType.TOGGLE_SUMMON, 0, 0.0f, 0.0f
            ));
        }

        while (KEY_TOGGLE_RIDING.consumeClick()) {
            ClientPlayNetworking.send(new SwordActionC2SPayload(
                SwordActionC2SPayload.ActionType.TOGGLE_RIDING, 0, 0.0f, 0.0f
            ));
        }

        while (KEY_CYCLE_FORMATION.consumeClick()) {
            ClientPlayNetworking.send(new SwordActionC2SPayload(
                SwordActionC2SPayload.ActionType.CYCLE_FORMATION, 0, 0.0f, 0.0f
            ));
        }

        while (KEY_CYCLE_COUNT.consumeClick()) {
            ClientPlayNetworking.send(new SwordActionC2SPayload(
                SwordActionC2SPayload.ActionType.CYCLE_COUNT, 0, 0.0f, 0.0f
            ));
        }

        while (KEY_SKILL_QI_SLASH.consumeClick()) {
            // Sneak + Z unleashes wide crescent Sword Slash; Z fires fast Sword Qi
            SkillType skill = client.player.isShiftKeyDown() ? SkillType.SWORD_SLASH : SkillType.SWORD_QI;
            ClientPlayNetworking.send(new SwordActionC2SPayload(
                SwordActionC2SPayload.ActionType.CAST_SKILL, skill.ordinal(), 0.0f, 0.0f
            ));
        }

        while (KEY_SKILL_FORMATION_ATTACK.consumeClick()) {
            ClientPlayNetworking.send(new SwordActionC2SPayload(
                SwordActionC2SPayload.ActionType.CAST_SKILL, SkillType.FLYING_SWORD_FORMATION.ordinal(), 0.0f, 0.0f
            ));
        }

        while (KEY_SKILL_SHIELD_DOMAIN.consumeClick()) {
            // Sneak + C expands Sword Domain; C deploys Sword Shield
            SkillType skill = client.player.isShiftKeyDown() ? SkillType.SWORD_DOMAIN : SkillType.SWORD_SHIELD;
            ClientPlayNetworking.send(new SwordActionC2SPayload(
                SwordActionC2SPayload.ActionType.CAST_SKILL, skill.ordinal(), 0.0f, 0.0f
            ));
        }

        while (KEY_SKILL_RAIN_RIFT.consumeClick()) {
            // Sneak + B tears open Spatial Rift; B summons Sword Rain
            SkillType skill = client.player.isShiftKeyDown() ? SkillType.SPATIAL_RIFT : SkillType.SWORD_RAIN;
            ClientPlayNetworking.send(new SwordActionC2SPayload(
                SwordActionC2SPayload.ActionType.CAST_SKILL, skill.ordinal(), 0.0f, 0.0f
            ));
        }

        while (KEY_INSTANT_STEP.consumeClick()) {
            ClientPlayNetworking.send(new SwordActionC2SPayload(
                SwordActionC2SPayload.ActionType.CAST_SKILL, SkillType.INSTANT_SWORD_STEP.ordinal(), 0.0f, 0.0f
            ));
        }

        // Sync flight roll/pitch to server every 4 ticks when riding sword so remote players see smooth tilting
        CultivationData data = CultivationManager.getClientData(client.player.getUUID(), true);
        if (data.isSwordRiding() && (++flightSyncTicker % 4 == 0)) {
            ClientPlayNetworking.send(new SwordActionC2SPayload(
                SwordActionC2SPayload.ActionType.SYNC_FLIGHT_ORIENTATION,
                0,
                SwordFlightController.getClientRoll(),
                SwordFlightController.getClientPitch()
            ));
        }
    }
}
