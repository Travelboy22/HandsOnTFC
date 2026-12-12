package dev.travelboy.handson_tfc.mixin;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.dries007.tfc.client.render.blockentity.AnvilBlockEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.travelboy.handson_tfc.HandsOnConfig;

/**
 * TFC lays the hammer on the anvil (its first item) with its handle over the flux. With the anvil station on, the hammer lies a
 * little further toward the horn and turned over, so the flux shows; the station's hammer place matches it.
 */
@Mixin(value = AnvilBlockEntityRenderer.class, remap = false)
public abstract class AnvilHammerMixin {
    /** Toward the horn, in TFC's item steps (its 1.15 apart): about one and a half pixels. */
    private static final float TOWARD_HORN = -0.3F;

    @WrapOperation(
            method = "render(Lnet/dries007/tfc/common/blockentities/AnvilBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V",
                    ordinal = 0),
            require = 0)
    private void handson_tfc$hammerClearOfFlux(ItemRenderer renderer, ItemStack stack, ItemDisplayContext context, int light, int overlay,
            PoseStack pose, MultiBufferSource buffers, Level level, int seed, Operation<Void> original) {
        if (!HandsOnConfig.enabled("anvil")) {
            original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
            return;
        }
        pose.pushPose();
        pose.translate(TOWARD_HORN, 0.0F, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
        pose.popPose();
    }
}
