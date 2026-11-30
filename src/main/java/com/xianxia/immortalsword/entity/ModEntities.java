package com.xianxia.immortalsword.entity;

import com.xianxia.immortalsword.ImmortalSwordMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final ResourceKey<EntityType<?>> FLYING_SWORD_KEY =
        ResourceKey.create(Registries.ENTITY_TYPE, ImmortalSwordMod.id("flying_sword"));

    public static final ResourceKey<EntityType<?>> SWORD_PROJECTILE_KEY =
        ResourceKey.create(Registries.ENTITY_TYPE, ImmortalSwordMod.id("sword_projectile"));

    public static final EntityType<FlyingSwordEntity> FLYING_SWORD = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        FLYING_SWORD_KEY,
        EntityType.Builder.<FlyingSwordEntity>of(FlyingSwordEntity::new, MobCategory.MISC)
            .sized(0.55f, 0.55f)
            .clientTrackingRange(64)
            .updateInterval(2)
            .build(FLYING_SWORD_KEY)
    );

    public static final EntityType<SwordProjectileEntity> SWORD_PROJECTILE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        SWORD_PROJECTILE_KEY,
        EntityType.Builder.<SwordProjectileEntity>of(SwordProjectileEntity::new, MobCategory.MISC)
            .sized(1.4f, 0.8f)
            .clientTrackingRange(64)
            .updateInterval(2)
            .build(SWORD_PROJECTILE_KEY)
    );

    public static void register() {
        // Static initialization registers entity types
    }
}
