package com.xianxia.immortalsword.item;

import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import com.xianxia.immortalsword.cultivation.SkillType;
import com.xianxia.immortalsword.cultivation.SwordType;
import com.xianxia.immortalsword.network.ModNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class ImmortalSwordItem extends Item {
    private final SwordType swordType;

    public ImmortalSwordItem(SwordType swordType, Properties properties) {
        super(properties.stacksTo(1));
        this.swordType = swordType;
    }

    public SwordType getSwordType() {
        return swordType;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            CultivationData data = CultivationManager.getServerData(serverPlayer.getUUID());
            if (serverPlayer.isShiftKeyDown()) {
                data.setActiveSword(swordType);
                data.setSwordsSummoned(true);
                level.playSound(null, serverPlayer.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7f, 1.6f);
                serverPlayer.displayClientMessage(
                    Component.literal("Attuned Soul Sword: " + swordType.getDisplayName()).withColor(swordType.getPrimaryColor()),
                    true
                );
                ModNetworking.syncToTrackingAndSelf(serverPlayer, data);
            } else {
                if (data.getActiveSword() != swordType) {
                    data.setActiveSword(swordType);
                    ModNetworking.syncToTrackingAndSelf(serverPlayer, data);
                }
                CultivationManager.handleCastSkill(serverPlayer, SkillType.SWORD_QI);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        Item.TooltipContext context,
        TooltipDisplay display,
        Consumer<Component> tooltipAdder,
        TooltipFlag flag
    ) {
        tooltipAdder.accept(Component.literal("Grade: Immortal Spirit Artifact").withColor(swordType.getSecondaryColor()));
        tooltipAdder.accept(Component.literal("Sword Power: " + String.format("%.1f", swordType.getBaseDamage())).withColor(0xE9ECEF));
        tooltipAdder.accept(Component.literal("Flight Speed: " + (int) (swordType.getFlightSpeedMultiplier() * 100) + "%").withColor(0x90E0EF));
        tooltipAdder.accept(Component.literal("Right-Click: Unleash Sword Qi").withColor(0xADB5BD));
        tooltipAdder.accept(Component.literal("Sneak + Right-Click: Attune & Summon Array").withColor(0xFFD166));
    }
}
