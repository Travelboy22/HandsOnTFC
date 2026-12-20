package dev.travelboy.handson_tfc.station;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.BellowsBlockEntity;
import net.dries007.tfc.common.blockentities.CharcoalForgeBlockEntity;
import net.dries007.tfc.common.blockentities.CrucibleBlockEntity;
import net.dries007.tfc.common.blockentities.QuernBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.devices.BellowsBlock;
import net.dries007.tfc.common.capabilities.forge.ForgeRule;
import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.dries007.tfc.common.capabilities.forge.ForgingBonus;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.capabilities.forge.ForgingCapability;
import net.dries007.tfc.common.capabilities.heat.HeatCapability;
import net.dries007.tfc.common.recipes.AnvilRecipe;

import dev.travelboy.handson_tfc.HandsOnConfig;
import dev.travelboy.handson_tfc.HandsOnTFC;

/**
 * Dev-only tests (not in the mod jar): every station's own logic run on real TFC blocks, as Diegesis runs it on the server when a
 * player works there, through {@link FakeStation}. Each test finishes a real TFC craft where the station drives one, and checks the
 * opening rules: TFC's GUI on sneak, a prospector's pick never opens a station, a switched-off station never opens. Run with
 * {@code gradlew runGameTestServer}.
 */
@GameTestHolder(HandsOnTFC.MOD_ID)
@PrefixGameTestTemplate(false)
public class StationGameTests {
    private static final String T = "floor";

    // ---------- helpers ----------

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(new ResourceLocation(id));
    }

    private static ItemStack stack(String id, int count) {
        return new ItemStack(item(id), count);
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(new ResourceLocation(id));
    }

    /** Puts {@code block} on a stone floor at {@code rel} and returns its absolute position. */
    private static BlockPos put(GameTestHelper h, int x, int z, BlockState state) {
        h.setBlock(x, 1, z, Blocks.STONE);
        h.setBlock(x, 2, z, state);
        return h.absolutePos(new BlockPos(x, 2, z));
    }

    /** A survival player standing next to the block, as Diegesis needs it within reach. */
    private static ServerPlayer player(GameTestHelper h, BlockPos near) {
        ServerPlayer player = fakePlayer(h);
        player.moveTo(near.getX() + 0.5, near.getY(), near.getZ() + 2.5);
        player.getInventory().clearContent();
        return player;
    }

    /**
     * A survival server player with no connection (NeoForge's fake player): a mock player joining the level would make TFC send its
     * data to a connection that cannot take it.
     */
    private static ServerPlayer fakePlayer(GameTestHelper h) {
        var player = net.minecraftforge.common.util.FakePlayerFactory.get(h.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "handson_tfc_test"));
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        return player;
    }

    private static boolean opens(StationType type, ServerPlayer player, BlockPos pos) {
        return type.openCondition().test(player, pos, player.level().getBlockState(pos));
    }

    private static CompoundTag data(String key, String value) {
        CompoundTag tag = new CompoundTag();
        tag.putString(key, value);
        return tag;
    }

    private static CompoundTag data(String key, float value) {
        CompoundTag tag = new CompoundTag();
        tag.putFloat(key, value);
        return tag;
    }

    private static CompoundTag data(String key, int value) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(key, value);
        return tag;
    }

    private static void check(GameTestHelper h, boolean condition, String message) {
        if (!condition) {
            h.fail(message);
        }
    }

    @SuppressWarnings("unchecked")
    private static ForgeConfigSpec.BooleanValue switchOf(String station) {
        return (ForgeConfigSpec.BooleanValue) HandsOnConfig.SPEC.getValues().get(List.of("stations", station));
    }

    // ---------- coverage ----------

    /** Every TFC block of every wood, metal and rock opens the station meant for it. */
    @GameTest(template = T)
    public static void everyTfcWorkstationHasItsStation(GameTestHelper h) {
        Map<String, StationType> expected = Map.ofEntries(
                Map.entry("tfc:quern", QuernStation.TYPE),
                Map.entry("tfc:metal/anvil/copper", AnvilStation.TYPE),
                Map.entry("tfc:metal/anvil/red_steel", AnvilStation.TYPE),
                Map.entry("tfc:rock/anvil/granite", AnvilStation.ROCK_TYPE),
                Map.entry("tfc:wood/barrel/oak", BarrelStation.TYPE),
                Map.entry("tfc:wood/barrel/kapok", BarrelStation.TYPE),
                Map.entry("tfc:firepit", FireStations.FIREPIT),
                Map.entry("tfc:grill", FireStations.GRILL),
                Map.entry("tfc:pot", FireStations.POT),
                Map.entry("tfc:charcoal_forge", MetalStations.CHARCOAL_FORGE),
                Map.entry("tfc:crucible", MetalStations.CRUCIBLE),
                Map.entry("tfc:ceramic/large_vessel", StorageStations.LARGE_VESSEL),
                Map.entry("tfc:ceramic/large_vessel/red", StorageStations.LARGE_VESSEL),
                Map.entry("tfc:powderkeg", StorageStations.POWDERKEG),
                Map.entry("tfc:nest_box", StorageStations.NEST_BOX),
                Map.entry("tfc:wood/sluice/oak", WaterStations.SLUICE),
                Map.entry("tfc:blast_furnace", FurnaceStations.BLAST_FURNACE));
        List<String> wrong = new ArrayList<>();
        expected.forEach((id, type) -> {
            var found = Diegesis.stationFor(block(id).defaultBlockState());
            if (found.isEmpty() || found.get() != type) {
                wrong.add(id + " -> " + found.map(StationType::id).map(Object::toString).orElse("none"));
            }
        });
        check(h, wrong.isEmpty(), "Wrong or missing stations: " + wrong);
        // The mold table has no screen in TFC, and no station here: TFC's own use of it stays.
        check(h, Diegesis.stationFor(block("tfc:mold_table").defaultBlockState()).isEmpty(), "the mold table still has a station");
        h.succeed();
    }

    // ---------- quern ----------

    @GameTest(template = T)
    public static void quernFullTurnGrindsWithTfcRecipeAndWear(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, TFCBlocks.QUERN.get().defaultBlockState());
        QuernBlockEntity quern = (QuernBlockEntity) h.getLevel().getBlockEntity(pos);
        dev.travelboy.handson_tfc.station.Inv.of(quern).setStackInSlot(QuernBlockEntity.SLOT_HANDSTONE, stack("tfc:handstone", 1));
        quern.setAndUpdateSlots(QuernBlockEntity.SLOT_HANDSTONE);
        ServerPlayer player = player(h, pos);
        FakeStation station = FakeStation.block(QuernStation.TYPE, h.getLevel(), pos, player);
        check(h, station.place(QuernStation.INPUT, 0, stack("tfc:food/wheat_grain", 4)), "grain refused on the stone");
        check(h, !station.place(QuernStation.OUTPUT, 0, stack("tfc:food/wheat_grain", 1)), "output slot took an item");
        for (int i = 0; i < 5; i++) {
            station.action(QuernStation.ACTION_TURN, data(QuernStation.DEGREES, 60.0F));
        }
        check(h, dev.travelboy.handson_tfc.station.Inv.of(quern).getStackInSlot(QuernBlockEntity.SLOT_OUTPUT).isEmpty(), "ground before a full turn");
        station.action(QuernStation.ACTION_TURN, data(QuernStation.DEGREES, 60.0F));
        // A hand that turns too fast counts as the most one action may turn.
        station.action(QuernStation.ACTION_TURN, data(QuernStation.DEGREES, 9999.0F));
        h.runAfterDelay(3, () -> {
            ItemStack flour = dev.travelboy.handson_tfc.station.Inv.of(quern).getStackInSlot(QuernBlockEntity.SLOT_OUTPUT);
            check(h, flour.is(item("tfc:food/wheat_flour")) && flour.getCount() == 1, "expected 1 wheat flour, got " + flour);
            check(h, dev.travelboy.handson_tfc.station.Inv.of(quern).getStackInSlot(QuernBlockEntity.SLOT_INPUT).getCount() == 3, "grain not used once");
            check(h, dev.travelboy.handson_tfc.station.Inv.of(quern).getStackInSlot(QuernBlockEntity.SLOT_HANDSTONE).getDamageValue() == 1, "handstone not worn");
            h.succeed();
        });
    }

    @GameTest(template = T)
    public static void quernOpensOnlyByHandWithAHandstone(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, TFCBlocks.QUERN.get().defaultBlockState());
        ServerPlayer player = player(h, pos);
        check(h, !opens(QuernStation.TYPE, player, pos), "opened without a handstone (TFC must place it)");
        QuernBlockEntity quern = (QuernBlockEntity) h.getLevel().getBlockEntity(pos);
        dev.travelboy.handson_tfc.station.Inv.of(quern).setStackInSlot(QuernBlockEntity.SLOT_HANDSTONE, stack("tfc:handstone", 1));
        check(h, opens(QuernStation.TYPE, player, pos), "did not open with a handstone and an empty hand");
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:metal/propick/copper", 1));
        check(h, !opens(QuernStation.TYPE, player, pos), "a prospector's pick opened the station");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setShiftKeyDown(true);
        check(h, !opens(QuernStation.TYPE, player, pos), "sneaking opened the station");
        h.succeed();
    }

    // ---------- anvil ----------

    /** TFC's work, its target and its rules: the shortest blows that finish the plan, as a player reads them off the scale. */
    @GameTest(template = T, timeoutTicks = 200)
    public static void anvilForgesACopperSheetBlowByBlow(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, block("tfc:metal/anvil/copper").defaultBlockState());
        ServerPlayer player = player(h, pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:metal/hammer/copper", 1));
        check(h, opens(AnvilStation.TYPE, player, pos), "anvil did not open with a hammer in hand");
        FakeStation station = FakeStation.block(AnvilStation.TYPE, h.getLevel(), pos, player);
        ItemStack piece = stack("tfc:metal/double_ingot/copper", 1);
        HeatCapability.setTemperature(piece, 1000);
        check(h, station.place(AnvilStation.MAIN, 0, piece), "piece refused on the anvil");
        station.action(AnvilStation.ACTION_PLAN, data(AnvilStation.RECIPE, "tfc:anvil/copper_sheet"));
        ItemStack onAnvil = station.item(AnvilStation.MAIN, 0);
        Forging forging = ForgingCapability.get(onAnvil);
        AnvilRecipe recipe = TfcForging.recipe(forging, h.getLevel());
        check(h, recipe != null, "the plan from the book was not set");
        List<ForgeStep> blows = ForgePlanner.plan(TfcForging.work(forging), TfcForging.target(forging), List.of(recipe.getRules()), TfcForging.lastSteps(forging));
        check(h, blows != null && !blows.isEmpty(), "no way to finish the plan");
        check(h, "forge".equals(station.state.data().getString(AnvilStation.MODE)), "the station does not ask for a blow");
        // The player only hammers: every well struck blow is TFC's next step toward the plan.
        for (int i = 0; i < blows.size(); i++) {
            HeatCapability.setTemperature(station.item(AnvilStation.MAIN, 0), 1000);
            station.action(AnvilStation.ACTION_BLOW, score(1.0F));
        }
        ItemStack result = station.item(AnvilStation.MAIN, 0);
        check(h, result.is(item("tfc:metal/sheet/copper")), "expected a copper sheet after " + blows + ", got " + result);
        check(h, player.getMainHandItem().getDamageValue() > 0, "hammer not worn");
        check(h, station.effects.contains(AnvilStation.EFFECT_BLOW), "no blow effect for the players around");
        h.succeed();
    }

    @GameTest(template = T, timeoutTicks = 200)
    public static void anvilBonusFollowsTheHammering(GameTestHelper h) {
        int held = AnvilStation.heldPerfectGrants();
        int granted = AnvilStation.perfectGrants();
        check(h, forgeHead(h, 4, 1.0F, player(h, h.absolutePos(new BlockPos(4, 2, 4)))) == ForgingBonus.PERFECTLY_FORGED,
                "well struck blows did not give a perfect head");
        // TFC's "Perfectly Forged" (from its step count, always perfect here) is held back; the hammering grants it instead.
        check(h, AnvilStation.heldPerfectGrants() == held + 1, "TFC's Perfectly Forged grant was not held back");
        check(h, AnvilStation.perfectGrants() == granted + 1, "a perfect head did not grant Perfectly Forged");
        check(h, forgeHead(h, 8, 0.2F, player(h, h.absolutePos(new BlockPos(8, 2, 4)))) == ForgingBonus.NONE,
                "poorly struck blows gave a bonus");
        check(h, AnvilStation.heldPerfectGrants() == held + 2, "TFC's Perfectly Forged grant was not held back");
        check(h, AnvilStation.perfectGrants() == granted + 1, "a poorly hammered head granted Perfectly Forged");
        h.succeed();
    }

    /** A copper pickaxe head forged with every blow scored {@code score}; its forging bonus (tools take one, sheets do not). */
    private static ForgingBonus forgeHead(GameTestHelper h, int x, float score, ServerPlayer player) {
        BlockPos pos = put(h, x, 4, block("tfc:metal/anvil/copper").defaultBlockState());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:metal/hammer/copper", 1));
        FakeStation station = FakeStation.block(AnvilStation.TYPE, h.getLevel(), pos, player);
        ItemStack piece = stack("tfc:metal/ingot/copper", 1);
        HeatCapability.setTemperature(piece, 1000);
        check(h, station.place(AnvilStation.MAIN, 0, piece), "piece refused on the anvil");
        station.action(AnvilStation.ACTION_PLAN, data(AnvilStation.RECIPE, "tfc:anvil/copper_pickaxe_head"));
        for (int i = 0; i < 40 && !station.item(AnvilStation.MAIN, 0).is(item("tfc:metal/pickaxe_head/copper")); i++) {
            HeatCapability.setTemperature(station.item(AnvilStation.MAIN, 0), 1000);
            station.action(AnvilStation.ACTION_BLOW, score(score));
        }
        ItemStack result = station.item(AnvilStation.MAIN, 0);
        check(h, result.is(item("tfc:metal/pickaxe_head/copper")), "blows did not finish the head, got " + result);
        return ForgingBonus.get(result);
    }

    private static CompoundTag score(float score) {
        CompoundTag tag = new CompoundTag();
        tag.putFloat(AnvilStation.SCORE, score);
        return tag;
    }

    @GameTest(template = T)
    public static void anvilWeldsTwoIngotsWithFlux(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, block("tfc:metal/anvil/copper").defaultBlockState());
        ServerPlayer player = player(h, pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:metal/hammer/copper", 1));
        FakeStation station = FakeStation.block(AnvilStation.TYPE, h.getLevel(), pos, player);
        ItemStack first = stack("tfc:metal/ingot/copper", 1);
        ItemStack second = stack("tfc:metal/ingot/copper", 1);
        HeatCapability.setTemperature(first, 1000);
        HeatCapability.setTemperature(second, 1000);
        check(h, station.place(AnvilStation.MAIN, 0, first), "first ingot refused");
        check(h, station.place(AnvilStation.SECOND, 0, second), "second ingot refused");
        check(h, station.place(AnvilStation.FLUX, 0, stack("tfc:powder/flux", 2)), "flux refused");
        check(h, !station.place(AnvilStation.HAMMER, 0, stack("minecraft:stick", 1)), "a stick went into the hammer slot");
        check(h, "weld".equals(station.state.data().getString(AnvilStation.MODE)), "the station does not ask for a weld");
        station.action(AnvilStation.ACTION_BLOW, score(1.0F));
        check(h, station.item(AnvilStation.MAIN, 0).is(item("tfc:metal/ingot/copper")), "welded after one blow (it takes two)");
        station.action(AnvilStation.ACTION_BLOW, score(1.0F));
        check(h, station.item(AnvilStation.MAIN, 0).is(item("tfc:metal/double_ingot/copper")), "no double ingot: " + station.item(AnvilStation.MAIN, 0));
        check(h, station.item(AnvilStation.SECOND, 0).isEmpty(), "second ingot left");
        check(h, station.item(AnvilStation.FLUX, 0).getCount() == 1, "flux not used");
        h.succeed();
    }

    @GameTest(template = T)
    public static void anvilWaitsForThePlayersPlan(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, block("tfc:metal/anvil/copper").defaultBlockState());
        ServerPlayer player = player(h, pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:metal/hammer/copper", 1));
        FakeStation station = FakeStation.block(AnvilStation.TYPE, h.getLevel(), pos, player);
        ItemStack piece = stack("tfc:metal/double_ingot/copper", 1);
        HeatCapability.setTemperature(piece, 1000);
        check(h, station.place(AnvilStation.MAIN, 0, piece), "piece refused on the anvil");
        // A double ingot has one plan, the sheet, which TFC would pick by itself.
        check(h, TfcForging.recipe(ForgingCapability.get(station.item(AnvilStation.MAIN, 0)), h.getLevel()) == null, "a plan was picked before the player chose one");
        station.action(AnvilStation.ACTION_PLAN, data(AnvilStation.RECIPE, "tfc:anvil/copper_sheet"));
        check(h, TfcForging.recipe(ForgingCapability.get(station.item(AnvilStation.MAIN, 0)), h.getLevel()) != null, "the player's plan was not taken");
        check(h, station.place(AnvilStation.FLUX, 0, stack("tfc:powder/flux", 1)), "flux refused");
        check(h, TfcForging.recipe(ForgingCapability.get(station.item(AnvilStation.MAIN, 0)), h.getLevel()) != null, "the player's plan was dropped when flux went on");
        h.succeed();
    }

    // ---------- knapping ----------

    @GameTest(template = T)
    public static void knappingMakesAKnifeHeadFromRocks(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(4, 2, 4));
        ServerPlayer player = player(h, pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:rock/loose/granite", 2));
        check(h, KnappingStation.TYPE.heldOpenCondition().test(player, InteractionHand.MAIN_HAND, player.getMainHandItem()), "two rocks did not open knapping");
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:rock/loose/granite", 1));
        check(h, !KnappingStation.TYPE.heldOpenCondition().test(player, InteractionHand.MAIN_HAND, player.getMainHandItem()), "one rock opened knapping (TFC needs two)");
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:rock/loose/granite", 2));
        FakeStation station = FakeStation.held(KnappingStation.TYPE, h.getLevel(), player, InteractionHand.MAIN_HAND);
        // TFC's stone knife: keep the two left columns, nick the top right corner of them.
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                boolean keep = x < 2 && !(x == 1 && y == 0);
                if (!keep) {
                    station.action(KnappingStation.ACTION_KNOCK, data(KnappingStation.INDEX, x + 5 * y));
                }
            }
        }
        ItemStack result = station.state.getOutput(KnappingStation.RESULT);
        check(h, result.is(item("tfc:stone/knife_head/igneous_intrusive")), "expected a knife head, got " + result);
        ItemStack taken = station.take(KnappingStation.RESULT);
        // The head comes onto the cursor where it was clicked (the client puts it away from there), and the result spot is empty.
        check(h, taken.is(item("tfc:stone/knife_head/igneous_intrusive")), "took " + taken + " instead of the knife head");
        check(h, station.state.getOutput(KnappingStation.RESULT).isEmpty(), "the taken head is still on the result spot");
        check(h, player.getMainHandItem().getCount() == 1, "TFC uses one rock per piece, hand has " + player.getMainHandItem());
        check(h, station.effects.contains(KnappingStation.EFFECT_KNOCK), "no knock effect");
        station.close();
        h.succeed();
    }

    // ---------- barrel and storage ----------

    @GameTest(template = T, timeoutTicks = 100)
    public static void barrelFillsFromABucketAndSeals(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, block("tfc:wood/barrel/oak").defaultBlockState());
        ServerPlayer player = player(h, pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        check(h, opens(BarrelStation.TYPE, player, pos), "the barrel did not open with an empty hand");
        for (String container : List.of("minecraft:water_bucket", "minecraft:bucket", "tfc:wooden_bucket", "tfc:ceramic/jug")) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack(container, 1));
            check(h, !opens(BarrelStation.TYPE, player, pos), "the barrel opened for " + container + " (TFC fills or empties it)");
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        FakeStation station = FakeStation.block(BarrelStation.TYPE, h.getLevel(), pos, player);
        ItemStack water = stack("minecraft:water_bucket", 1);
        check(h, station.place(BarrelStation.FLUID_IN, 0, water), "a water bucket was refused on the bung");
        check(h, station.place(BarrelStation.ITEM, 0, stack("tfc:food/beef", 2)), "beef refused in the barrel");
        h.runAfterDelay(30, () -> {
            check(h, station.item(BarrelStation.FLUID_OUT, 0).is(Items.BUCKET), "the empty bucket did not come back: " + station.item(BarrelStation.FLUID_OUT, 0));
            station.action(BarrelStation.ACTION_SEAL, new CompoundTag());
            check(h, BarrelStation.sealed(h.getLevel().getBlockState(pos)), "the lid did not seal the barrel");
            check(h, !station.place(BarrelStation.ITEM, 0, stack("tfc:food/beef", 1)), "an item went into a sealed barrel");
            station.action(BarrelStation.ACTION_SEAL, new CompoundTag());
            check(h, !BarrelStation.sealed(h.getLevel().getBlockState(pos)), "the barrel did not open");
            h.succeed();
        });
    }

    @GameTest(template = T)
    public static void vesselAndKegSealWithTheirLids(GameTestHelper h) {
        for (StationType type : List.of(StorageStations.LARGE_VESSEL, StorageStations.POWDERKEG)) {
            String id = type == StorageStations.LARGE_VESSEL ? "tfc:ceramic/large_vessel" : "tfc:powderkeg";
            BlockPos pos = put(h, type == StorageStations.LARGE_VESSEL ? 3 : 8, 4, block(id).defaultBlockState());
            ServerPlayer player = player(h, pos);
            FakeStation station = FakeStation.block(type, h.getLevel(), pos, player);
            ItemStack inside = type == StorageStations.POWDERKEG ? stack("minecraft:gunpowder", 4) : stack("tfc:food/beef", 1);
            check(h, station.place(StorageStations.ITEMS, 0, inside), id + " refused " + inside);
            station.action(StorageStations.ACTION_SEAL, new CompoundTag());
            check(h, BarrelStation.sealed(h.getLevel().getBlockState(pos)), id + " did not seal");
            check(h, !station.place(StorageStations.ITEMS, 1, inside.copy()), id + " took an item while sealed");
            station.action(StorageStations.ACTION_SEAL, new CompoundTag());
            check(h, !BarrelStation.sealed(h.getLevel().getBlockState(pos)), id + " did not open");
        }
        h.succeed();
    }

    @GameTest(template = T)
    public static void storageBlocksKeepWhatIsLaidIn(GameTestHelper h) {
        record Case(StationType type, String block, String group, String good, String bad) {
        }
        List<Case> cases = List.of(
                new Case(StorageStations.NEST_BOX, "tfc:nest_box", StorageStations.ITEMS, "minecraft:egg", null),
                new Case(FurnaceStations.BLAST_FURNACE, "tfc:blast_furnace", FurnaceStations.TUYERE, "tfc:metal/tuyere/copper", "minecraft:dirt"),
                new Case(WaterStations.SLUICE, "tfc:wood/sluice/oak", WaterStations.SOIL, "tfc:deposit/native_copper/granite", "minecraft:dirt"));
        int x = 1;
        for (Case c : cases) {
            BlockPos pos = put(h, x, 4, block(c.block()).defaultBlockState());
            x += 2;
            ServerPlayer player = player(h, pos);
            FakeStation station = FakeStation.block(c.type(), h.getLevel(), pos, player);
            check(h, station.place(c.group(), 0, stack(c.good(), 1)), c.block() + " refused " + c.good());
            check(h, ItemStack.isSameItem(station.item(c.group(), 0), stack(c.good(), 1)), c.block() + " did not keep " + c.good());
            var be = (net.dries007.tfc.common.blockentities.InventoryBlockEntity<?>) h.getLevel().getBlockEntity(pos);
            boolean inTfc = false;
            for (int i = 0; i < dev.travelboy.handson_tfc.station.Inv.of(be).getSlots(); i++) {
                inTfc |= dev.travelboy.handson_tfc.station.Inv.of(be).getStackInSlot(i).is(item(c.good()));
            }
            check(h, inTfc, c.block() + ": the item is not in TFC's own inventory");
            if (c.bad() != null) {
                check(h, !station.place(c.group(), c.type() == FurnaceStations.BLAST_FURNACE ? 0 : 1, stack(c.bad(), 1)), c.block() + " took " + c.bad());
            }
        }
        h.succeed();
    }

    // ---------- fire ----------

    @GameTest(template = T, timeoutTicks = 40)
    public static void fireStationsTakeFuelAndFoodAndLeaveToolsToTfc(GameTestHelper h) {
        BlockPos firepit = put(h, 3, 4, TFCBlocks.FIREPIT.get().defaultBlockState());
        BlockPos grill = put(h, 6, 4, TFCBlocks.GRILL.get().defaultBlockState());
        BlockPos pot = put(h, 9, 4, TFCBlocks.POT.get().defaultBlockState());
        ServerPlayer player = player(h, firepit);
        for (var pair : List.of(Map.entry(FireStations.FIREPIT, firepit), Map.entry(FireStations.GRILL, grill), Map.entry(FireStations.POT, pot))) {
            StationType type = pair.getKey();
            BlockPos pos = pair.getValue();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            check(h, opens(type, player, pos), type.id() + " did not open with an empty hand");
            player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:wood/log/oak", 1));
            check(h, opens(type, player, pos), type.id() + " did not open with a log in hand");
            player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:firestarter", 1));
            check(h, opens(type, player, pos), type.id() + " did not open with a firestarter (TFC only opens its screen)");
            player.setShiftKeyDown(true);
            check(h, !opens(type, player, pos), type.id() + " opened for Shift and a firestarter (TFC lights the fire)");
            player.setShiftKeyDown(false);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack("minecraft:water_bucket", 1));
            check(h, !opens(type, player, pos), type.id() + " opened for a bucket (TFC fills the pot)");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            FakeStation station = FakeStation.block(type, h.getLevel(), pos, player);
            check(h, station.place(FireStations.FUEL, 0, stack("tfc:wood/log/oak", 1)), type.id() + " refused a log");
            check(h, !station.place(FireStations.FUEL, 0, stack("minecraft:dirt", 1)), type.id() + " took dirt as fuel");
            check(h, station.place(FireStations.INPUT, 0, stack("tfc:food/beef", 1)), type.id() + " refused beef");
            check(h, !station.place(FireStations.INPUT, 1 % (type == FireStations.FIREPIT ? 1 : 5), stack("tfc:wood/log/oak", 1)), type.id() + " took a log as food");
        }
        FakeStation firepitStation = FakeStation.block(FireStations.FIREPIT, h.getLevel(), firepit, player);
        check(h, !firepitStation.place(FireStations.OUTPUT, 0, stack("tfc:food/beef", 1)), "the firepit's output took an item");
        h.succeed();
    }

    // ---------- forge and crucible ----------

    @GameTest(template = T, timeoutTicks = 60)
    public static void forgeBellowsHandlePushesTfcBellows(GameTestHelper h) {
        BlockPos forge = put(h, 4, 4, TFCBlocks.CHARCOAL_FORGE.get().defaultBlockState());
        // TFC 3 forges take air only from a bellows one up beside them (the forge sunk in the floor).
        BlockPos bellowsPos = h.absolutePos(new BlockPos(5, 3, 4));
        h.setBlock(5, 3, 4, TFCBlocks.BELLOWS.get().defaultBlockState().setValue(BellowsBlock.FACING, Direction.WEST));
        ServerPlayer player = player(h, forge);
        FakeStation station = FakeStation.block(MetalStations.CHARCOAL_FORGE, h.getLevel(), forge, player);
        for (int i = 0; i < 5; i++) {
            check(h, station.place(MetalStations.FUEL, i, stack("minecraft:charcoal", 1)), "charcoal refused in the bed");
        }
        check(h, station.place(MetalStations.INPUT, 0, stack("tfc:metal/ingot/copper", 1)), "ingot refused in the coals");
        CharcoalForgeBlockEntity be = (CharcoalForgeBlockEntity) h.getLevel().getBlockEntity(forge);
        int airBefore = be.getAirTicks();
        station.action(MetalStations.ACTION_PUMP, new CompoundTag());
        h.runAfterDelay(5, () -> {
            check(h, be.getAirTicks() > airBefore, "the bellows blew no air into the forge (" + airBefore + " -> " + be.getAirTicks() + ")");
            h.succeed();
        });
    }

    @GameTest(template = T, timeoutTicks = 1200)
    public static void crucibleTakesWhatMeltsAndAMold(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, TFCBlocks.CRUCIBLE.get().defaultBlockState());
        ServerPlayer player = player(h, pos);
        FakeStation station = FakeStation.block(MetalStations.CRUCIBLE, h.getLevel(), pos, player);
        // TFC's calendar stands still on a test server with no player online, and item heat follows it: the ingot goes in at its
        // melting heat, as it would from a forge, and the crucible is kept hot.
        ItemStack copper = stack("tfc:metal/ingot/copper", 1);
        HeatCapability.setTemperature(copper, 1200);
        check(h, station.place(MetalStations.INPUT, 0, copper), "copper refused in the crucible");
        CrucibleBlockEntity crucible = (CrucibleBlockEntity) h.getLevel().getBlockEntity(pos);
        h.onEachTick(() -> crucible.getCapability(net.dries007.tfc.common.capabilities.heat.HeatCapability.BLOCK_CAPABILITY).ifPresent(heat -> heat.setTemperature(1300)));
        h.succeedWhen(() -> {
            // TFC's own heating takes the copper the station laid in (TFC melts it into its alloy).
            ItemStack in = dev.travelboy.handson_tfc.station.Inv.of(crucible).getStackInSlot(0);
            if (!in.isEmpty()) {
                h.fail("TFC has not taken the copper yet: " + in);
            }
            if (station.item(MetalStations.OUTPUT, 0).isEmpty()) {
                check(h, station.place(MetalStations.OUTPUT, 0, stack("tfc:ceramic/ingot_mold", 1)), "a mold was refused on the pouring spot");
                check(h, !station.place(MetalStations.OUTPUT, 0, stack("minecraft:dirt", 1)), "dirt went on the pouring spot");
            }
            check(h, dev.travelboy.handson_tfc.station.Inv.of(crucible).getStackInSlot(CrucibleBlockEntity.SLOT_OUTPUT).is(item("tfc:ceramic/ingot_mold")), "the mold is not in TFC's output slot");
        });
    }

    // ---------- crafts ----------

    @GameTest(template = T)
    public static void saladIsTossedInTheBowlInHand(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(4, 2, 4));
        ServerPlayer player = player(h, pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("minecraft:bowl", 2));
        FakeStation station = FakeStation.held(SaladStation.TYPE, h.getLevel(), player, InteractionHand.MAIN_HAND);
        check(h, player.getMainHandItem().is(Items.BOWL) && player.getMainHandItem().getCount() == 2, "the bowls left the hand");
        check(h, station.place(SaladStation.INPUT, 0, stack("tfc:food/cabbage", 2)), "cabbage refused");
        check(h, !station.place(SaladStation.INPUT, 1, stack("minecraft:dirt", 1)), "dirt went into a salad");
        ItemStack salad = station.take(SaladStation.RESULT);
        check(h, salad.getCount() == 2 && BuiltInRegistries.ITEM.getKey(salad.getItem()).getPath().contains("salad"), "expected 2 salads, got " + salad);
        check(h, player.getMainHandItem().isEmpty(), "the bowls were not used: " + player.getMainHandItem());
        station.close();
        check(h, player.getInventory().countItem(item("tfc:food/cabbage")) == 0, "cabbage came back although it was eaten up");
        h.succeed();
    }

    @GameTest(template = T)
    public static void panSwirledInWaterPansOut(GameTestHelper h) {
        h.setBlock(4, 1, 4, Blocks.STONE);
        h.setBlock(4, 2, 4, Blocks.WATER);
        BlockPos water = h.absolutePos(new BlockPos(4, 2, 4));
        ServerPlayer player = fakePlayer(h);
        player.getInventory().clearContent();
        player.moveTo(water.getX() + 0.5, water.getY(), water.getZ() + 0.5);
        ItemStack pan = stack("tfc:pan/filled", 1);
        // TFC 3's filled pan keeps the deposit's block state in its tag
        pan.getOrCreateTag().put("state", net.minecraft.nbt.NbtUtils.writeBlockState(block("tfc:deposit/native_copper/granite").defaultBlockState()));
        player.setItemInHand(InteractionHand.MAIN_HAND, pan);
        check(h, WaterStations.PAN.heldOpenCondition().test(player, InteractionHand.MAIN_HAND, pan), "the pan did not open in water");
        FakeStation station = FakeStation.held(WaterStations.PAN, h.getLevel(), player, InteractionHand.MAIN_HAND);
        for (int i = 0; i < WaterStations.SWIRLS * 6; i++) {
            station.action(WaterStations.ACTION_SWIRL, data(WaterStations.DEGREES, 60.0F));
        }
        check(h, player.getMainHandItem().is(item("tfc:pan/empty")), "the pan is not empty after the swirls: " + player.getMainHandItem());
        h.succeed();
    }

    // ---------- switches ----------

    /** Every station's switch, off, gives the block back to TFC; on again, the station opens. */
    @GameTest(template = T)
    public static void configSwitchOffKeepsTfcsGui(GameTestHelper h) {
        BlockPos quern = put(h, 2, 4, TFCBlocks.QUERN.get().defaultBlockState());
        dev.travelboy.handson_tfc.station.Inv.of((QuernBlockEntity) h.getLevel().getBlockEntity(quern)).setStackInSlot(QuernBlockEntity.SLOT_HANDSTONE, stack("tfc:handstone", 1));
        BlockPos anvil = put(h, 4, 4, block("tfc:metal/anvil/copper").defaultBlockState());
        BlockPos barrel = put(h, 6, 4, block("tfc:wood/barrel/oak").defaultBlockState());
        BlockPos firepit = put(h, 8, 4, TFCBlocks.FIREPIT.get().defaultBlockState());
        BlockPos grill = put(h, 10, 4, block("tfc:grill").defaultBlockState());
        BlockPos nest = put(h, 12, 4, block("tfc:nest_box").defaultBlockState());
        ServerPlayer player = player(h, anvil);
        Map<String, Map.Entry<StationType, BlockPos>> blocks = Map.of(
                "quern", Map.entry(QuernStation.TYPE, quern), "anvil", Map.entry(AnvilStation.TYPE, anvil),
                "barrel", Map.entry(BarrelStation.TYPE, barrel), "firepit", Map.entry(FireStations.FIREPIT, firepit),
                "grill", Map.entry(FireStations.GRILL, grill), "nest_box", Map.entry(StorageStations.NEST_BOX, nest));
        List<String> wrong = new ArrayList<>();
        blocks.forEach((name, entry) -> {
            ForgeConfigSpec.BooleanValue value = switchOf(name);
            if (!opens(entry.getKey(), player, entry.getValue())) {
                wrong.add(name + " closed while on");
            }
            value.set(false);
            if (opens(entry.getKey(), player, entry.getValue())) {
                wrong.add(name + " opened while off");
            }
            value.set(true);
        });
        // Held stations follow their switches too.
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:rock/loose/granite", 2));
        switchOf("knapping").set(false);
        if (KnappingStation.TYPE.heldOpenCondition().test(player, InteractionHand.MAIN_HAND, player.getMainHandItem())) {
            wrong.add("knapping opened while off");
        }
        switchOf("knapping").set(true);
        check(h, wrong.isEmpty(), String.join(", ", wrong));
        h.succeed();
    }

    /** Leaving a station gives every untaken item back, as TFC's screens do. */
    @GameTest(template = T)
    public static void leavingGivesItemsBack(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, block("tfc:grill").defaultBlockState());
        ServerPlayer player = player(h, pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("minecraft:bowl", 1));
        FakeStation salad = FakeStation.held(SaladStation.TYPE, h.getLevel(), player, InteractionHand.MAIN_HAND);
        salad.place(SaladStation.INPUT, 0, stack("tfc:food/cabbage", 2));
        salad.close();
        check(h, player.getInventory().countItem(item("tfc:food/cabbage")) == 2, "cabbage lost on leaving");
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:rock/loose/granite", 2));
        FakeStation knapping = FakeStation.held(KnappingStation.TYPE, h.getLevel(), player, InteractionHand.MAIN_HAND);
        for (int i = 0; i < 25; i++) {
            if (i % 5 >= 2 && i != 1) {
                knapping.action(KnappingStation.ACTION_KNOCK, data(KnappingStation.INDEX, i));
            }
        }
        knapping.action(KnappingStation.ACTION_KNOCK, data(KnappingStation.INDEX, 1));
        knapping.close();
        check(h, player.getInventory().countItem(item("tfc:stone/knife_head/igneous_intrusive")) == 1, "the knapped head was lost on leaving");
        h.succeed();
    }
}
