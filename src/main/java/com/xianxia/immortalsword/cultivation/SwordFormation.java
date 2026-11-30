package com.xianxia.immortalsword.cultivation;

public enum SwordFormation {
    LOTUS_HALO("Lotus Halo Array"),
    BIG_DIPPER("Big Dipper Constellation"),
    SWORD_WINGS("Celestial Sword Wings"),
    GUARDIAN_SPHERE("Guardian Barrier Sphere"),
    HEAVENLY_ARRAY("Heavenly Taiji Wheel");

    private final String displayName;

    SwordFormation(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public SwordFormation next() {
        SwordFormation[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }

    public static SwordFormation byOrdinal(int ordinal) {
        SwordFormation[] values = values();
        if (ordinal < 0 || ordinal >= values.length) return LOTUS_HALO;
        return values[ordinal];
    }
}
