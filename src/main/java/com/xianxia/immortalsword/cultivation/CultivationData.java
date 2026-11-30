package com.xianxia.immortalsword.cultivation;

import java.util.EnumMap;
import java.util.Map;

public class CultivationData {
    private static final int[] ALLOWED_COUNTS = {1, 2, 4, 6, 8};

    private SwordType activeSword = SwordType.ANCIENT_IMMORTAL;
    private SwordFormation formation = SwordFormation.LOTUS_HALO;
    private int swordCount = 4;
    private boolean swordsSummoned = false;
    private boolean swordRiding = false;

    private float spiritualQi = 100.0f;
    private float maxSpiritualQi = 100.0f;

    private int swordShieldTicks = 0;
    private int swordDomainTicks = 0;
    private int summonAnimationTicks = 0;

    // Flight orientation synced for third-person & multiplayer visual banking
    private float flightRoll = 0.0f;
    private float flightPitch = 0.0f;

    private final Map<SkillType, Integer> cooldowns = new EnumMap<>(SkillType.class);
    private boolean dirty = true;

    public SwordType getActiveSword() {
        return activeSword;
    }

    public void setActiveSword(SwordType activeSword) {
        if (this.activeSword != activeSword) {
            this.activeSword = activeSword;
            this.dirty = true;
        }
    }

    public SwordFormation getFormation() {
        return formation;
    }

    public void setFormation(SwordFormation formation) {
        if (this.formation != formation) {
            this.formation = formation;
            this.dirty = true;
        }
    }

    public int getSwordCount() {
        return swordCount;
    }

    public void setSwordCount(int count) {
        int normalized = normalizeSwordCount(count);
        if (this.swordCount != normalized) {
            this.swordCount = normalized;
            this.dirty = true;
        }
    }

    public void cycleSwordCount(int maxAllowed) {
        int currentIndex = 0;
        for (int i = 0; i < ALLOWED_COUNTS.length; i++) {
            if (ALLOWED_COUNTS[i] == swordCount) {
                currentIndex = i;
                break;
            }
        }
        for (int step = 1; step <= ALLOWED_COUNTS.length; step++) {
            int candidate = ALLOWED_COUNTS[(currentIndex + step) % ALLOWED_COUNTS.length];
            if (candidate <= maxAllowed) {
                setSwordCount(candidate);
                return;
            }
        }
    }

    public static int normalizeSwordCount(int raw) {
        int best = 1;
        for (int allowed : ALLOWED_COUNTS) {
            if (raw >= allowed) {
                best = allowed;
            }
        }
        return best;
    }

    public boolean areSwordsSummoned() {
        return swordsSummoned;
    }

    public void setSwordsSummoned(boolean swordsSummoned) {
        if (this.swordsSummoned != swordsSummoned) {
            this.swordsSummoned = swordsSummoned;
            this.summonAnimationTicks = 20;
            this.dirty = true;
        }
    }

    public boolean isSwordRiding() {
        return swordRiding;
    }

    public void setSwordRiding(boolean swordRiding) {
        if (this.swordRiding != swordRiding) {
            this.swordRiding = swordRiding;
            if (swordRiding && !this.swordsSummoned) {
                this.swordsSummoned = true;
                this.summonAnimationTicks = 20;
            }
            this.dirty = true;
        }
    }

    public float getSpiritualQi() {
        return spiritualQi;
    }

    public void setSpiritualQi(float spiritualQi) {
        this.spiritualQi = Math.max(0.0f, Math.min(maxSpiritualQi, spiritualQi));
    }

    public float getMaxSpiritualQi() {
        return maxSpiritualQi;
    }

    public void setMaxSpiritualQi(float maxSpiritualQi) {
        this.maxSpiritualQi = Math.max(20.0f, maxSpiritualQi);
        this.spiritualQi = Math.min(this.spiritualQi, this.maxSpiritualQi);
    }

    public boolean consumeQi(float amount) {
        float effective = amount / activeSword.getQiEfficiency();
        if (spiritualQi >= effective) {
            spiritualQi -= effective;
            return true;
        }
        return false;
    }

    public void regenerateQi(float amount) {
        if (spiritualQi < maxSpiritualQi) {
            spiritualQi = Math.min(maxSpiritualQi, spiritualQi + amount);
        }
    }

    public int getSwordShieldTicks() {
        return swordShieldTicks;
    }

    public void setSwordShieldTicks(int ticks) {
        boolean wasActive = this.swordShieldTicks > 0;
        this.swordShieldTicks = Math.max(0, ticks);
        if (wasActive != (this.swordShieldTicks > 0)) {
            this.dirty = true;
        }
    }

    public boolean isSwordShieldActive() {
        return swordShieldTicks > 0;
    }

    public int getSwordDomainTicks() {
        return swordDomainTicks;
    }

    public void setSwordDomainTicks(int ticks) {
        boolean wasActive = this.swordDomainTicks > 0;
        this.swordDomainTicks = Math.max(0, ticks);
        if (wasActive != (this.swordDomainTicks > 0)) {
            this.dirty = true;
        }
    }

    public boolean isSwordDomainActive() {
        return swordDomainTicks > 0;
    }

    public int getSummonAnimationTicks() {
        return summonAnimationTicks;
    }

    public void tickTimers() {
        if (summonAnimationTicks > 0) summonAnimationTicks--;
        if (swordShieldTicks > 0) {
            swordShieldTicks--;
            if (swordShieldTicks == 0) dirty = true;
        }
        if (swordDomainTicks > 0) {
            swordDomainTicks--;
            if (swordDomainTicks == 0) dirty = true;
        }
        cooldowns.entrySet().removeIf(entry -> {
            int next = entry.getValue() - 1;
            if (next <= 0) return true;
            entry.setValue(next);
            return false;
        });
    }

    public boolean isOnCooldown(SkillType skill) {
        return cooldowns.getOrDefault(skill, 0) > 0;
    }

    public int getCooldownRemaining(SkillType skill) {
        return cooldowns.getOrDefault(skill, 0);
    }

    public void setCooldown(SkillType skill, int ticks) {
        cooldowns.put(skill, ticks);
    }

    public float getFlightRoll() {
        return flightRoll;
    }

    public void setFlightRoll(float flightRoll) {
        this.flightRoll = flightRoll;
    }

    public float getFlightPitch() {
        return flightPitch;
    }

    public void setFlightPitch(float flightPitch) {
        this.flightPitch = flightPitch;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void clearDirty() {
        this.dirty = false;
    }

    public void copyFrom(CultivationData other) {
        this.activeSword = other.activeSword;
        this.formation = other.formation;
        this.swordCount = other.swordCount;
        this.swordsSummoned = other.swordsSummoned;
        this.swordRiding = other.swordRiding;
        this.spiritualQi = other.spiritualQi;
        this.maxSpiritualQi = other.maxSpiritualQi;
        this.swordShieldTicks = other.swordShieldTicks;
        this.swordDomainTicks = other.swordDomainTicks;
        this.flightRoll = other.flightRoll;
        this.flightPitch = other.flightPitch;
    }
}
