package dev.travelboy.handson_tfc.mixin;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.dries007.tfc.client.render.blockentity.AnvilBlockEntityRenderer;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.dries007.tfc.common.blocks.rock.RockAnvilBlock;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import dev.travelboy.handson_tfc.HandsOnConfig;

/**
 * TFC lays the hammer on the anvil (its first item) with its handle over the flux, and the flux (its last) where the ingots
 * cover it. With the anvil station on, the hammer lies a little further toward the horn, mirrored, and the flux a little toward the
 * horn too, so all of them show; the station's places match. A stone anvil has no facing and TFC lays its items as if it faced
 * south; the stone anvil station keeps to the north, so there they lie as on a metal anvil facing north.
 */
@Mixin(value = AnvilBlockEntityRenderer.class, remap = false)
public abstract class AnvilHammerMixin {
    /** Toward the horn, in TFC's item steps (its 1.15 apart): about one and a half pixels. */
    private static final float TOWARD_HORN = -0.3F;
    private static final float FLUX_TOWARD_HORN = -0.35F;
    /** And toward the anvil's far side by about a pixel, onto the place the player clicks. */
    private static final float FLUX_UP = 0.31F;

    /*
     * TFC 3 lays the anvil's items mirrored from TFC 4: hammer at +1.2, then the piece 1.3 back, the second piece 0.4 further, the
     * flux 0.9 forward. The station's places follow TFC 4's layout, so with the station on TFC 3 lays them out as TFC 4 does: the
     * hammer at -0.4, the piece 1.15 on, the second 0.4 on, the flux 0.9 back.
     */
    /** TFC 3 draws the anvil's items inside a lambda of render (its inventory capability's ifPresent). */
    private static final String LAMBDA = "lambda$render$0(Lnet/minecraft/world/level/block/state/BlockState;Lnet/dries007/tfc/common/blockentities/AnvilBlockEntity;Lcom/mojang/blaze3d/vertex/PoseStack;IILnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraftforge/items/IItemHandler;)V";
    private static final String RENDER = "render(Lnet/dries007/tfc/common/blockentities/AnvilBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V";

    @ModifyConstant(method = LAMBDA, constant = @Constant(floatValue = 1.2F), require = 0)
    private static float handson_tfc$hammerAsTfc4(float value) {
        return HandsOnConfig.enabled("anvil") ? -0.4F : value;
    }

    @ModifyConstant(method = LAMBDA, constant = @Constant(floatValue = -1.3F), require = 0)
    private static float handson_tfc$pieceAsTfc4(float value) {
        return HandsOnConfig.enabled("anvil") ? 1.15F : value;
    }

    @ModifyConstant(method = LAMBDA, constant = @Constant(floatValue = -0.4F), require = 0)
    private static float handson_tfc$secondAsTfc4(float value) {
        return HandsOnConfig.enabled("anvil") ? 0.4F : value;
    }

    @ModifyConstant(method = LAMBDA, constant = @Constant(floatValue = 0.9F), require = 0)
    private static float handson_tfc$fluxAsTfc4(float value) {
        return HandsOnConfig.enabled("anvil") ? -0.9F : value;
    }

    @WrapOperation(
            method = "lambda$render$0(Lnet/minecraft/world/level/block/state/BlockState;Lnet/dries007/tfc/common/blockentities/AnvilBlockEntity;Lcom/mojang/blaze3d/vertex/PoseStack;IILnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraftforge/items/IItemHandler;)V",
            at = @At(remap = true, value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V",
                    ordinal = 0),
            require = 0)
    private static void handson_tfc$hammerClearOfFlux(ItemRenderer renderer, ItemStack stack, ItemDisplayContext context, int light, int overlay,
            PoseStack pose, MultiBufferSource buffers, Level level, int seed, Operation<Void> original) {
        if (!HandsOnConfig.enabled("anvil")) {
            original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
            return;
        }
        pose.pushPose();
        pose.translate(TOWARD_HORN, 0.0F, 0.0F);
        // Turned over top to bottom, then end to end: TFC's hammer mirrored left to right.
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
        pose.popPose();
    }

    /**
     * The piece (TFC's main input). While the hammer anvil is working it, the station draws it changing shape blow by blow, so
     * TFC leaves it out (see WorkedAnvils).
     */
    @WrapOperation(
            method = "lambda$render$0(Lnet/minecraft/world/level/block/state/BlockState;Lnet/dries007/tfc/common/blockentities/AnvilBlockEntity;Lcom/mojang/blaze3d/vertex/PoseStack;IILnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraftforge/items/IItemHandler;)V",
            at = @At(remap = true, value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V",
                    ordinal = 1),
            require = 0)
    private static void handson_tfc$leavePieceToStation(ItemRenderer renderer, ItemStack stack, ItemDisplayContext context, int light, int overlay,
            PoseStack pose, MultiBufferSource buffers, Level level, int seed, Operation<Void> original,
            @Local(argsOnly = true) AnvilBlockEntity anvil) {
        if (!dev.travelboy.handson_tfc.client.WorkedAnvils.isWorked(anvil.getBlockPos())) {
            original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
        }
    }

    /** The flux, toward the horn by about a pixel (in TFC's flux frame, scaled 0.6), off the ingots. */
    @WrapOperation(
            method = "lambda$render$0(Lnet/minecraft/world/level/block/state/BlockState;Lnet/dries007/tfc/common/blockentities/AnvilBlockEntity;Lcom/mojang/blaze3d/vertex/PoseStack;IILnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraftforge/items/IItemHandler;)V",
            at = @At(remap = true, value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V",
                    ordinal = 3),
            require = 0)
    private static void handson_tfc$fluxOffIngots(ItemRenderer renderer, ItemStack stack, ItemDisplayContext context, int light, int overlay,
            PoseStack pose, MultiBufferSource buffers, Level level, int seed, Operation<Void> original) {
        if (!HandsOnConfig.enabled("anvil")) {
            original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
            return;
        }
        pose.pushPose();
        pose.translate(FLUX_TOWARD_HORN, FLUX_UP, 0.0F);
        original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
        pose.popPose();
    }

    @WrapOperation(
            method = "lambda$render$0(Lnet/minecraft/world/level/block/state/BlockState;Lnet/dries007/tfc/common/blockentities/AnvilBlockEntity;Lcom/mojang/blaze3d/vertex/PoseStack;IILnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraftforge/items/IItemHandler;)V",
            at = @At(remap = true, value = "INVOKE", target = "Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;", ordinal = 1),
            require = 0)
    private static Quaternionf handson_tfc$stoneAnvilFacesNorth(Axis axis, float degrees, Operation<Quaternionf> original,
            @Local(argsOnly = true) AnvilBlockEntity anvil) {
        if (HandsOnConfig.enabled("anvil") && anvil.getBlockState().getBlock() instanceof RockAnvilBlock) {
            degrees += 180.0F;
        }
        return original.call(axis, degrees);
    }
}
