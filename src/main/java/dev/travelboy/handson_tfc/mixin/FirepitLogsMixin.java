package dev.travelboy.handson_tfc.mixin;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.dries007.tfc.client.render.blockentity.FirepitBlockEntityRenderer;
import net.dries007.tfc.common.blockentities.AbstractFirepitBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.devices.FirepitBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.client.FirepitLogs;

/**
 * TFC draws one log in the firepit for each of its four fuel slots. But the log that burns is no longer in them: TFC takes it
 * out of slot 0 as it catches, so slot 0 is the next to burn. With the station on (a firepit, a grill or a pot; the stove and the
 * stove pot keep TFC's look), one log lies in the middle of the fire while it burns, and the next three lean on the stones on
 * the pit's east side as plain logs of their own wood (FirepitLogs, which also rolls them down and drops them into the fire).
 */
@Mixin(value = FirepitBlockEntityRenderer.class, remap = false)
public abstract class FirepitLogsMixin {
    @Unique
    private int handson_tfc$drawn;

    @Inject(method = "render(Lnet/dries007/tfc/common/blockentities/AbstractFirepitBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("HEAD"), require = 0)
    private void handson_tfc$start(AbstractFirepitBlockEntity<?> fire, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay, CallbackInfo ci) {
        handson_tfc$drawn = 0;
    }

    @WrapOperation(
            method = "render(Lnet/dries007/tfc/common/blockentities/AbstractFirepitBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(remap = true, value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;tesselateWithAO(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JILnet/minecraftforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)V"),
            require = 0)
    private void handson_tfc$noLogsInThePit(ModelBlockRenderer renderer, BlockAndTintGetter level, BakedModel model, BlockState state,
            BlockPos pos, PoseStack pose, VertexConsumer buffer, boolean checkSides, RandomSource random, long seed, int overlay,
            ModelData data, RenderType type, Operation<Void> original, @Local(argsOnly = true) AbstractFirepitBlockEntity<?> fire) {
        // The k-th log TFC draws is the k-th filled fuel slot.
        int slot = -1;
        for (int i = 0, seen = 0; i < 4; i++) {
            if (!dev.travelboy.handson_tfc.station.Inv.of(fire).getStackInSlot(i).isEmpty() && seen++ == handson_tfc$drawn) {
                slot = i;
                break;
            }
        }
        handson_tfc$drawn++;
        if (slot >= 0 && handson_tfc$ours(fire) && FirepitLogs.log(dev.travelboy.handson_tfc.station.Inv.of(fire).getStackInSlot(slot)) != null) {
            // Logs are drawn on the pile beside the pit (below), not in it.
            return;
        }
        // Fuel that is not a log (peat, a stick bundle) keeps TFC's own look.
        original.call(renderer, level, model, state, pos, pose, buffer, checkSides, random, seed, overlay, data, type);
    }

    /** A firepit, a grill or a pot whose station is on (the stove and stove pot keep TFC's look). */
    @Unique
    private static boolean handson_tfc$ours(AbstractFirepitBlockEntity<?> fire) {
        BlockState state = fire.getBlockState();
        if (state.is(TFCBlocks.FIREPIT.get())) {
            return HandsOnConfig.enabled("firepit");
        }
        if (state.is(TFCBlocks.GRILL.get())) {
            return HandsOnConfig.enabled("grill");
        }
        return state.is(TFCBlocks.POT.get()) && HandsOnConfig.enabled("pot");
    }

    /** The pile of waiting logs, the one going into the fire, and the log burning in the middle of the pit while it is lit. */
    @Inject(method = "render(Lnet/dries007/tfc/common/blockentities/AbstractFirepitBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("TAIL"), require = 0)
    private void handson_tfc$pileAndFire(AbstractFirepitBlockEntity<?> fire, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay, CallbackInfo ci) {
        if (fire.getLevel() == null || !handson_tfc$ours(fire)) {
            return;
        }
        FirepitLogs.drawPile(fire, pose, buffers, light, partialTick);
        if (fire.getBlockState().is(TFCBlocks.FIREPIT.get())) {
            // The grill's and the pot's food stays TFC's own, on the grate and in the water.
            FirepitLogs.drawDone(fire, pose, buffers, light, overlay, partialTick);
        }
        if (!fire.getBlockState().getValue(FirepitBlock.LIT)) {
            return;
        }
        pose.pushPose();
        if (fire.getBlockState().getValue(FirepitBlock.AXIS) == Direction.Axis.Z) {
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            pose.translate(-0.5F, -0.5F, -0.5F);
        }
        // TFC's first log lies off to one side of the pit; this brings it to the middle.
        pose.translate(-FirepitLogs.BURNING_OFF_X, 0.0F, -FirepitLogs.BURNING_OFF_Z);
        net.minecraft.client.Minecraft.getInstance().getBlockRenderer().getModelRenderer().tesselateWithAO(fire.getLevel(),
                FirepitLogs.burning(), fire.getBlockState(), fire.getBlockPos(), pose, buffers.getBuffer(RenderType.solid()), true,
                RandomSource.create(), 42L, overlay, ModelData.EMPTY, RenderType.solid());
        pose.popPose();
    }
}
