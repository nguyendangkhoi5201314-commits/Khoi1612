package com.xianxia.immortalsword.item;

import com.xianxia.immortalsword.ImmortalSwordMod;
import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import com.xianxia.immortalsword.cultivation.SwordType;
import com.xianxia.immortalsword.network.ModNetworking;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.EnumMap;
import java.util.Map;

public class ModItems {
    public static final Map<SwordType, ImmortalSwordItem> SWORD_ITEMS = new EnumMap<>(SwordType.class);

    public static final ResourceKey<Item> SPIRIT_STONE_KEY =
        ResourceKey.create(Registries.ITEM, ImmortalSwordMod.id("spirit_stone"));

    public static final Item SPIRIT_STONE = Registry.register(
        BuiltInRegistries.ITEM,
        SPIRIT_STONE_KEY,
        new Item(new Item.Properties().setId(SPIRIT_STONE_KEY)) {
            @Override
            public InteractionResult use(Level level, Player player, InteractionHand hand) {
                ItemStack stack = player.getItemInHand(hand);
                if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                    CultivationData data = CultivationManager.getServerData(serverPlayer.getUUID());
                    if (data.getSpiritualQi() < data.getMaxSpiritualQi()) {
                        data.regenerateQi(50.0f);
                        if (!serverPlayer.isCreative()) {
                            stack.shrink(1);
                        }
                        level.playSound(null, serverPlayer.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.8f, 1.5f);
                        serverPlayer.displayClientMessage(Component.literal("+50 Spiritual Qi Absorbed").withColor(0x64DFDF), true);
                        ModNetworking.syncToTrackingAndSelf(serverPlayer, data);
                        return InteractionResult.SUCCESS;
                    }
                }
                return InteractionResult.PASS;
            }
        }
    );

    public static final CreativeModeTab IMMORTAL_SWORD_TAB = Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        ImmortalSwordMod.id("xianxia_tab"),
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(SWORD_ITEMS.get(SwordType.ANCIENT_IMMORTAL)))
            .title(Component.literal("Immortal Sword Art"))
            .displayItems((params, output) -> {
                output.accept(SPIRIT_STONE);
                for (SwordType type : SwordType.values()) {
                    output.accept(SWORD_ITEMS.get(type));
                }
            })
            .build()
    );

    public static void register() {
        for (SwordType type : SwordType.values()) {
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ImmortalSwordMod.id(type.getId()));
            ImmortalSwordItem item = Registry.register(
                BuiltInRegistries.ITEM,
                key,
                new ImmortalSwordItem(type, new Item.Properties().setId(key))
            );
            SWORD_ITEMS.put(type, item);
        }
    }
}
