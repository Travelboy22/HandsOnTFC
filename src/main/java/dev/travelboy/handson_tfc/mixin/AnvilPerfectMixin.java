package dev.travelboy.handson_tfc.mixin;

import net.minecraft.server.level.ServerPlayer;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.dries007.tfc.util.advancements.GenericTrigger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.travelboy.handson_tfc.station.AnvilStation;

/**
 * TFC grants "Perfectly Forged" inside its work step, from its step count, which on the hammer anvil is always perfect. While a
 * hammer anvil blow is being applied the grant waits; the station grants it itself once the blows' scores come out perfect. TFC's
 * own screen (the paper) is untouched: there TFC grants it as always.
 */
@Mixin(value = AnvilBlockEntity.class, remap = false)
public abstract class AnvilPerfectMixin {
    @WrapOperation(
            method = "work(Lnet/minecraft/server/level/ServerPlayer;Lnet/dries007/tfc/common/capabilities/forge/ForgeStep;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE",
                    target = "Lnet/dries007/tfc/util/advancements/GenericTrigger;trigger(Lnet/minecraft/server/level/ServerPlayer;)V"))
    private void handson_tfc$holdPerfect(GenericTrigger trigger, ServerPlayer player, Operation<Void> original) {
        if (AnvilStation.isHammering()) {
            AnvilStation.holdPerfectGrant();
        } else {
            original.call(trigger, player);
        }
    }
}
