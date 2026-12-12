package dev.travelboy.handson_tfc.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

/**
 * The firepit's waiting logs: TFC's fuel slots 1 and 2 (the logs after the burning one) lean on the stones on the pit's east side
 * (the player's right in the firepit's view), each drawn as its own log, bark and rings of its wood, never alight. Slot 0, the
 * burning log, lies in the fire as TFC draws it; slot 3, where logs are put, is shown by the station as a floating item.
 */
public final class FirepitLogs {
    /** Where a waiting slot's log lies along the pit's side, from north to south (the player's side). */
    private static final float[] ALONG = {0.0F, 3.0F / 16.0F, 7.5F / 16.0F};

    private FirepitLogs() {
    }

    /** The log block this fuel is, lying east to west; null for fuel that is not a block. */
    public static BlockState log(ItemStack fuel) {
        if (!(fuel.getItem() instanceof BlockItem item)) {
            return null;
        }
        BlockState state = item.getBlock().defaultBlockState();
        return state.hasProperty(RotatedPillarBlock.AXIS) ? state.setValue(RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.X) : state;
    }

    public static BakedModel model(BlockState log) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(log);
    }

    /**
     * Turns the pose (the pit's own corner, unturned) so a whole block drawn there is a log 8 pixels long and 3 thick, its low
     * end on the ground east of the pit and its high end resting on the stones.
     */
    public static void lean(PoseStack pose, int slot) {
        pose.translate(22.5F / 16.0F, 0.0F, ALONG[slot]);
        pose.mulPose(Axis.ZP.rotationDegrees(-22.5F));
        pose.translate(-0.5F, 0.0F, 0.0F);
        pose.scale(0.5F, 3.0F / 16.0F, 3.0F / 16.0F);
    }
}
