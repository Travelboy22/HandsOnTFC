package dev.travelboy.handson_tfc.client;

import java.util.List;

import org.joml.Vector3f;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.event.ModelEvent;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.scene.Visual;
import com.pockyl.diegesis.api.state.SlotRef;

import dev.travelboy.handson_tfc.HandsOnTFC;
import dev.travelboy.handson_tfc.station.FurnaceStations;

/**
 * The blast furnace's tuyere, as a real one: the view draws the furnace itself with a hole in its front low down, at the hearth.
 * The tuyere is put into the hole, and lies in it as a glass tube in the tuyere's own colour, sloping down into the furnace, all inside the block.
 * While the furnace burns, the tube's inner end, reaching into the hearth, glows red-hot, breathing softly and slowly.
 */
final class TuyereBehavior implements StationBehavior {
    private static final String FURNACE = "furnace";
    private static final String TUBE = "tuyere_tube";
    private static final String TIP = "tuyere_tip";
    private static final String ORE_METER = "ore_meter";
    private static final String FUEL_METER = "fuel_meter";
    /** The meters are drawn 5.6 scene pixels tall: one of their 66 screen pixels is this many scene pixels. */
    private static final float METER_PIXEL = 5.6F / 66.0F;
    /** The colour the inner end of the pipe glows at full heat. */
    private static final int HOT = 0xFF6A48;
    /** How see-through the glass tube is. */
    private static final float GLASS = 0.6F;
    /** TFC's tuyere metals, each with its own tube model textured from the tuyere's own sprite. */
    private static final List<String> METALS = List.of("bismuth_bronze", "black_bronze", "bronze", "copper", "wrought_iron", "steel",
            "black_steel", "red_steel", "blue_steel");
    private static final ResourceLocation UNLIT = HandsOnTFC.id("block/blast_furnace_divot");
    private static final ResourceLocation LIT = HandsOnTFC.id("block/blast_furnace_divot_lit");
    private static final Vector3f FURNACE_ANCHOR = new Vector3f(8, 0, 8);
    private static final Vector3f TUBE_ANCHOR = new Vector3f(8, 0, 0);

    private Boolean lit;
    private Item shown;
    private boolean shownSet;
    /** How hot the pipe's inner end looks, 0 to 1: it heats up and cools down over a second or two. */
    private float heat;
    private final FurnaceMeterPainter oreMeter = new FurnaceMeterPainter(false, METER_PIXEL);
    private final FurnaceMeterPainter fuelMeter = new FurnaceMeterPainter(true, METER_PIXEL);
    private String meterTips = "";
    /** Whether the tip is drawn glowing (emissive) now; null until first set. */
    private Boolean tipGlowing;
    private long last = System.nanoTime();

    TuyereBehavior(StationView view) {
    }

    static void register(ModelEvent.RegisterAdditional event) {
        event.register(ModelResourceLocation.standalone(UNLIT));
        event.register(ModelResourceLocation.standalone(LIT));
        METALS.forEach(metal -> {
            event.register(ModelResourceLocation.standalone(tube(metal)));
            event.register(ModelResourceLocation.standalone(tip(metal)));
        });
    }

    private static ResourceLocation tube(String metal) {
        return HandsOnTFC.id("block/tuyere_tube/" + metal);
    }

    private static ResourceLocation tip(String metal) {
        return HandsOnTFC.id("block/tuyere_tube_tip/" + metal);
    }

    /** A tuyere's metal, for its pipe: its own, or bronze for a tuyere from another mod. */
    private static String metalOf(Item item) {
        String path = BuiltInRegistries.ITEM.getKey(item).getPath();
        String metal = path.substring(path.lastIndexOf('/') + 1);
        return METALS.contains(metal) ? metal : "bronze";
    }

    @Override
    public void onSceneReady(StationView view) {
        view.node(ORE_METER).ifPresent(node -> node.setPainter(oreMeter));
        view.node(FUEL_METER).ifPresent(node -> node.setPainter(fuelMeter));
        meterTips = "";
        lit = null;
        shownSet = false;
        frame(view, 0.0F);
    }

    @Override
    public void frame(StationView view, float partialTick) {
        BlockState state = view.level().getBlockState(view.pos());
        boolean on = state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT);
        if (lit == null || lit != on) {
            lit = on;
            view.node(FURNACE).ifPresent(node -> node.setVisual(Visual.ofModel(on ? LIT : UNLIT).withAnchor(FURNACE_ANCHOR)));
        }
        ItemStack tuyere = view.state().getItem(SlotRef.of(FurnaceStations.TUYERE, 0));
        Item item = tuyere.isEmpty() ? null : tuyere.getItem();
        if (!shownSet || item != shown) {
            shownSet = true;
            shown = item;
            view.node(TUBE).ifPresent(node -> {
                node.setVisible(item != null);
                if (item != null) {
                    node.setVisual(Visual.ofModel(tube(metalOf(item))).withAnchor(TUBE_ANCHOR).asGlass(GLASS));
                }
            });
            view.node(TIP).ifPresent(node -> node.setVisible(item != null));
            tipGlowing = null;
        }
        long now = System.nanoTime();
        float dt = Math.min(0.1F, (now - last) / 1.0E9F);
        last = now;
        heat = on && item != null ? Math.min(1.0F, heat + dt * 0.7F) : Math.max(0.0F, heat - dt * 0.4F);
        float seconds = (now % 1_000_000_000_000L) / 1.0E9F;
        // A slow, soft breathing (about two seconds a breath, a small change), never a flicker: the player may be seizure-sensitive.
        float flicker = 0.92F + 0.06F * (float) Math.sin(seconds * 3.1F);
        float t = heat * flicker;
        boolean glowing = heat > 0.0F;
        if (item != null && (tipGlowing == null || tipGlowing != glowing)) {
            tipGlowing = glowing;
            // While hot it is emissive, so it shows bright in the dark of the hole; cold, it is lit like the rest of the pipe.
            Visual visual = Visual.ofModel(tip(metalOf(item))).withAnchor(TUBE_ANCHOR).asGlass(GLASS);
            view.node(TIP).ifPresent(node -> node.setVisual(glowing ? visual.asEmissive() : visual));
        }
        view.node(TIP).ifPresent(node -> node.setTint(glowing ? blend(t) : 0xFFFFFFFF));
        // TFC's ore and fuel meters in the window, from what the server says the furnace holds; the most a full chimney holds
        // is TFC's own server setting, as its screen reads it.
        var data = view.state().data();
        int ore = data.getInt(dev.travelboy.handson_tfc.station.Heats.ORE);
        int fuel = data.getInt(dev.travelboy.handson_tfc.station.Heats.FUEL);
        int capacity = data.getInt(dev.travelboy.handson_tfc.station.Heats.CAPACITY);
        int max = net.dries007.tfc.config.TFCConfig.SERVER.blastFurnaceCapacity.get()
                * net.dries007.tfc.config.TFCConfig.SERVER.blastFurnaceMaxChimneyHeight.get();
        oreMeter.show(ore, capacity, max, on);
        fuelMeter.show(fuel, capacity, max, on);
        String tips = ore + "/" + fuel + "/" + capacity;
        if (!tips.equals(meterTips)) {
            meterTips = tips;
            // TFC's own hover text for its meters.
            view.node(ORE_METER).ifPresent(node -> node.setTooltip(net.minecraft.network.chat.Component.translatable("tfc.tooltip.blast_furnace_ore", ore, capacity)));
            view.node(FUEL_METER).ifPresent(node -> node.setTooltip(net.minecraft.network.chat.Component.translatable("tfc.tooltip.blast_furnace_fuel", fuel, capacity)));
        }
    }


    /** The plain metal's colour (white, no tint) toward red-hot by {@code t}. */
    private static int blend(float t) {
        int r = Math.round(255 + ((HOT >> 16 & 0xFF) - 255) * t);
        int g = Math.round(255 + ((HOT >> 8 & 0xFF) - 255) * t);
        int b = Math.round(255 + ((HOT & 0xFF) - 255) * t);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}
