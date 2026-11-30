package com.xianxia.immortalsword.cultivation;

import net.minecraft.network.chat.Component;

public enum SwordType {
    ANCIENT_IMMORTAL(
        "ancient_immortal_sword",
        "Ancient Immortal Sword",
        0xFFF3B0, 0xFFD166,
        1.0f, 8.0f, 1.0f
    ),
    CELESTIAL_JADE(
        "celestial_jade_sword",
        "Celestial Jade Sword",
        0x64DFDF, 0x48BFE3,
        1.15f, 7.5f, 1.25f
    ),
    DRAGON_EMPEROR(
        "dragon_emperor_sword",
        "Dragon Emperor Sword",
        0xFFB703, 0xFB8500,
        1.05f, 11.0f, 0.9f
    ),
    PHOENIX_SPIRIT(
        "phoenix_spirit_sword",
        "Phoenix Spirit Sword",
        0xFF5400, 0xFFBD00,
        1.2f, 9.0f, 1.1f
    ),
    FROST_SPIRIT(
        "frost_spirit_sword",
        "Frost Spirit Sword",
        0x90E0EF, 0xCAF0F8,
        1.0f, 8.5f, 1.15f
    ),
    VOID_SWORD(
        "void_sword",
        "Void Sword",
        0x9D4EDD, 0xE0AAFF,
        1.25f, 9.5f, 1.05f
    ),
    HEAVENLY_THUNDER(
        "heavenly_thunder_sword",
        "Heavenly Thunder Sword",
        0x4CC9F0, 0xF72585,
        1.35f, 9.5f, 1.0f
    ),
    NINE_STAR(
        "nine_star_flying_sword",
        "Nine-Star Flying Sword",
        0xBDE0FE, 0xFFD60A,
        1.15f, 10.0f, 1.2f
    );

    private final String id;
    private final String displayName;
    private final int primaryColor;
    private final int secondaryColor;
    private final float flightSpeedMultiplier;
    private final float baseDamage;
    private final float qiEfficiency;

    SwordType(String id, String displayName, int primaryColor, int secondaryColor,
              float flightSpeedMultiplier, float baseDamage, float qiEfficiency) {
        this.id = id;
        this.displayName = displayName;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.flightSpeedMultiplier = flightSpeedMultiplier;
        this.baseDamage = baseDamage;
        this.qiEfficiency = qiEfficiency;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Component getDisplayComponent() {
        return Component.literal(displayName).withColor(primaryColor);
    }

    public int getPrimaryColor() {
        return primaryColor;
    }

    public int getSecondaryColor() {
        return secondaryColor;
    }

    public float getFlightSpeedMultiplier() {
        return flightSpeedMultiplier;
    }

    public float getBaseDamage() {
        return baseDamage;
    }

    public float getQiEfficiency() {
        return qiEfficiency;
    }

    public float primaryRed() {
        return ((primaryColor >> 16) & 0xFF) / 255.0f;
    }

    public float primaryGreen() {
        return ((primaryColor >> 8) & 0xFF) / 255.0f;
    }

    public float primaryBlue() {
        return (primaryColor & 0xFF) / 255.0f;
    }

    public float secondaryRed() {
        return ((secondaryColor >> 16) & 0xFF) / 255.0f;
    }

    public float secondaryGreen() {
        return ((secondaryColor >> 8) & 0xFF) / 255.0f;
    }

    public float secondaryBlue() {
        return (secondaryColor & 0xFF) / 255.0f;
    }

    public static SwordType byOrdinal(int ordinal) {
        SwordType[] values = values();
        if (ordinal < 0 || ordinal >= values.length) return ANCIENT_IMMORTAL;
        return values[ordinal];
    }
}
