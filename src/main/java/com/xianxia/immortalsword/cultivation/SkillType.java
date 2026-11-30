package com.xianxia.immortalsword.cultivation;

public enum SkillType {
    SWORD_QI("Sword Qi", 12.0f, 15),
    SWORD_RAIN("Sword Rain", 35.0f, 120),
    SWORD_SHIELD("Sword Shield", 25.0f, 160),
    SWORD_DOMAIN("Sword Domain", 45.0f, 240),
    INSTANT_SWORD_STEP("Instant Sword Movement", 15.0f, 30),
    FLYING_SWORD_FORMATION("Flying Sword Formation", 30.0f, 100),
    SWORD_SLASH("Sword Slash", 20.0f, 35),
    SPATIAL_RIFT("Spatial Rift", 40.0f, 180);

    private final String displayName;
    private final float qiCost;
    private final int cooldownTicks;

    SkillType(String displayName, float qiCost, int cooldownTicks) {
        this.displayName = displayName;
        this.qiCost = qiCost;
        this.cooldownTicks = cooldownTicks;
    }

    public String getDisplayName() {
        return displayName;
    }

    public float getQiCost() {
        return qiCost;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    public static SkillType byOrdinal(int ordinal) {
        SkillType[] values = values();
        if (ordinal < 0 || ordinal >= values.length) return SWORD_QI;
        return values[ordinal];
    }
}
