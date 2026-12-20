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
import com.pockyl.diegesis.api.client.DiegesisClient;
import net.dries007.tfc.client.render.blockentity.NestBoxBlockEntityRenderer;
import net.dries007.tfc.common.blockentities.NestBoxBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.travelboy.handson_tfc.HandsOnConfig;

/**
 * TFC lays the nest box's eggs out in its corners. While the box's view is open, the view lays its four places a little nearer the
 * middle, and TFC's own drawing is left out.
 */
@Mixin(value = NestBoxBlockEntityRenderer.class, remap = false)
public abstract class NestItemsMixin {
    @WrapOperation(
            method = "lambda$render$0(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/entity/ItemRenderer;IILnet/minecraft/client/renderer/MultiBufferSource;Lnet/dries007/tfc/common/blockentities/NestBoxBlockEntity;Lnet/minecraftforge/items/IItemHandler;)V",
            at = @At(remap = true, value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V"),
            require = 0)
    private static void handson_tfc$leaveToTheView(ItemRenderer renderer, ItemStack stack, ItemDisplayContext context, int light, int overlay,
            PoseStack pose, MultiBufferSource buffers, Level level, int seed, Operation<Void> original,
            @Local(argsOnly = true) NestBoxBlockEntity nest) {
        if (HandsOnConfig.enabled("nest_box") && DiegesisClient.isSceneDrawn(nest.getBlockPos())) {
            return;
        }
        original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
    }
}
