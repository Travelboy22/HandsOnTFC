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
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.station.StationType;
import net.dries007.tfc.common.blockentities.BellowsBlockEntity;
import net.dries007.tfc.common.blockentities.CharcoalForgeBlockEntity;
import net.dries007.tfc.common.blockentities.CrucibleBlockEntity;
import net.dries007.tfc.common.blockentities.LoomBlockEntity;
import net.dries007.tfc.common.blockentities.QuernBlockEntity;
import net.dries007.tfc.common.blockentities.ScrapingBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.devices.BellowsBlock;
import net.dries007.tfc.common.component.forge.ForgeRule;
import net.dries007.tfc.common.component.forge.ForgeStep;
import net.dries007.tfc.common.component.forge.Forging;
import net.dries007.tfc.common.component.forge.ForgingCapability;
import net.dries007.tfc.common.component.heat.HeatCapability;
import net.dries007.tfc.common.container.SewingTableContainer;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.dries007.tfc.common.recipes.SewingRecipe;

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
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    private static ItemStack stack(String id, int count) {
        return new ItemStack(item(id), count);
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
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
        var player = net.neoforged.neoforge.common.util.FakePlayerFactory.get(h.getLevel(),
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
    private static ModConfigSpec.BooleanValue switchOf(String station) {
        return (ModConfigSpec.BooleanValue) HandsOnConfig.SPEC.getValues().get(List.of("stations", station));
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
                Map.entry("tfc:stove", FireStations.FIREPIT),
                Map.entry("tfc:grill", FireStations.GRILL),
                Map.entry("tfc:pot", FireStations.POT),
                Map.entry("tfc:stove_pot", FireStations.POT),
                Map.entry("tfc:charcoal_forge", MetalStations.CHARCOAL_FORGE),
                Map.entry("tfc:crucible", MetalStations.CRUCIBLE),
                Map.entry("tfc:wood/loom/oak", CraftStations.LOOM),
                Map.entry("tfc:wood/loom/acacia", CraftStations.LOOM),
                Map.entry("tfc:scraping", CraftStations.SCRAPING),
                Map.entry("tfc:ceramic/large_vessel", StorageStations.LARGE_VESSEL),
                Map.entry("tfc:ceramic/large_vessel/red", StorageStations.LARGE_VESSEL),
                Map.entry("tfc:powderkeg", StorageStations.POWDERKEG),
                Map.entry("tfc:nest_box", StorageStations.NEST_BOX),
                Map.entry("tfc:wood/crate/oak", StorageStations.CRATE),
                Map.entry("tfc:wood/sewing_table/oak", SewingStation.TYPE),
                Map.entry("tfc:wood/scribing_table/spruce", ScribingStation.TYPE),
                Map.entry("tfc:wood/sluice/oak", WaterStations.SLUICE),
                Map.entry("tfc:blast_furnace", FurnaceStations.BLAST_FURNACE),
                Map.entry("tfc:firebox", FurnaceStations.FIREBOX),
                Map.entry("tfc:log_pile", FurnaceStations.LOG_PILE),
                Map.entry("tfc:mold_table", FurnaceStations.MOLD_TABLE));
        List<String> wrong = new ArrayList<>();
        expected.forEach((id, type) -> {
            var found = Diegesis.stationFor(block(id).defaultBlockState());
            if (found.isEmpty() || found.get() != type) {
                wrong.add(id + " -> " + found.map(StationType::id).map(Object::toString).orElse("none"));
            }
        });
        check(h, wrong.isEmpty(), "Wrong or missing stations: " + wrong);
        h.succeed();
    }

    // ---------- quern ----------

    @GameTest(template = T)
    public static void quernFullTurnGrindsWithTfcRecipeAndWear(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, TFCBlocks.QUERN.get().defaultBlockState());
        QuernBlockEntity quern = (QuernBlockEntity) h.getLevel().getBlockEntity(pos);
        quern.getInventory().setStackInSlot(QuernBlockEntity.SLOT_HANDSTONE, stack("tfc:handstone", 1));
        quern.setAndUpdateSlots(QuernBlockEntity.SLOT_HANDSTONE);
        ServerPlayer player = player(h, pos);
        FakeStation station = FakeStation.block(QuernStation.TYPE, h.getLevel(), pos, player);
        check(h, station.place(QuernStation.INPUT, 0, stack("tfc:food/wheat_grain", 4)), "grain refused on the stone");
        check(h, !station.place(QuernStation.OUTPUT, 0, stack("tfc:food/wheat_grain", 1)), "output slot took an item");
        for (int i = 0; i < 5; i++) {
            station.action(QuernStation.ACTION_TURN, data(QuernStation.DEGREES, 60.0F));
        }
        check(h, quern.getInventory().getStackInSlot(QuernBlockEntity.SLOT_OUTPUT).isEmpty(), "ground before a full turn");
        station.action(QuernStation.ACTION_TURN, data(QuernStation.DEGREES, 60.0F));
        // A hand that turns too fast counts as the most one action may turn.
        station.action(QuernStation.ACTION_TURN, data(QuernStation.DEGREES, 9999.0F));
        h.runAfterDelay(3, () -> {
            ItemStack flour = quern.getInventory().getStackInSlot(QuernBlockEntity.SLOT_OUTPUT);
            check(h, flour.is(item("tfc:food/wheat_flour")) && flour.getCount() == 1, "expected 1 wheat flour, got " + flour);
            check(h, quern.getInventory().getStackInSlot(QuernBlockEntity.SLOT_INPUT).getCount() == 3, "grain not used once");
            check(h, quern.getInventory().getStackInSlot(QuernBlockEntity.SLOT_HANDSTONE).getDamageValue() == 1, "handstone not worn");
            h.succeed();
        });
    }

    @GameTest(template = T)
    public static void quernOpensOnlyByHandWithAHandstone(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, TFCBlocks.QUERN.get().defaultBlockState());
        ServerPlayer player = player(h, pos);
        check(h, !opens(QuernStation.TYPE, player, pos), "opened without a handstone (TFC must place it)");
        QuernBlockEntity quern = (QuernBlockEntity) h.getLevel().getBlockEntity(pos);
        quern.getInventory().setStackInSlot(QuernBlockEntity.SLOT_HANDSTONE, stack("tfc:handstone", 1));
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
    private static List<ForgeStep> plan(int work, int target, List<ForgeRule> rules) {
        List<ForgeStep> best = null;
        for (ForgeStep third : ForgeStep.VALUES) {
            for (ForgeStep second : ForgeStep.VALUES) {
                for (ForgeStep last : ForgeStep.VALUES) {
                    if (!rules.stream().allMatch(rule -> rule.matches(last, second, third))) {
                        continue;
                    }
                    int before = target - third.step() - second.step() - last.step();
                    if (before < 0 || before >= ForgeStep.LIMIT || before + third.step() < 0 || before + third.step() + second.step() < 0) {
                        continue;
                    }
                    List<ForgeStep> path = path(work, before);
                    if (path != null) {
                        path.add(third);
                        path.add(second);
                        path.add(last);
                        if (best == null || path.size() < best.size()) {
                            best = path;
                        }
                    }
                }
            }
        }
        return best;
    }

    private static List<ForgeStep> path(int from, int to) {
        ForgeStep[] via = new ForgeStep[ForgeStep.LIMIT];
        int[] prev = new int[ForgeStep.LIMIT];
        boolean[] seen = new boolean[ForgeStep.LIMIT];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(from);
        seen[from] = true;
        while (!queue.isEmpty()) {
            int at = queue.poll();
            if (at == to) {
                List<ForgeStep> steps = new ArrayList<>();
                for (int p = to; p != from; p = prev[p]) {
                    steps.add(via[p]);
                }
                Collections.reverse(steps);
                return steps;
            }
            for (ForgeStep step : ForgeStep.VALUES) {
                int next = at + step.step();
                if (next >= 0 && next < ForgeStep.LIMIT && !seen[next]) {
                    seen[next] = true;
                    via[next] = step;
                    prev[next] = at;
                    queue.add(next);
                }
            }
        }
        return null;
    }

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
        station.action(AnvilStation.ACTION_PLAN, data(AnvilStation.RECIPE, "tfc:anvil/metal/sheet/copper"));
        ItemStack onAnvil = station.item(AnvilStation.MAIN, 0);
        Forging forging = ForgingCapability.get(onAnvil);
        AnvilRecipe recipe = forging.getRecipe();
        check(h, recipe != null, "the plan from the book was not set");
        List<ForgeStep> blows = plan(forging.work(), forging.target(), recipe.getRules());
        check(h, blows != null, "no way to finish the plan");
        for (ForgeStep step : blows) {
            HeatCapability.setTemperature(station.item(AnvilStation.MAIN, 0), 1000);
            station.action(AnvilStation.ACTION_STRIKE, data(AnvilStation.STEP, step.name().toLowerCase(Locale.ROOT)));
        }
        ItemStack result = station.item(AnvilStation.MAIN, 0);
        check(h, result.is(item("tfc:metal/sheet/copper")), "expected a copper sheet after " + blows + ", got " + result);
        check(h, player.getMainHandItem().getDamageValue() > 0, "hammer not worn");
        check(h, station.effects.contains(AnvilStation.EFFECT_BLOW), "no blow effect for the players around");
        h.succeed();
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
        station.action(AnvilStation.ACTION_WELD, new CompoundTag());
        check(h, station.item(AnvilStation.MAIN, 0).is(item("tfc:metal/double_ingot/copper")), "no double ingot: " + station.item(AnvilStation.MAIN, 0));
        check(h, station.item(AnvilStation.SECOND, 0).isEmpty(), "second ingot left");
        check(h, station.item(AnvilStation.FLUX, 0).getCount() == 1, "flux not used");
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
        check(h, taken.is(item("tfc:stone/knife_head/igneous_intrusive")), "took " + taken);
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
                new Case(StorageStations.CRATE, "tfc:wood/crate/oak", StorageStations.ITEMS, "minecraft:stick", null),
                new Case(StorageStations.NEST_BOX, "tfc:nest_box", StorageStations.ITEMS, "minecraft:egg", null),
                new Case(FurnaceStations.LOG_PILE, "tfc:log_pile", FurnaceStations.LOGS, "tfc:wood/log/oak", "minecraft:dirt"),
                new Case(FurnaceStations.MOLD_TABLE, "tfc:mold_table", FurnaceStations.MOLD, "tfc:ceramic/ingot_mold", "minecraft:dirt"),
                new Case(FurnaceStations.FIREBOX, "tfc:firebox", FurnaceStations.FUEL, "tfc:wood/log/oak", "minecraft:dirt"),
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
            for (int i = 0; i < be.getInventory().getSlots(); i++) {
                inTfc |= be.getInventory().getStackInSlot(i).is(item(c.good()));
            }
            check(h, inTfc, c.block() + ": the item is not in TFC's own inventory");
            if (c.bad() != null) {
                check(h, !station.place(c.group(), c.type() == FurnaceStations.MOLD_TABLE || c.type() == FurnaceStations.BLAST_FURNACE ? 0 : 1, stack(c.bad(), 1)), c.block() + " took " + c.bad());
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
            check(h, !opens(type, player, pos), type.id() + " opened for a firestarter (TFC lights the fire)");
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
        BlockPos bellowsPos = put(h, 5, 4, TFCBlocks.BELLOWS.get().defaultBlockState().setValue(BellowsBlock.FACING, Direction.WEST));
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
        h.onEachTick(() -> crucible.getInventory().setTemperature(1300));
        h.succeedWhen(() -> {
            // TFC's own heating takes the copper the station laid in (TFC melts it into its alloy).
            ItemStack in = crucible.getInventory().getStackInSlot(0);
            if (!in.isEmpty()) {
                h.fail("TFC has not taken the copper yet: " + in);
            }
            if (station.item(MetalStations.OUTPUT, 0).isEmpty()) {
                check(h, station.place(MetalStations.OUTPUT, 0, stack("tfc:ceramic/ingot_mold", 1)), "a mold was refused on the pouring spot");
                check(h, !station.place(MetalStations.OUTPUT, 0, stack("minecraft:dirt", 1)), "dirt went on the pouring spot");
            }
            check(h, crucible.getInventory().getStackInSlot(CrucibleBlockEntity.SLOT_OUTPUT).is(item("tfc:ceramic/ingot_mold")), "the mold is not in TFC's output slot");
        });
    }

    // ---------- crafts ----------

    @GameTest(template = T, timeoutTicks = 700)
    public static void loomWeavesWoolClothPassByPass(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, block("tfc:wood/loom/oak").defaultBlockState().setValue(net.dries007.tfc.common.blocks.wood.TFCLoomBlock.FACING, Direction.NORTH));
        ServerPlayer player = player(h, pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("minecraft:stick", 1));
        FakeStation station = FakeStation.block(CraftStations.LOOM, h.getLevel(), pos, player);
        LoomBlockEntity loom = (LoomBlockEntity) h.getLevel().getBlockEntity(pos);
        check(h, station.place(CraftStations.RECIPE, 0, stack("tfc:wool_yarn", 1)), "yarn refused on the beam");
        var sequence = h.startSequence().thenIdle(2)
                .thenExecute(() -> check(h, station.place(CraftStations.RECIPE, 0, stack("tfc:wool_yarn", 16)), "16 yarn refused on the beam"))
                .thenIdle(2);
        for (int i = 0; i < 16; i++) {
            sequence = sequence.thenExecute(() -> station.action(CraftStations.ACTION_WEAVE, new CompoundTag())).thenIdle(25);
        }
        sequence.thenExecute(() -> {
            ItemStack cloth = loom.getInventory().getStackInSlot(1);
            check(h, cloth.is(item("tfc:wool_cloth")), "expected wool cloth after 16 passes, got " + cloth + " (progress " + loom.getProgress() + ")");
            check(h, player.getMainHandItem().is(Items.STICK), "the hand was not given back after a pass");
        }).thenSucceed();
    }

    @GameTest(template = T)
    public static void knifeStrokesScrapeTheWholeHide(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, TFCBlocks.SCRAPING.get().defaultBlockState());
        ScrapingBlockEntity scraping = (ScrapingBlockEntity) h.getLevel().getBlockEntity(pos);
        scraping.getInventory().setStackInSlot(0, stack("tfc:medium_soaked_hide", 1));
        ServerPlayer player = player(h, pos);
        check(h, !opens(CraftStations.SCRAPING, player, pos), "opened without a knife");
        player.setItemInHand(InteractionHand.MAIN_HAND, stack("tfc:metal/knife/copper", 1));
        check(h, opens(CraftStations.SCRAPING, player, pos), "did not open with a knife");
        FakeStation station = FakeStation.block(CraftStations.SCRAPING, h.getLevel(), pos, player);
        for (int z = 0; z < 4; z++) {
            for (int x = 0; x < 4; x++) {
                CompoundTag at = new CompoundTag();
                at.putFloat(CraftStations.X, (x + 0.5F) / 4);
                at.putFloat(CraftStations.Z, (z + 0.5F) / 4);
                station.action(CraftStations.ACTION_SCRAPE, at);
            }
        }
        check(h, scraping.getInventory().getStackInSlot(0).is(item("tfc:medium_scraped_hide")), "hide not scraped: " + scraping.getInventory().getStackInSlot(0));
        check(h, player.getMainHandItem().getDamageValue() == 16, "knife wear " + player.getMainHandItem().getDamageValue() + ", expected 16");
        h.succeed();
    }

    @GameTest(template = T)
    public static void sewingTableSewsACreeperPattern(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, block("tfc:wood/sewing_table/oak").defaultBlockState());
        ServerPlayer player = player(h, pos);
        FakeStation station = FakeStation.block(SewingStation.TYPE, h.getLevel(), pos, player);
        RecipeHolder<?> holder = h.getLevel().getRecipeManager().byKey(ResourceLocation.parse("tfc:sewing/creeper_banner_pattern")).orElseThrow();
        SewingRecipe recipe = (SewingRecipe) holder.value();
        check(h, station.place(SewingStation.CLOTH, 0, stack("tfc:burlap_cloth", 4)), "burlap refused");
        check(h, station.place(SewingStation.CLOTH, 1, stack("tfc:wool_cloth", 2)), "wool refused");
        check(h, station.place(SewingStation.TOOL, 0, stack("tfc:bone_needle", 1)), "needle refused");
        check(h, station.place(SewingStation.YARN, 0, stack("minecraft:string", 4)), "string refused");
        check(h, !station.place(SewingStation.TOOL, 0, stack("minecraft:string", 1)), "string went into the needle slot");
        for (int i = 0; i < SewingTableContainer.MAX_SQUARES; i++) {
            int material = recipe.getSquare(i);
            if (material >= 0) {
                station.action(SewingStation.ACTION_BUTTON, data(SewingStation.BUTTON, material));
                station.action(SewingStation.ACTION_BUTTON, data(SewingStation.BUTTON, SewingTableContainer.PLACED_SLOTS_OFFSET + i));
            }
        }
        for (int i = 0; i < SewingTableContainer.MAX_STITCHES; i++) {
            if (recipe.getStitch(i)) {
                CompoundTag stitch = new CompoundTag();
                stitch.putInt(SewingStation.BUTTON, SewingTableContainer.PLACE_STITCH_ID);
                stitch.putInt(SewingStation.STITCH, i);
                stitch.putInt(SewingStation.STITCH_TYPE, 1);
                station.action(SewingStation.ACTION_BUTTON, stitch);
            }
        }
        ItemStack result = station.take(SewingStation.RESULT);
        check(h, result.is(Items.CREEPER_BANNER_PATTERN), "expected the creeper pattern, got " + result);
        check(h, station.item(SewingStation.CLOTH, 0).getCount() < 4, "burlap was not used");
        station.close();
        h.succeed();
    }

    @GameTest(template = T)
    public static void scribingTableNamesAnItemWithInk(GameTestHelper h) {
        BlockPos pos = put(h, 4, 4, block("tfc:wood/scribing_table/oak").defaultBlockState());
        ServerPlayer player = player(h, pos);
        FakeStation station = FakeStation.block(ScribingStation.TYPE, h.getLevel(), pos, player);
        check(h, station.place(ScribingStation.ITEM, 0, stack("tfc:burlap_cloth", 1)), "item refused");
        check(h, station.place(ScribingStation.INK, 0, stack("minecraft:black_dye", 2)), "ink refused");
        station.action(ScribingStation.ACTION_NAME, data(ScribingStation.TEXT, "Sail"));
        ItemStack named = station.take(ScribingStation.RESULT);
        check(h, named.getHoverName().getString().equals("Sail"), "expected an item named Sail, got " + named.getHoverName().getString());
        check(h, station.item(ScribingStation.INK, 0).getCount() == 1, "ink not used once");
        check(h, station.item(ScribingStation.ITEM, 0).isEmpty(), "the original item stayed");
        String longName = "x".repeat(80);
        station.action(ScribingStation.ACTION_NAME, data(ScribingStation.TEXT, longName));
        station.close();
        check(h, player.getInventory().countItem(Items.BLACK_DYE) == 1, "the ink did not come back on leaving");
        h.succeed();
    }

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
        pan.set(net.dries007.tfc.common.component.TFCComponents.DEPOSIT.get(), new net.dries007.tfc.common.component.item.ItemComponent(stack("tfc:deposit/native_copper/granite", 1)));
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
        ((QuernBlockEntity) h.getLevel().getBlockEntity(quern)).getInventory().setStackInSlot(QuernBlockEntity.SLOT_HANDSTONE, stack("tfc:handstone", 1));
        BlockPos anvil = put(h, 4, 4, block("tfc:metal/anvil/copper").defaultBlockState());
        BlockPos barrel = put(h, 6, 4, block("tfc:wood/barrel/oak").defaultBlockState());
        BlockPos firepit = put(h, 8, 4, TFCBlocks.FIREPIT.get().defaultBlockState());
        BlockPos sewing = put(h, 10, 4, block("tfc:wood/sewing_table/oak").defaultBlockState());
        BlockPos crate = put(h, 12, 4, block("tfc:wood/crate/oak").defaultBlockState());
        ServerPlayer player = player(h, anvil);
        Map<String, Map.Entry<StationType, BlockPos>> blocks = Map.of(
                "quern", Map.entry(QuernStation.TYPE, quern), "anvil", Map.entry(AnvilStation.TYPE, anvil),
                "barrel", Map.entry(BarrelStation.TYPE, barrel), "firepit", Map.entry(FireStations.FIREPIT, firepit),
                "sewing_table", Map.entry(SewingStation.TYPE, sewing), "crate", Map.entry(StorageStations.CRATE, crate));
        List<String> wrong = new ArrayList<>();
        blocks.forEach((name, entry) -> {
            ModConfigSpec.BooleanValue value = switchOf(name);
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
        BlockPos pos = put(h, 4, 4, block("tfc:wood/sewing_table/oak").defaultBlockState());
        ServerPlayer player = player(h, pos);
        FakeStation sewing = FakeStation.block(SewingStation.TYPE, h.getLevel(), pos, player);
        sewing.place(SewingStation.CLOTH, 0, stack("tfc:burlap_cloth", 3));
        sewing.place(SewingStation.TOOL, 0, stack("tfc:bone_needle", 1));
        sewing.close();
        check(h, player.getInventory().countItem(item("tfc:burlap_cloth")) == 3, "burlap lost on leaving");
        check(h, player.getInventory().countItem(item("tfc:bone_needle")) == 1, "needle lost on leaving");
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
