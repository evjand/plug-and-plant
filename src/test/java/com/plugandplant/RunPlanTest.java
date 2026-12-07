package com.plugandplant;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class RunPlanTest
{
	private static final FarmPatch FALADOR_HERB = FarmLocation.FALADOR.patches(PatchType.HERB).get(0);
	private static final FarmPatch FALADOR_ALLOTMENT_1 = FarmLocation.FALADOR.patches(PatchType.ALLOTMENT).get(0);
	private static final FarmPatch FALADOR_ALLOTMENT_2 = FarmLocation.FALADOR.patches(PatchType.ALLOTMENT).get(1);
	private static final FarmPatch FALADOR_FLOWER = FarmLocation.FALADOR.patches(PatchType.FLOWER).get(0);
	private static final FarmPatch GUILD_HERB = FarmLocation.FARMING_GUILD.patches(PatchType.HERB).get(0);
	private static final FarmPatch GUILD_ALLOTMENT = FarmLocation.FARMING_GUILD.patches(PatchType.ALLOTMENT).get(0);

	private static final RunPlan.Options HERBS = new RunPlan.Options(Presets.herbs(false, false), false, false, 99);
	private static final RunPlan.Options EVERYTHING = new RunPlan.Options(Presets.herbs(true, true), false, false, 99);
	private static final RunPlan.Options COMPOST = new RunPlan.Options(Presets.herbs(false, false), true, false, 99);
	private static final RunPlan.Options TREES = new RunPlan.Options(Presets.TREES, false, false, 99);
	private static final RunPlan.Options TREES_PROTECTED = new RunPlan.Options(Presets.TREES, true, true, 99);

	private static final FarmPatch LUMBRIDGE_TREE = FarmLocation.LUMBRIDGE.patches(PatchType.TREE).get(0);
	private static final FarmPatch GUILD_TREE = FarmLocation.FARMING_GUILD.patches(PatchType.TREE).get(0);
	private static final FarmPatch GUILD_FRUIT_TREE = FarmLocation.FARMING_GUILD.patches(PatchType.FRUIT_TREE).get(0);

	private final Map<FarmPatch, PatchState> states = new HashMap<>();
	private final Map<Integer, Integer> carried = new HashMap<>();
	private boolean seedBoxUnknown;

	private void set(FarmPatch patch, PatchStatus status)
	{
		states.put(patch, new PatchState(status, status == PatchStatus.GROWING ? 123 : 0));
	}

	private RunPlan plan(List<FarmLocation> stops, RunPlan.Options options)
	{
		return plan(stops, options, Set.of(), Set.of(), null);
	}

	private RunPlan plan(List<FarmLocation> stops, RunPlan.Options options, Set<FarmPatch> composted,
		Set<FarmPatch> justPlanted, FarmingContract contract)
	{
		return plan(stops, options, composted, Set.of(), justPlanted, contract);
	}

	private RunPlan plan(List<FarmLocation> stops, RunPlan.Options options, Set<FarmPatch> composted,
		Set<FarmPatch> protectedTrees, Set<FarmPatch> justPlanted, FarmingContract contract)
	{
		return RunPlan.of(stops, states, composted, protectedTrees, justPlanted, options,
			new Carried(carried, Map.of(), Set.of(), Map.of(), seedBoxUnknown), contract);
	}

	@Test
	public void eachStatusHasItsNextStep()
	{
		set(FarmLocation.FALADOR.patches(PatchType.HERB).get(0), PatchStatus.READY);
		set(FarmLocation.CATHERBY.patches(PatchType.HERB).get(0), PatchStatus.DEAD);
		set(FarmLocation.ARDOUGNE.patches(PatchType.HERB).get(0), PatchStatus.DISEASED);
		set(FarmLocation.MORYTANIA.patches(PatchType.HERB).get(0), PatchStatus.WEEDS);
		set(FarmLocation.HOSIDIUS.patches(PatchType.HERB).get(0), PatchStatus.EMPTY);
		set(FarmLocation.FARMING_GUILD.patches(PatchType.HERB).get(0), PatchStatus.GROWING);

		RunPlan plan = plan(Presets.HERBS.locations(), HERBS);

		assertEquals(Step.HARVEST, plan.getSteps().get(FarmLocation.FALADOR.patches(PatchType.HERB).get(0)));
		assertEquals(Step.CLEAR, plan.getSteps().get(FarmLocation.CATHERBY.patches(PatchType.HERB).get(0)));
		assertEquals(Step.CURE, plan.getSteps().get(FarmLocation.ARDOUGNE.patches(PatchType.HERB).get(0)));
		assertEquals(Step.RAKE, plan.getSteps().get(FarmLocation.MORYTANIA.patches(PatchType.HERB).get(0)));
		assertEquals(Step.PLANT, plan.getSteps().get(FarmLocation.HOSIDIUS.patches(PatchType.HERB).get(0)));
		assertNull(plan.getSteps().get(FarmLocation.FARMING_GUILD.patches(PatchType.HERB).get(0)));
		// Time Tracking has never seen Weiss's herb patch, so the run goes to look at it
		assertEquals(Step.LOOK, plan.getSteps().get(FarmLocation.WEISS.patches(PatchType.HERB).get(0)));
	}

	@Test
	public void aPatchWithNoDataIsLookedAtOnlyIfTheRunVisitsForIt()
	{
		List<FarmLocation> stops = List.of(FarmLocation.FALADOR);
		set(FALADOR_HERB, PatchStatus.GROWING);
		// Allotments tended while there are left until their state is known on arrival
		assertNull(plan(stops, EVERYTHING).getSteps().get(FALADOR_ALLOTMENT_1));
		RunPlan visiting = plan(stops, new RunPlan.Options(Presets.herbs(false, false).withRole(PatchType.ALLOTMENT, PatchRole.VISIT),
			false, false, 99));
		assertEquals(Step.LOOK, visiting.getSteps().get(FALADOR_ALLOTMENT_1));
		// Nothing is set aside to plant in it, as what it needs isn't known
		assertFalse(visiting.getToPlant().contains(FALADOR_ALLOTMENT_1));
	}

	@Test
	public void onlyTheGivenStopsArePlanned()
	{
		set(FALADOR_HERB, PatchStatus.READY);
		set(FarmLocation.CATHERBY.patches(PatchType.HERB).get(0), PatchStatus.READY);

		assertEquals(EnumSet.of(FarmLocation.CATHERBY), plan(List.of(FarmLocation.CATHERBY), HERBS).targets());
	}

	@Test
	public void herbPatchIsPlannedEvenWithoutSeeds()
	{
		set(FALADOR_HERB, PatchStatus.READY);
		set(FarmLocation.ARDOUGNE.patches(PatchType.HERB).get(0), PatchStatus.DISEASED);

		RunPlan plan = plan(List.of(FarmLocation.FALADOR, FarmLocation.ARDOUGNE), HERBS);

		assertEquals(Step.HARVEST, plan.getSteps().get(FALADOR_HERB));
		// A cured crop keeps growing, so it takes no seed
		assertEquals(1, plan.seedsNeeded(PatchType.HERB));
	}

	@Test
	public void kastorisFlowerPatchIsTendedOnATreeRun()
	{
		FarmPatch fruitTree = FarmLocation.KASTORI.patches(PatchType.FRUIT_TREE).get(0);
		FarmPatch flower = FarmLocation.KASTORI.patches(PatchType.FLOWER).get(0);
		set(fruitTree, PatchStatus.READY);
		set(flower, PatchStatus.READY);
		carried.put(ItemID.MARIGOLD_SEED, 1);

		RunPlan.Options trees = new RunPlan.Options(Presets.TREES.withRole(PatchType.FLOWER, PatchRole.TEND), false, false, 99);
		RunPlan plan = plan(List.of(FarmLocation.KASTORI), trees);
		assertEquals(Step.HARVEST, plan.getSteps().get(flower));
		// It stands on its own, away from the trees
		assertNotEquals(fruitTree.getPoint(), flower.getPoint());
	}

	@Test
	public void allotmentsAndFlowersAreTendedOnlyWhileSeedsLast()
	{
		for (FarmPatch patch : FarmLocation.FALADOR.getPatches())
		{
			set(patch, PatchStatus.READY);
		}

		assertEquals(Set.of(FALADOR_HERB), plan(List.of(FarmLocation.FALADOR), EVERYTHING).getSteps().keySet());

		// Three of a kind plant one allotment; two odd seeds plant nothing
		carried.put(ItemID.POTATO_SEED, 4);
		carried.put(ItemID.ONION_SEED, 2);
		carried.put(ItemID.MARIGOLD_SEED, 1);
		RunPlan plan = plan(List.of(FarmLocation.FALADOR), EVERYTHING);
		assertEquals(Set.of(FALADOR_HERB, FALADOR_ALLOTMENT_1, FALADOR_FLOWER), plan.getSteps().keySet());
		assertEquals(Set.of(FALADOR_ALLOTMENT_2), plan.getWithoutSeeds());

		carried.put(ItemID.ONION_SEED, 3);
		assertEquals(4, plan(List.of(FarmLocation.FALADOR), EVERYTHING).getSteps().size());

		// Turned off, they aren't tended whatever is carried
		assertEquals(Set.of(FALADOR_HERB), plan(List.of(FarmLocation.FALADOR), HERBS).getSteps().keySet());
	}

	@Test
	public void seedsGoToTheFirstStopFirst()
	{
		set(FALADOR_HERB, PatchStatus.READY);
		set(FALADOR_ALLOTMENT_1, PatchStatus.READY);
		set(FarmLocation.CATHERBY.patches(PatchType.HERB).get(0), PatchStatus.READY);
		FarmPatch catherbyAllotment = FarmLocation.CATHERBY.patches(PatchType.ALLOTMENT).get(0);
		set(catherbyAllotment, PatchStatus.READY);
		carried.put(ItemID.POTATO_SEED, 3);

		assertTrue(plan(List.of(FarmLocation.CATHERBY, FarmLocation.FALADOR), EVERYTHING).getSteps().containsKey(catherbyAllotment));
		assertFalse(plan(List.of(FarmLocation.CATHERBY, FarmLocation.FALADOR), EVERYTHING).getSteps().containsKey(FALADOR_ALLOTMENT_1));
		assertTrue(plan(List.of(FarmLocation.FALADOR, FarmLocation.CATHERBY), EVERYTHING).getSteps().containsKey(FALADOR_ALLOTMENT_1));
	}

	@Test
	public void seedBoxNotYetLookedInCountsAsHavingSeeds()
	{
		set(FALADOR_HERB, PatchStatus.READY);
		set(FALADOR_ALLOTMENT_1, PatchStatus.READY);
		carried.put(ItemID.SEED_BOX_OPEN, 1);
		seedBoxUnknown = true;

		assertTrue(plan(List.of(FarmLocation.FALADOR), EVERYTHING).getSteps().containsKey(FALADOR_ALLOTMENT_1));

		// Known to hold no allotment seeds
		seedBoxUnknown = false;
		assertFalse(plan(List.of(FarmLocation.FALADOR), EVERYTHING).getSteps().containsKey(FALADOR_ALLOTMENT_1));
	}

	@Test
	public void diseasedAllotmentIsCuredWithoutSeeds()
	{
		set(FALADOR_HERB, PatchStatus.READY);
		set(FALADOR_ALLOTMENT_1, PatchStatus.DISEASED);

		assertEquals(Step.CURE, plan(List.of(FarmLocation.FALADOR), EVERYTHING).getSteps().get(FALADOR_ALLOTMENT_1));
	}

	@Test
	public void emptyPatchGetsCompostBeforeItsSeed()
	{
		set(FALADOR_HERB, PatchStatus.EMPTY);

		RunPlan uncomposted = plan(List.of(FarmLocation.FALADOR), COMPOST);
		assertEquals(Step.COMPOST, uncomposted.getSteps().get(FALADOR_HERB));
		assertEquals(Set.of(FALADOR_HERB), uncomposted.getToCompost());
		assertEquals(Set.of(FALADOR_HERB), uncomposted.getToPlant());

		RunPlan composted = plan(List.of(FarmLocation.FALADOR), COMPOST, Set.of(FALADOR_HERB), Set.of(), null);
		assertEquals(Step.PLANT, composted.getSteps().get(FALADOR_HERB));
		assertTrue(composted.getToCompost().isEmpty());
	}

	@Test
	public void patchPlantedFirstStillGetsItsCompost()
	{
		set(FALADOR_HERB, PatchStatus.GROWING);

		assertFalse(plan(List.of(FarmLocation.FALADOR), COMPOST).getSteps().containsKey(FALADOR_HERB));

		RunPlan awaiting = plan(List.of(FarmLocation.FALADOR), COMPOST, Set.of(), Set.of(FALADOR_HERB), null);
		assertEquals(Step.COMPOST, awaiting.getSteps().get(FALADOR_HERB));
		assertTrue(awaiting.getToPlant().isEmpty());

		assertFalse(plan(List.of(FarmLocation.FALADOR), COMPOST, Set.of(FALADOR_HERB), Set.of(FALADOR_HERB), null)
			.getSteps().containsKey(FALADOR_HERB));
	}

	@Test
	public void herbContractNeedsItsSeedAtTheGuild()
	{
		set(GUILD_HERB, PatchStatus.READY);
		set(FALADOR_HERB, PatchStatus.READY);

		RunPlan plan = plan(List.of(FarmLocation.FALADOR, FarmLocation.FARMING_GUILD), HERBS, Set.of(), Set.of(), FarmingContract.IRIT);

		assertEquals(Map.of(GUILD_HERB, ItemID.IRIT_SEED), plan.getContractSeeds());
		assertEquals(Step.HARVEST, plan.getSteps().get(GUILD_HERB));
	}

	@Test
	public void allotmentContractIsTendedAtTheGuildEvenWithAllotmentsOffAndNoSeeds()
	{
		set(GUILD_HERB, PatchStatus.READY);
		for (FarmPatch patch : FarmLocation.FARMING_GUILD.patches(PatchType.ALLOTMENT))
		{
			set(patch, PatchStatus.EMPTY);
		}

		RunPlan off = plan(List.of(FarmLocation.FARMING_GUILD), HERBS, Set.of(), Set.of(), FarmingContract.WATERMELON);
		// One patch is enough for the contract
		assertEquals(Map.of(GUILD_ALLOTMENT, ItemID.WATERMELON_SEED), off.getContractSeeds());
		assertEquals(Step.PLANT, off.getSteps().get(GUILD_ALLOTMENT));
		assertEquals(2, off.getSteps().size());

		RunPlan on = plan(List.of(FarmLocation.FARMING_GUILD), EVERYTHING, Set.of(), Set.of(), FarmingContract.WATERMELON);
		assertEquals(2, on.getContractSeeds().size());
	}

	@Test
	public void contractOnlyAppliesWhenTheGuildIsAStop()
	{
		set(FALADOR_HERB, PatchStatus.READY);

		assertTrue(plan(List.of(FarmLocation.FALADOR), HERBS, Set.of(), Set.of(), FarmingContract.IRIT).getContractSeeds().isEmpty());
	}

	@Test
	public void treesGoFromHealthCheckToPlanting()
	{
		set(LUMBRIDGE_TREE, PatchStatus.CHECK_HEALTH);
		set(FarmLocation.VARROCK.patches(PatchType.TREE).get(0), PatchStatus.GROWN);
		set(FarmLocation.FALADOR_PARK.patches(PatchType.TREE).get(0), PatchStatus.STUMP);
		set(FarmLocation.TAVERLEY.patches(PatchType.TREE).get(0), PatchStatus.DISEASED);

		RunPlan plan = plan(Presets.TREES.locations(), TREES);

		assertEquals(Step.CHECK_HEALTH, plan.getSteps().get(LUMBRIDGE_TREE));
		assertEquals(Step.REMOVE, plan.getSteps().get(FarmLocation.VARROCK.patches(PatchType.TREE).get(0)));
		assertEquals(Step.DIG, plan.getSteps().get(FarmLocation.FALADOR_PARK.patches(PatchType.TREE).get(0)));
		assertEquals(Step.CURE, plan.getSteps().get(FarmLocation.TAVERLEY.patches(PatchType.TREE).get(0)));
		// Each but the pruned tree makes way for a new one, whether or not a sapling is carried
		assertEquals(3, plan.seedsNeeded(PatchType.TREE));
	}

	@Test
	public void treeRunLeavesHerbPatchesAloneAndTheOtherWayRound()
	{
		set(GUILD_HERB, PatchStatus.READY);
		set(GUILD_ALLOTMENT, PatchStatus.READY);
		set(GUILD_TREE, PatchStatus.CHECK_HEALTH);
		set(GUILD_FRUIT_TREE, PatchStatus.CHECK_HEALTH);
		carried.put(ItemID.POTATO_SEED, 3);

		assertEquals(Set.of(GUILD_TREE, GUILD_FRUIT_TREE), plan(List.of(FarmLocation.FARMING_GUILD), TREES).getSteps().keySet());
		assertEquals(Set.of(GUILD_HERB, GUILD_ALLOTMENT), plan(List.of(FarmLocation.FARMING_GUILD), EVERYTHING).getSteps().keySet());
	}

	@Test
	public void treePlantedOnTheRunGetsCompostThenThePayment()
	{
		states.put(LUMBRIDGE_TREE, new PatchState(PatchStatus.GROWING, 123, Sapling.WILLOW));
		carried.put(ItemID.BASKET_APPLE_5, 1);
		List<FarmLocation> stops = List.of(FarmLocation.LUMBRIDGE);

		assertEquals(Step.COMPOST, plan(stops, TREES_PROTECTED, Set.of(), Set.of(), Set.of(LUMBRIDGE_TREE), null).getSteps().get(LUMBRIDGE_TREE));

		RunPlan composted = plan(stops, TREES_PROTECTED, Set.of(LUMBRIDGE_TREE), Set.of(), Set.of(LUMBRIDGE_TREE), null);
		assertEquals(Step.PAY, composted.getSteps().get(LUMBRIDGE_TREE));
		assertEquals(Set.of(LUMBRIDGE_TREE), composted.getToPay());

		assertNull(plan(stops, TREES_PROTECTED, Set.of(LUMBRIDGE_TREE), Set.of(LUMBRIDGE_TREE), Set.of(LUMBRIDGE_TREE), null)
			.getSteps().get(LUMBRIDGE_TREE));
		// A tree that was already growing before the run is left alone
		assertNull(plan(stops, TREES_PROTECTED).getSteps().get(LUMBRIDGE_TREE));
	}

	@Test
	public void treeToReplantCountsTowardsPaymentsWithTheSaplingSetAside()
	{
		set(LUMBRIDGE_TREE, PatchStatus.CHECK_HEALTH);
		carried.put(ItemID.PLANTPOT_MAGIC_TREE_SAPLING, 1);

		RunPlan plan = plan(List.of(FarmLocation.LUMBRIDGE), TREES_PROTECTED);

		assertEquals(Set.of(LUMBRIDGE_TREE), plan.getToPay());
		assertEquals(Integer.valueOf(ItemID.PLANTPOT_MAGIC_TREE_SAPLING), plan.getSeedsFor().get(LUMBRIDGE_TREE));
	}

	@Test
	public void treeContractIsPlantedOnTreeRunsOnly()
	{
		set(GUILD_HERB, PatchStatus.READY);
		set(GUILD_TREE, PatchStatus.CHECK_HEALTH);

		assertEquals(Map.of(GUILD_TREE, ItemID.PLANTPOT_MAGIC_TREE_SAPLING),
			plan(List.of(FarmLocation.FARMING_GUILD), TREES, Set.of(), Set.of(), FarmingContract.MAGIC).getContractSeeds());
		assertTrue(plan(List.of(FarmLocation.FARMING_GUILD), HERBS, Set.of(), Set.of(), FarmingContract.MAGIC).getContractSeeds().isEmpty());
	}

	@Test
	public void gardenerIsOnlyPaidWithThePaymentToHand()
	{
		states.put(LUMBRIDGE_TREE, new PatchState(PatchStatus.GROWING, 123, Sapling.MAGIC));
		carried.put(ItemID.COCONUT, 24);
		List<FarmLocation> stops = List.of(FarmLocation.LUMBRIDGE);

		RunPlan shortOne = plan(stops, TREES_PROTECTED, Set.of(LUMBRIDGE_TREE), Set.of(), Set.of(LUMBRIDGE_TREE), null);
		assertNull(shortOne.getSteps().get(LUMBRIDGE_TREE));
		// Still on the checklist as wanted
		assertEquals(Set.of(LUMBRIDGE_TREE), shortOne.getToPay());

		assertTrue(shortOne.getPayable().isEmpty());

		carried.put(ItemID.COCONUT, 25);
		assertEquals(Step.PAY, plan(stops, TREES_PROTECTED, Set.of(LUMBRIDGE_TREE), Set.of(), Set.of(LUMBRIDGE_TREE), null)
			.getSteps().get(LUMBRIDGE_TREE));

		// The gardener can be paid before the compost goes on, so the tree is payable while its step is still compost
		RunPlan uncomposted = plan(stops, TREES_PROTECTED, Set.of(), Set.of(), Set.of(LUMBRIDGE_TREE), null);
		assertEquals(Step.COMPOST, uncomposted.getSteps().get(LUMBRIDGE_TREE));
		assertEquals(Set.of(LUMBRIDGE_TREE), uncomposted.getPayable());
	}

	@Test
	public void guildPatchesAboveThePlayersFarmingLevelAreLeftOut()
	{
		set(GUILD_TREE, PatchStatus.CHECK_HEALTH);
		set(GUILD_FRUIT_TREE, PatchStatus.WEEDS);
		set(GUILD_HERB, PatchStatus.READY);
		set(GUILD_ALLOTMENT, PatchStatus.READY);
		carried.put(ItemID.POTATO_SEED, 3);
		List<FarmLocation> guild = List.of(FarmLocation.FARMING_GUILD);

		assertEquals(Set.of(GUILD_TREE), plan(guild, new RunPlan.Options(Presets.TREES, false, false, 80)).getSteps().keySet());
		assertEquals(Set.of(GUILD_TREE, GUILD_FRUIT_TREE), plan(guild, new RunPlan.Options(Presets.TREES, false, false, 85)).getSteps().keySet());
		assertTrue(plan(guild, new RunPlan.Options(Presets.TREES, false, false, 64)).getSteps().isEmpty());
		assertEquals(Set.of(GUILD_ALLOTMENT), plan(guild, new RunPlan.Options(Presets.herbs(true, false), false, false, 50)).getSteps().keySet());

		assertEquals(List.of(GUILD_TREE), Presets.TREES.anchors(FarmLocation.FARMING_GUILD, 80));
	}

	private static List<FarmPatch> spiritPatches()
	{
		List<FarmPatch> patches = new java.util.ArrayList<>();
		for (FarmLocation location : Presets.only(PatchType.SPIRIT_TREE).locations())
		{
			patches.addAll(location.patches(PatchType.SPIRIT_TREE));
		}
		return patches;
	}

	@Test
	public void spiritTreesArePlantedOnlyUpToTheLevelsLimit()
	{
		RunPreset spirits = Presets.only(PatchType.SPIRIT_TREE);
		List<FarmPatch> patches = spiritPatches();
		assertEquals(5, patches.size());
		// One tree standing, and four empty patches
		set(patches.get(0), PatchStatus.GROWING);
		for (FarmPatch patch : patches.subList(1, 5))
		{
			set(patch, PatchStatus.EMPTY);
		}

		// 88 Farming allows two, so one more is planted, at the first stop with an empty patch
		RunPlan two = plan(spirits.locations(), new RunPlan.Options(spirits, false, false, 88));
		assertEquals(Set.of(patches.get(1)), two.getSteps().keySet());

		RunPlan four = plan(spirits.locations(), new RunPlan.Options(spirits, false, false, 96));
		assertEquals(3, four.getSteps().size());
		RunPlan unlimited = plan(spirits.locations(), new RunPlan.Options(spirits, false, false, 99));
		assertEquals(4, unlimited.getSteps().size());

		// A tree already standing is tended whatever the limit
		set(patches.get(1), PatchStatus.CHECK_HEALTH);
		RunPlan full = plan(spirits.locations(), new RunPlan.Options(spirits, false, false, 88));
		assertEquals(Map.of(patches.get(1), Step.CHECK_HEALTH), full.getSteps());
	}

	@Test
	public void spiritTreeGardenerIsPaidOnlyWithTheWholePayment()
	{
		RunPreset spirits = Presets.only(PatchType.SPIRIT_TREE);
		RunPlan.Options options = new RunPlan.Options(spirits, false, true, 99);
		FarmPatch patch = FarmLocation.PORT_SARIM.patches(PatchType.SPIRIT_TREE).get(0);
		states.put(patch, new PatchState(PatchStatus.GROWING, 123, Sapling.SPIRIT_TREE));
		List<FarmLocation> stops = List.of(FarmLocation.PORT_SARIM);
		carried.put(ItemID.MM_MONKEY_NUTS, 5);
		carried.put(ItemID.MM_MONKEY_BAR, 1);

		assertNull(plan(stops, options, Set.of(), Set.of(), Set.of(patch), null).getSteps().get(patch));

		carried.put(ItemID.LUNAR_GROUNDTOOTH, 1);
		assertEquals(Step.PAY, plan(stops, options, Set.of(), Set.of(), Set.of(patch), null).getSteps().get(patch));
	}

	@Test
	public void crystalTreeIsNeverPaidFor()
	{
		RunPreset crystal = Presets.only(PatchType.CRYSTAL_TREE);
		FarmPatch patch = FarmLocation.PRIFDDINAS.patches(PatchType.CRYSTAL_TREE).get(0);
		set(patch, PatchStatus.EMPTY);
		carried.put(ItemID.PLANTPOT_CRYSTAL_TREE_SAPLING, 1);

		RunPlan plan = plan(List.of(FarmLocation.PRIFDDINAS), new RunPlan.Options(crystal, false, true, 99));

		assertEquals(Step.PLANT, plan.getSteps().get(patch));
		assertTrue(plan.getToPay().isEmpty());
	}

	@Test
	public void specialTreesAreLeftOutBelowTheLevelToPlantThem()
	{
		RunPreset redwoods = Presets.only(PatchType.REDWOOD);
		FarmPatch redwood = FarmLocation.FARMING_GUILD.patches(PatchType.REDWOOD).get(0);
		assertEquals(90, redwood.getFarmingLevel());
		assertEquals(85, FarmLocation.FARMING_GUILD.patches(PatchType.CELASTRUS).get(0).getFarmingLevel());
		assertEquals(72, FarmLocation.TAI_BWO_WANNAI.patches(PatchType.CALQUAT).get(0).getFarmingLevel());
		set(redwood, PatchStatus.EMPTY);

		assertTrue(plan(redwoods.locations(), new RunPlan.Options(redwoods, false, false, 89)).getSteps().isEmpty());
		assertEquals(Step.PLANT, plan(redwoods.locations(), new RunPlan.Options(redwoods, false, false, 90))
			.getSteps().get(redwood));
	}

	private RunPlan planNoting(List<FarmLocation> stops, Set<PatchType> noted, Map<Integer, Integer> unnoted,
		Set<FarmPatch> justPlanted)
	{
		RunPlan.Options options = new RunPlan.Options(Presets.herbs(true, true), false, false, 99, noted);
		return RunPlan.of(stops, states, Set.of(), Set.of(), justPlanted, options,
			new Carried(carried, Map.of(), Set.of(), Map.of(), false, unnoted), null);
	}

	private RunPlan planNoting(List<FarmLocation> stops, int herbs, Set<FarmPatch> justPlanted)
	{
		return planNoting(stops, Set.of(PatchType.HERB), Map.of(ItemID.UNIDENTIFIED_RANARR, herbs), justPlanted);
	}

	@Test
	public void herbsAreNotedOnceThePatchIsReplanted()
	{
		List<FarmLocation> stops = List.of(FarmLocation.FALADOR);
		set(FALADOR_HERB, PatchStatus.READY);
		assertEquals(Step.HARVEST, planNoting(stops, 5, Set.of()).getSteps().get(FALADOR_HERB));

		// Harvested: planting comes first, so the walk to the leprechaun is made once
		set(FALADOR_HERB, PatchStatus.EMPTY);
		assertEquals(Step.PLANT, planNoting(stops, 5, Set.of()).getSteps().get(FALADOR_HERB));

		// Planted: the herbs are noted while standing by the patch, grimy or cleaned
		set(FALADOR_HERB, PatchStatus.GROWING);
		assertEquals(Step.NOTE, planNoting(stops, 5, Set.of(FALADOR_HERB)).getSteps().get(FALADOR_HERB));
		assertEquals(Step.NOTE, planNoting(stops, Set.of(PatchType.HERB), Map.of(ItemID.RANARR_WEED, 3), Set.of(FALADOR_HERB))
			.getSteps().get(FALADOR_HERB));
		assertNull(planNoting(stops, 0, Set.of(FALADOR_HERB)).getSteps().get(FALADOR_HERB));
		// A herb patch left growing from before the run isn't a reason to stop
		assertNull(planNoting(stops, 5, Set.of()).getSteps().get(FALADOR_HERB));
	}

	@Test
	public void eachPatchsProduceIsNotedOnceItIsReplanted()
	{
		List<FarmLocation> stops = List.of(FarmLocation.FALADOR);
		set(FALADOR_HERB, PatchStatus.GROWING);
		set(FALADOR_ALLOTMENT_1, PatchStatus.GROWING);
		set(FALADOR_ALLOTMENT_2, PatchStatus.GROWING);
		set(FALADOR_FLOWER, PatchStatus.READY);
		carried.put(ItemID.MARIGOLD_SEED, 1);
		Set<FarmPatch> planted = Set.of(FALADOR_HERB, FALADOR_ALLOTMENT_1, FALADOR_ALLOTMENT_2);
		Set<PatchType> everything = Set.of(PatchType.HERB, PatchType.ALLOTMENT, PatchType.FLOWER);

		// The herbs are noted before the flower is harvested, so there is room for it; the allotments'
		// potatoes have been noted already
		RunPlan plan = planNoting(stops, everything, Map.of(ItemID.UNIDENTIFIED_RANARR, 5), planted);
		assertEquals(Map.of(FALADOR_HERB, Step.NOTE, FALADOR_FLOWER, Step.HARVEST), plan.getSteps());

		// Potatoes still on hand are noted at the allotments they came from
		RunPlan potatoes = planNoting(stops, everything, Map.of(ItemID.POTATO, 9), planted);
		assertEquals(Step.NOTE, potatoes.getSteps().get(FALADOR_ALLOTMENT_1));
		assertEquals(Step.NOTE, potatoes.getSteps().get(FALADOR_ALLOTMENT_2));
		assertNull(potatoes.getSteps().get(FALADOR_HERB));

		// Produce the run doesn't note, kept for the compost bin, is left alone
		assertNull(planNoting(stops, Set.of(PatchType.HERB), Map.of(ItemID.POTATO, 9), planted).getSteps().get(FALADOR_ALLOTMENT_1));
	}

	@Test
	public void herbsAreNotedOnlyWhenTheRunNotesThem()
	{
		// Troll Stronghold's leprechaun lies in a deckchair on the roof
		FarmPatch trollHerb = FarmLocation.TROLL_STRONGHOLD.patches(PatchType.HERB).get(0);
		set(trollHerb, PatchStatus.GROWING);
		assertEquals(Step.NOTE, planNoting(List.of(FarmLocation.TROLL_STRONGHOLD), 5, Set.of(trollHerb)).getSteps().get(trollHerb));

		set(FALADOR_HERB, PatchStatus.GROWING);
		assertNull(planNoting(List.of(FarmLocation.FALADOR), Set.of(), Map.of(ItemID.UNIDENTIFIED_RANARR, 5), Set.of(FALADOR_HERB))
			.getSteps().get(FALADOR_HERB));
	}

	private RunPlan planResurrecting(List<FarmLocation> stops, RunPreset preset, boolean canResurrect, Set<FarmPatch> resurrectedOnce)
	{
		RunPlan.Options options = new RunPlan.Options(preset, false, false, 99, Set.of(), true, canResurrect, resurrectedOnce);
		return plan(stops, options);
	}

	@Test
	public void aDeadPatchIsResurrectedWhileTheSpellCanBeCast()
	{
		set(FALADOR_HERB, PatchStatus.DEAD);
		List<FarmLocation> stops = List.of(FarmLocation.FALADOR);

		RunPlan casting = planResurrecting(stops, Presets.HERBS, true, Set.of());
		assertEquals(Step.RESURRECT, casting.getSteps().get(FALADOR_HERB));
		assertEquals(Set.of(FALADOR_HERB), casting.getResurrectable());
		// The seed is still counted, for when the spell fails and the patch is cleared
		assertTrue(casting.getToPlant().contains(FALADOR_HERB));

		// Without the runes or the spellbook it is cleared, but the spell could still save it
		RunPlan without = planResurrecting(stops, Presets.HERBS, false, Set.of());
		assertEquals(Step.CLEAR, without.getSteps().get(FALADOR_HERB));
		assertEquals(Set.of(FALADOR_HERB), without.getResurrectable());

		// A run that doesn't use the spell just clears it
		RunPlan off = plan(stops, HERBS);
		assertEquals(Step.CLEAR, off.getSteps().get(FALADOR_HERB));
		assertTrue(off.getResurrectable().isEmpty());
	}

	@Test
	public void aCropBroughtBackOnceIsCleared()
	{
		set(FALADOR_HERB, PatchStatus.DEAD);
		RunPlan plan = planResurrecting(List.of(FarmLocation.FALADOR), Presets.HERBS, true, Set.of(FALADOR_HERB));
		assertEquals(Step.CLEAR, plan.getSteps().get(FALADOR_HERB));
		assertTrue(plan.getResurrectable().isEmpty());
	}

	@Test
	public void aDeadTendedPatchIsResurrectedWithoutSeedsToReplant()
	{
		set(FALADOR_HERB, PatchStatus.READY);
		set(FALADOR_ALLOTMENT_1, PatchStatus.DEAD);
		List<FarmLocation> stops = List.of(FarmLocation.FALADOR);
		RunPreset allotments = Presets.herbs(true, false);

		assertEquals(Step.RESURRECT, planResurrecting(stops, allotments, true, Set.of()).getSteps().get(FALADOR_ALLOTMENT_1));
		// Without the spell, there is nothing to replant it with
		RunPlan without = planResurrecting(stops, allotments, false, Set.of());
		assertNull(without.getSteps().get(FALADOR_ALLOTMENT_1));
		assertTrue(without.getWithoutSeeds().contains(FALADOR_ALLOTMENT_1));
	}

	private static final FarmPatch AL_KHARID_CACTUS = FarmLocation.AL_KHARID.patches(PatchType.CACTUS).get(0);

	@Test
	public void aCactusIsCheckedClearedAndReplantedLikeATree()
	{
		RunPlan.Options options = new RunPlan.Options(Presets.only(PatchType.CACTUS), false, true, 99);
		List<FarmLocation> stops = List.of(FarmLocation.AL_KHARID);

		states.put(AL_KHARID_CACTUS, new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.CACTUS));
		assertEquals(Step.CHECK_HEALTH, plan(stops, options).getSteps().get(AL_KHARID_CACTUS));
		states.put(AL_KHARID_CACTUS, new PatchState(PatchStatus.GROWN, 0, Sapling.CACTUS));
		assertEquals(Step.REMOVE, plan(stops, options).getSteps().get(AL_KHARID_CACTUS));

		// Once planted, its gardener takes six cadava berries, and a potato cactus's eight snape grass
		states.put(AL_KHARID_CACTUS, new PatchState(PatchStatus.GROWING, 123, Sapling.CACTUS));
		carried.put(ItemID.CADAVABERRIES, 6);
		assertEquals(Step.PAY, plan(stops, options, Set.of(), Set.of(), Set.of(AL_KHARID_CACTUS), null).getSteps().get(AL_KHARID_CACTUS));
		states.put(AL_KHARID_CACTUS, new PatchState(PatchStatus.GROWING, 123, Sapling.POTATO_CACTUS));
		assertNull(plan(stops, options, Set.of(), Set.of(), Set.of(AL_KHARID_CACTUS), null).getSteps().get(AL_KHARID_CACTUS));
		carried.put(ItemID.SNAPE_GRASS, 8);
		assertEquals(Step.PAY, plan(stops, options, Set.of(), Set.of(), Set.of(AL_KHARID_CACTUS), null).getSteps().get(AL_KHARID_CACTUS));
	}

	@Test
	public void exoticPatchesAreLeftOutBelowTheLevelToPlantThem()
	{
		FarmPatch belladonna = FarmLocation.DRAYNOR_MANOR.patches(PatchType.BELLADONNA).get(0);
		set(belladonna, PatchStatus.EMPTY);
		List<FarmLocation> stops = List.of(FarmLocation.DRAYNOR_MANOR);
		RunPreset preset = Presets.only(PatchType.BELLADONNA);

		assertNull(plan(stops, new RunPlan.Options(preset, false, false, 62)).getSteps().get(belladonna));
		assertEquals(Step.PLANT, plan(stops, new RunPlan.Options(preset, false, false, 63)).getSteps().get(belladonna));
	}

	@Test
	public void aCactusContractIsGrownOnARunWithCacti()
	{
		FarmPatch guildCactus = FarmLocation.FARMING_GUILD.patches(PatchType.CACTUS).get(0);
		set(guildCactus, PatchStatus.EMPTY);
		set(GUILD_HERB, PatchStatus.READY);
		List<FarmLocation> stops = List.of(FarmLocation.FARMING_GUILD);
		assertEquals(FarmingContract.CACTUS, FarmingContract.fromVarbit(48));
		assertEquals(FarmingContract.POTATO_CACTUS, FarmingContract.fromVarbit(49));

		RunPlan cacti = plan(stops, new RunPlan.Options(Presets.only(PatchType.CACTUS), false, false, 99), Set.of(), Set.of(),
			FarmingContract.POTATO_CACTUS);
		assertEquals(Step.PLANT, cacti.getSteps().get(guildCactus));
		assertEquals(Integer.valueOf(ItemID.POTATO_CACTUS_SEED), cacti.getContractSeeds().get(guildCactus));

		// A herb run passes the cactus by
		assertNull(plan(stops, HERBS, Set.of(), Set.of(), FarmingContract.POTATO_CACTUS).getSteps().get(guildCactus));
	}

	private static final FarmPatch FALADOR_BIN = FarmLocation.FALADOR.patches(PatchType.COMPOST_BIN).get(0);

	private RunPlan planBins(PatchRole role, Map<Integer, Integer> unnoted)
	{
		RunPreset bins = Presets.HERBS.withRole(PatchType.COMPOST_BIN, role);
		return RunPlan.of(List.of(FarmLocation.FALADOR), states, Set.of(), Set.of(), Set.of(),
			new RunPlan.Options(bins, false, false, 99), new Carried(carried, Map.of(), Set.of(), Map.of(), false, unnoted), null);
	}

	@Test
	public void aCompostBinIsEmptiedFilledAndClosed()
	{
		// A bin the run visits for is emptied whatever is carried; one tended takes buckets
		set(FALADOR_BIN, PatchStatus.READY);
		assertEquals(Step.HARVEST, planBins(PatchRole.VISIT, Map.of()).getSteps().get(FALADOR_BIN));
		assertNull(planBins(PatchRole.TEND, Map.of()).getSteps().get(FALADOR_BIN));
		carried.put(ItemID.BUCKET_EMPTY, 15);
		assertEquals(Step.HARVEST, planBins(PatchRole.TEND, Map.of()).getSteps().get(FALADOR_BIN));

		// Filled only with something to compost, and closed once full
		set(FALADOR_BIN, PatchStatus.BIN_EMPTY);
		assertNull(planBins(PatchRole.VISIT, Map.of()).getSteps().get(FALADOR_BIN));
		assertNull(planBins(PatchRole.VISIT, Map.of(ItemID.RANARR_SEED, 3)).getSteps().get(FALADOR_BIN));
		assertEquals(Step.FILL, planBins(PatchRole.VISIT, Map.of(ItemID.WEEDS, 3)).getSteps().get(FALADOR_BIN));
		set(FALADOR_BIN, PatchStatus.FILLING);
		assertEquals(Step.FILL, planBins(PatchRole.TEND, Map.of(ItemID.POTATO, 2)).getSteps().get(FALADOR_BIN));
		set(FALADOR_BIN, PatchStatus.FULL);
		assertEquals(Step.CLOSE, planBins(PatchRole.TEND, Map.of()).getSteps().get(FALADOR_BIN));

		// Rotting, there is nothing to do
		set(FALADOR_BIN, PatchStatus.GROWING);
		assertNull(planBins(PatchRole.VISIT, Map.of(ItemID.WEEDS, 3)).getSteps().get(FALADOR_BIN));
	}

	private static final FarmPatch EAST_CORAL = FarmLocation.CORAL_NURSERIES.patches(PatchType.CORAL).get(0);

	@Test
	public void coralIsNeverCompostedAndIsPaidForWithTheCoralBelowIt()
	{
		RunPreset coral = Presets.only(PatchType.CORAL);
		List<FarmLocation> stops = List.of(FarmLocation.CORAL_NURSERIES);
		set(EAST_CORAL, PatchStatus.EMPTY);
		carried.put(ItemID.BUCKET_COMPOST, 5);
		assertEquals(Step.PLANT, plan(stops, new RunPlan.Options(coral, true, true, 99)).getSteps().get(EAST_CORAL));

		// A pillar coral just planted: its keeper takes five elkhorn coral
		states.put(EAST_CORAL, new PatchState(PatchStatus.GROWING, 123, Sapling.PILLAR_CORAL));
		RunPlan.Options protect = new RunPlan.Options(coral, true, true, 99);
		carried.put(ItemID.CORAL_ELKHORN, 5);
		assertEquals(Step.PAY, plan(stops, protect, Set.of(), Set.of(), Set.of(EAST_CORAL), null).getSteps().get(EAST_CORAL));

		// Only the nurseries the level allows are planted
		set(EAST_CORAL, PatchStatus.EMPTY);
		assertNull(plan(stops, new RunPlan.Options(coral, false, false, 27)).getSteps().get(EAST_CORAL));
	}

	private static final FarmPatch YANILLE_HOPS = FarmLocation.YANILLE.patches(PatchType.HOPS).get(0);
	private static final FarmPatch CHAMPIONS_BUSH = FarmLocation.CHAMPIONS_GUILD.patches(PatchType.BUSH).get(0);

	@Test
	public void hopsTakeFourSeedsAndFibreCropsThree()
	{
		RunPlan.Options options = new RunPlan.Options(Presets.only(PatchType.HOPS), false, false, 99);
		List<FarmLocation> stops = List.of(FarmLocation.YANILLE);
		set(YANILLE_HOPS, PatchStatus.EMPTY);

		carried.put(ItemID.HAMMERSTONE_HOP_SEED, 3);
		assertNull(plan(stops, options).getSeedsFor().get(YANILLE_HOPS));
		carried.put(ItemID.JUTE_SEED, 3);
		RunPlan jute = plan(stops, options);
		assertEquals(Integer.valueOf(ItemID.JUTE_SEED), jute.getSeedsFor().get(YANILLE_HOPS));
		assertEquals(3, jute.seedsNeeded(PatchType.HOPS));
	}

	@Test
	public void aBushIsCheckedDugUpAndReplantedLikeATree()
	{
		RunPlan.Options options = new RunPlan.Options(Presets.only(PatchType.BUSH), false, true, 99);
		List<FarmLocation> stops = List.of(FarmLocation.CHAMPIONS_GUILD);

		states.put(CHAMPIONS_BUSH, new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.CADAVABERRY));
		assertEquals(Step.CHECK_HEALTH, plan(stops, options).getSteps().get(CHAMPIONS_BUSH));
		states.put(CHAMPIONS_BUSH, new PatchState(PatchStatus.GROWN, 0, Sapling.CADAVABERRY));
		assertEquals(Step.REMOVE, plan(stops, options).getSteps().get(CHAMPIONS_BUSH));

		states.put(CHAMPIONS_BUSH, new PatchState(PatchStatus.GROWING, 123, Sapling.CADAVABERRY));
		carried.put(ItemID.BASKET_TOMATO_5, 3);
		assertEquals(Step.PAY, plan(stops, options, Set.of(), Set.of(), Set.of(CHAMPIONS_BUSH), null).getSteps().get(CHAMPIONS_BUSH));

		// Poison ivy can't get diseased, so its gardener is never paid
		states.put(CHAMPIONS_BUSH, new PatchState(PatchStatus.GROWING, 123, Sapling.POISON_IVY));
		assertNull(plan(stops, options, Set.of(), Set.of(), Set.of(CHAMPIONS_BUSH), null).getSteps().get(CHAMPIONS_BUSH));
	}

	@Test
	public void aBushContractIsGrownOnARunWithBushes()
	{
		FarmPatch guildBush = FarmLocation.FARMING_GUILD.patches(PatchType.BUSH).get(0);
		set(guildBush, PatchStatus.EMPTY);
		List<FarmLocation> stops = List.of(FarmLocation.FARMING_GUILD);
		assertEquals(FarmingContract.WHITEBERRY, FarmingContract.fromVarbit(5));

		RunPlan bushes = plan(stops, new RunPlan.Options(Presets.only(PatchType.BUSH), false, false, 99), Set.of(), Set.of(),
			FarmingContract.WHITEBERRY);
		assertEquals(Integer.valueOf(ItemID.WHITEBERRY_BUSH_SEED), bushes.getContractSeeds().get(guildBush));
		assertNull(plan(stops, HERBS, Set.of(), Set.of(), FarmingContract.WHITEBERRY).getSteps().get(guildBush));
	}

	@Test
	public void aGardenerWithSeveralPatchesIsToldWhichToPayFor()
	{
		List<FarmPatch> seaweed = FarmLocation.FOSSIL_ISLAND_UNDERWATER.patches(PatchType.SEAWEED);
		FarmPatch south = seaweed.get(1);
		states.put(seaweed.get(0), new PatchState(PatchStatus.GROWING, 123, Sapling.SEAWEED));
		states.put(south, new PatchState(PatchStatus.GROWING, 123, Sapling.SEAWEED));
		carried.put(ItemID.FOSSIL_NUMULITE, 200);
		RunPlan plan = plan(List.of(FarmLocation.FOSSIL_ISLAND_UNDERWATER), new RunPlan.Options(Presets.only(PatchType.SEAWEED), false, true, 99),
			Set.of(), Set.of(), Set.of(south), null);

		assertEquals("Pay (south): 200 numulites", PlugAndPlantPlugin.gardenerPayLabel(south, plan, states, null));

		// A gardener with one patch is paid as before
		states.put(CHAMPIONS_BUSH, new PatchState(PatchStatus.GROWING, 123, Sapling.CADAVABERRY));
		assertEquals("Pay 3 baskets of tomatoes", PlugAndPlantPlugin.gardenerPayLabel(CHAMPIONS_BUSH, plan, states, null));
	}
}
