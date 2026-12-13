package dev.travelboy.handson_tfc.client;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.state.SlotRef;

import dev.travelboy.handson_tfc.station.SaladStation;

/** The salad bowl: TFC's placed bowl of the kind in hand, and a faint square on each empty place in it, gone once something lies there. */
final class SaladBehavior implements StationBehavior {
    private static final int PLACES = 5;

    SaladBehavior(StationView view) {
    }

    @Override
    public void onSceneReady(StationView view) {
        // TFC's own placed bowl: the ceramic one for a ceramic bowl in hand, else the wooden one.
        var held = net.minecraft.client.Minecraft.getInstance().player == null ? net.minecraft.world.item.ItemStack.EMPTY
                : net.minecraft.client.Minecraft.getInstance().player.getMainHandItem();
        boolean ceramic = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(held.getItem()).getPath().contains("ceramic");
        String block = ceramic ? "ceramic/bowl" : "wooden_bowl";
        net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tfc", block))
                .ifPresent(bowl -> view.node("bowl").ifPresent(node -> node.setVisual(
                        com.pockyl.diegesis.api.scene.Visual.ofBlock(bowl.defaultBlockState()))));
        for (int i = 0; i < PLACES; i++) {
            view.node("input_" + i + "_hint").ifPresent(node -> node.setPainter(new SquareHintPainter(3.0F)));
        }
    }

    @Override
    public void tick(StationView view) {
        for (int i = 0; i < PLACES; i++) {
            boolean empty = view.state().getItem(SlotRef.of(SaladStation.INPUT, i)).isEmpty();
            view.node("input_" + i + "_hint").ifPresent(node -> node.setVisible(empty));
        }
    }
}
