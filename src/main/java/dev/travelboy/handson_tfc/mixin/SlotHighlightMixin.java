package dev.travelboy.handson_tfc.mixin;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import net.dries007.tfc.common.blocks.devices.GrillBlock;
import net.dries007.tfc.common.blocks.devices.QuernBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.travelboy.handson_tfc.HandsOnConfig;

/**
 * TFC outlines in red the place on a grill or a quern the player is aiming at, for its own click to put something right there.
 * With the station on, a click opens the station's view instead, so the red box would point at a click that does not happen:
 * the block gets the plain outline.
 */
@Mixin(value = {GrillBlock.class, QuernBlock.class}, remap = false)
public abstract class SlotHighlightMixin {
    @Inject(method = "drawHighlight", at = @At("HEAD"), cancellable = true, require = 0)
    private void handson_tfc$plainOutline(Level level, BlockPos pos, Player player, BlockHitResult hit, PoseStack pose,
            MultiBufferSource buffers, Vec3 camera, CallbackInfoReturnable<Boolean> cir) {
        String station = (Object) this instanceof GrillBlock ? "grill" : "quern";
        if (HandsOnConfig.enabled(station)) {
            cir.setReturnValue(false);
        }
    }
}
