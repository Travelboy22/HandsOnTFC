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
import net.dries007.tfc.client.render.blockentity.CharcoalForgeBlockEntityRenderer;
import net.dries007.tfc.common.blockentities.CharcoalForgeBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.travelboy.handson_tfc.HandsOnConfig;

/**
 * TFC stands what is in the charcoal forge up in the coals. While the forge's view is open, the view lays everything flat where
 * TFC's forge screen has it, and TFC's own drawing is left out.
 */
@Mixin(value = CharcoalForgeBlockEntityRenderer.class, remap = false)
public abstract class ForgeItemsMixin {
    @WrapOperation(
            method = "render(Lnet/dries007/tfc/common/blockentities/CharcoalForgeBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(remap = true, value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V"),
            require = 0)
    private void handson_tfc$leaveToTheView(ItemRenderer renderer, ItemStack stack, ItemDisplayContext context, int light, int overlay,
            PoseStack pose, MultiBufferSource buffers, Level level, int seed, Operation<Void> original,
            @Local(argsOnly = true) CharcoalForgeBlockEntity forge) {
        if (HandsOnConfig.enabled("charcoal_forge") && DiegesisClient.isSceneDrawn(forge.getBlockPos())) {
            return;
        }
        original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
    }
}
