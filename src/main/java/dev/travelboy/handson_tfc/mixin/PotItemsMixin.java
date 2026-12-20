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
import net.dries007.tfc.client.render.blockentity.PotBlockEntityRenderer;
import net.dries007.tfc.common.blockentities.PotBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.travelboy.handson_tfc.HandsOnConfig;

/**
 * TFC stacks what is in the pot in the middle of the water. While the pot's view is open, the view lays each thing on its own
 * place in the pot instead (its five slots, so the player sees which are full), and TFC's stack is left out.
 */
@Mixin(value = PotBlockEntityRenderer.class, remap = false)
public abstract class PotItemsMixin {
    @WrapOperation(
            method = "lambda$render$3(Lcom/mojang/blaze3d/vertex/PoseStack;IILnet/minecraft/client/renderer/MultiBufferSource;Lnet/dries007/tfc/common/blockentities/PotBlockEntity;Lnet/minecraftforge/items/IItemHandler;)V",
            at = @At(remap = true, value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V"),
            require = 0)
    private static void handson_tfc$leaveToTheView(ItemRenderer renderer, ItemStack stack, ItemDisplayContext context, int light, int overlay,
            PoseStack pose, MultiBufferSource buffers, Level level, int seed, Operation<Void> original,
            @Local(argsOnly = true) PotBlockEntity pot) {
        if (HandsOnConfig.enabled("pot") && DiegesisClient.isSceneDrawn(pot.getBlockPos())) {
            return;
        }
        original.call(renderer, stack, context, light, overlay, pose, buffers, level, seed);
    }
}
