package dev.travelboy.handson_tfc.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.dries007.tfc.client.render.blockentity.GrillBlockEntityRenderer;
import net.dries007.tfc.common.blockentities.GrillBlockEntity;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.travelboy.handson_tfc.HandsOnConfig;

/**
 * What lies on the grill's grate, with the grill station on: turned to face the player, who always sees the grill from the
 * north (TFC turns it half round, away from them), and each a hair above the one before, so that where two touch they do not
 * flicker through each other (TFC lays them all at the same height).
 */
@Mixin(value = GrillBlockEntityRenderer.class, remap = false)
public abstract class GrillItemsMixin {
    /** How far each thing on the grate lies above the one before, in blocks. */
    @Unique
    private static final double handson_tfc$STEP = 0.004;

    @Unique
    private static int handson_tfc$laid;

    @Inject(method = "render(Lnet/dries007/tfc/common/blockentities/GrillBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("HEAD"), require = 0)
    private void handson_tfc$start(GrillBlockEntity grill, float partialTick, PoseStack pose,
            net.minecraft.client.renderer.MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
        handson_tfc$laid = 0;
    }

    @WrapOperation(method = "lambda$render$0(Lcom/mojang/blaze3d/vertex/PoseStack;IILnet/minecraft/client/renderer/MultiBufferSource;Lnet/dries007/tfc/common/blockentities/GrillBlockEntity;Lnet/minecraftforge/items/IItemHandler;)V",
            at = @At(remap = true, value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V"), require = 0)
    private static void handson_tfc$apart(PoseStack pose, double x, double y, double z, Operation<Void> original) {
        double lift = HandsOnConfig.enabled("grill") ? handson_tfc$laid++ * handson_tfc$STEP : 0.0;
        original.call(pose, x, y + lift, z);
    }

    @WrapOperation(method = "lambda$render$0(Lcom/mojang/blaze3d/vertex/PoseStack;IILnet/minecraft/client/renderer/MultiBufferSource;Lnet/dries007/tfc/common/blockentities/GrillBlockEntity;Lnet/minecraftforge/items/IItemHandler;)V",
            at = @At(remap = true, value = "INVOKE", target = "Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;", ordinal = 1), require = 0)
    private static Quaternionf handson_tfc$facePlayer(Axis axis, float degrees, Operation<Quaternionf> original) {
        return original.call(axis, HandsOnConfig.enabled("grill") ? degrees + 180.0F : degrees);
    }
}
