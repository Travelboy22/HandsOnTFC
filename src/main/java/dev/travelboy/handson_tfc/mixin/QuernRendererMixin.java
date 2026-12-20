package dev.travelboy.handson_tfc.mixin;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.dries007.tfc.client.render.blockentity.QuernBlockEntityRenderer;
import net.dries007.tfc.common.blockentities.QuernBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.travelboy.handson_tfc.client.WorkedQuerns;

/**
 * TFC draws the flour (its first item), the handstone (its second) at its own still angle, and the grain on it (its third). While
 * the quern is worked as a station, the station draws all three: its handstone turns with the hand, its grain and flour show the
 * count, and the flour is taken from where it lies.
 */
@Mixin(value = QuernBlockEntityRenderer.class, remap = false)
public abstract class QuernRendererMixin {
    @WrapOperation(
            method = "render(Lnet/dries007/tfc/common/blockentities/QuernBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(remap = true, value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V",
                    ordinal = 0))
    private void handson_tfc$leaveFlourToStation(ItemRenderer renderer, ItemStack stack, ItemDisplayContext context, int light, int overlay,
            PoseStack pose, MultiBufferSource buffers, Level level, int seed, Operation<Void> original, QuernBlockEntity quern, float partialTick,
            PoseStack poseArg, MultiBufferSource buffersArg, int lightArg, int overlayArg) {
        if (!WorkedQuerns.isWorked(quern.getBlockPos())) {
            original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
        }
    }

    @WrapOperation(
            method = "render(Lnet/dries007/tfc/common/blockentities/QuernBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(remap = true, value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V",
                    ordinal = 1))
    private void handson_tfc$leaveHandstoneToStation(ItemRenderer renderer, ItemStack stack, ItemDisplayContext context, int light, int overlay,
            PoseStack pose, MultiBufferSource buffers, Level level, int seed, Operation<Void> original, QuernBlockEntity quern, float partialTick,
            PoseStack poseArg, MultiBufferSource buffersArg, int lightArg, int overlayArg) {
        if (!WorkedQuerns.isWorked(quern.getBlockPos())) {
            original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
        }
    }

    @WrapOperation(
            method = "render(Lnet/dries007/tfc/common/blockentities/QuernBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(remap = true, value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V",
                    ordinal = 2))
    private void handson_tfc$leaveGrainToStation(ItemRenderer renderer, ItemStack stack, ItemDisplayContext context, int light, int overlay,
            PoseStack pose, MultiBufferSource buffers, Level level, int seed, Operation<Void> original, QuernBlockEntity quern, float partialTick,
            PoseStack poseArg, MultiBufferSource buffersArg, int lightArg, int overlayArg) {
        if (!WorkedQuerns.isWorked(quern.getBlockPos())) {
            original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
        }
    }

    /** The stone's turn: eased from where the hand left it when the player has just stepped away from the station. */
    @WrapOperation(
            method = "render(Lnet/dries007/tfc/common/blockentities/QuernBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE", target = "Lnet/dries007/tfc/common/blockentities/QuernBlockEntity;getRotationAngle(F)F"))
    private float handson_tfc$settleFromHand(QuernBlockEntity quern, float partialTick, Operation<Float> original) {
        return WorkedQuerns.handstoneAngle(quern.getBlockPos(), original.call(quern, partialTick));
    }
}
