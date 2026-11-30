package com.xianxia.immortalsword.mixin;

import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import com.xianxia.immortalsword.flight.SwordFlightController;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerEntityFlightMixin {

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void immortalSword$onTravel(Vec3 travelVector, CallbackInfo ci) {
        Player self = (Player) (Object) this;
        CultivationData data = self.level().isClientSide()
            ? CultivationManager.getClientData(self.getUUID(), self.isLocalPlayer())
            : CultivationManager.getServerData(self.getUUID());

        if (data.isSwordRiding() && !self.getAbilities().flying && !self.isPassenger()) {
            SwordFlightController.applySwordFlightPhysics(self, data);
            self.move(net.minecraft.world.entity.MoverType.SELF, self.getDeltaMovement());
            ci.cancel();
        }
    }
}
