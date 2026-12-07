package com.plugandplant;

import com.google.gson.Gson;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class RunPresetTest
{
	private static final FarmPatch GUILD_HERB = FarmLocation.FARMING_GUILD.patches(PatchType.HERB).get(0);
	private static final FarmPatch GUILD_FLOWER = FarmLocation.FARMING_GUILD.patches(PatchType.FLOWER).get(0);
	private static final FarmPatch GUILD_TREE = FarmLocation.FARMING_GUILD.patches(PatchType.TREE).get(0);
	private static final FarmPatch GUILD_FRUIT_TREE = FarmLocation.FARMING_GUILD.patches(PatchType.FRUIT_TREE).get(0);

	private static RunPlan plan(RunPreset preset, PatchStatus status, FarmPatch... ready)
	{
		Map<FarmPatch, PatchState> states = new HashMap<>();
		for (FarmPatch patch : ready)
		{
			states.put(patch, new PatchState(status, 0));
		}
		return RunPlan.of(List.of(FarmLocation.FARMING_GUILD), states, Set.of(), Set.of(), Set.of(),
			new RunPlan.Options(preset, false, false, 99), Carried.NOTHING, null);
	}

	@Test
	public void theDefaultsAreAHerbRunAndATreeRun()
	{
		assertEquals(List.of(GUILD_HERB), Presets.HERBS.anchors(FarmLocation.FARMING_GUILD));
		assertEquals(List.of(GUILD_TREE, GUILD_FRUIT_TREE), Presets.TREES.anchors(FarmLocation.FARMING_GUILD));
		assertFalse(Presets.HERBS.includesTrees());
		assertTrue(Presets.TREES.includesTrees());
	}

	@Test
	public void aRunCanVisitForHerbsAndTreesAlike()
	{
		RunPreset both = Presets.HERBS.withRole(PatchType.TREE, PatchRole.VISIT);

		assertEquals(List.of(GUILD_HERB, GUILD_TREE), both.anchors(FarmLocation.FARMING_GUILD));
		assertEquals(Set.of(GUILD_HERB, GUILD_TREE), plan(both, PatchStatus.READY, GUILD_HERB, GUILD_TREE).getSteps().keySet());
		// Trees and herbs together take the tree run's order, so the trees, which take longest, go in
		// first, with the herb locations after
		List<FarmLocation> order = both.locations();
		assertEquals(FarmLocation.GNOME_STRONGHOLD, order.get(0));
		assertTrue(order.indexOf(FarmLocation.LUMBRIDGE) < order.indexOf(FarmLocation.FALADOR));
		// Trees only tended while there leave a herb run's order alone
		assertEquals(FarmLocation.FALADOR, Presets.HERBS.withRole(PatchType.TREE, PatchRole.TEND).locations().get(0));
	}

	@Test
	public void aKindOfPatchCanBeLeftOutAtOneLocation()
	{
		RunPreset noGuildFruitTree = Presets.TREES.withExcluded(FarmLocation.FARMING_GUILD, PatchType.FRUIT_TREE, true);

		assertEquals(List.of(GUILD_TREE), noGuildFruitTree.anchors(FarmLocation.FARMING_GUILD));
		assertEquals(Set.of(GUILD_TREE), plan(noGuildFruitTree, PatchStatus.CHECK_HEALTH, GUILD_TREE, GUILD_FRUIT_TREE).getSteps().keySet());
		// Only there
		assertEquals(PatchRole.VISIT, noGuildFruitTree.role(FarmLocation.CATHERBY_ORCHARD.patches(PatchType.FRUIT_TREE).get(0)));
		assertEquals(Presets.TREES, noGuildFruitTree.withExcluded(FarmLocation.FARMING_GUILD, PatchType.FRUIT_TREE, false));
	}

	@Test
	public void flowersVisitedForAreAnchorsButTendedOnesAreNot()
	{
		RunPreset tend = Presets.HERBS.withRole(PatchType.FLOWER, PatchRole.TEND);
		RunPreset visit = Presets.HERBS.withRole(PatchType.FLOWER, PatchRole.VISIT);

		assertEquals(List.of(GUILD_HERB), tend.anchors(FarmLocation.FARMING_GUILD));
		assertTrue(visit.anchors(FarmLocation.FARMING_GUILD).contains(GUILD_FLOWER));
		// Tended flowers need seeds; ones visited for are planned whatever is carried
		assertNull(plan(tend, PatchStatus.READY, GUILD_FLOWER).getSteps().get(GUILD_FLOWER));
		assertEquals(Step.HARVEST, plan(visit, PatchStatus.READY, GUILD_FLOWER).getSteps().get(GUILD_FLOWER));
	}

	@Test
	public void aDisabledLocationIsRememberedPerPreset()
	{
		RunPreset withoutGuild = Presets.HERBS.withLocationEnabled(FarmLocation.FARMING_GUILD, false);

		assertFalse(withoutGuild.isEnabled(FarmLocation.FARMING_GUILD));
		assertTrue(Presets.TREES.isEnabled(FarmLocation.FARMING_GUILD));
		assertEquals(Presets.HERBS, withoutGuild.withLocationEnabled(FarmLocation.FARMING_GUILD, true));
	}

	@Test
	public void presetsAreSavedAndReadBack()
	{
		RunPreset custom = Presets.HERBS.withId("custom-1").withName("Everything")
			.withRole(PatchType.TREE, PatchRole.VISIT)
			.withRole(PatchType.FLOWER, PatchRole.TEND)
			.withLocationEnabled(FarmLocation.WEISS, false)
			.withExcluded(FarmLocation.FARMING_GUILD, PatchType.TREE, true)
			.withRole(PatchType.CALQUAT, PatchRole.VISIT)
			.withGraceful(true)
			.withNoteHerbs(true)
			.withNoteAllotmentsAndFlowers(true)
			.withSpellbook(Spellbook.ARCEUUS)
			.withResurrect(ResurrectCrops.Mode.REMIND);

		assertEquals(custom, PresetStore.roundTrip(new Gson(), custom));
	}

	@Test
	public void presetsSavedBeforeSpellbooksReadAsAnySpellbookWithoutTheSpell()
	{
		RunPreset old = PresetStore.fromJson(new Gson(), "{\"id\":\"herb\",\"name\":\"Herb run\",\"roles\":{\"HERB\":\"VISIT\"}}");
		assertEquals(Spellbook.ANY, old.getSpellbook());
		assertEquals(ResurrectCrops.Mode.OFF, old.getResurrect());

		// And a later version's choice this one doesn't know is read the same way
		RunPreset later = PresetStore.fromJson(new Gson(), "{\"id\":\"herb\",\"spellbook\":\"NECROMANCY\",\"resurrect\":\"ALWAYS\"}");
		assertEquals(Spellbook.ANY, later.getSpellbook());
		assertEquals(ResurrectCrops.Mode.OFF, later.getResurrect());
	}

	@Test
	public void bringingTheRunesForResurrectCropsAsksForArceuus()
	{
		RunPreset bring = Presets.HERBS.withResurrect(ResurrectCrops.Mode.BRING);
		assertEquals(Spellbook.ARCEUUS, bring.wantedSpellbook(78));
		// Without the Magic level the spell is left out, and so is the spellbook it takes
		assertEquals(null, bring.wantedSpellbook(77));
		assertFalse(bring.usesResurrect(77));
		// Only reminding doesn't ask for a spellbook before the run
		assertEquals(null, Presets.HERBS.withResurrect(ResurrectCrops.Mode.REMIND).wantedSpellbook(99));
		// The run's own spellbook comes first
		assertEquals(Spellbook.LUNAR, bring.withSpellbook(Spellbook.LUNAR).wantedSpellbook(99));
	}

	@Test
	public void optionsFollowThePreset()
	{
		assertFalse(RunOption.PROTECT.appliesTo(Presets.HERBS));
		assertTrue(RunOption.PROTECT.appliesTo(Presets.TREES));
		assertTrue(RunOption.GRACEFUL.isOn(RunOption.GRACEFUL.set(Presets.HERBS, true)));
		assertTrue(RunOption.NOTE_HERBS.appliesTo(Presets.HERBS));
		assertFalse(RunOption.NOTE_HERBS.appliesTo(Presets.TREES));
		assertTrue(RunOption.NOTE_HERBS.isOn(RunOption.NOTE_HERBS.set(Presets.HERBS, true)));
		assertFalse(RunOption.NOTE_ALLOTMENTS_AND_FLOWERS.appliesTo(Presets.HERBS));
		assertTrue(RunOption.NOTE_ALLOTMENTS_AND_FLOWERS.appliesTo(Presets.herbs(true, false)));

		// Allotments and flowers are noted only with their own option, as their produce may go to the compost bin
		RunPreset all = Presets.herbs(true, true).withNoteHerbs(true);
		assertEquals(Set.of(PatchType.HERB), all.notedTypes());
		assertEquals(Set.of(PatchType.HERB, PatchType.ALLOTMENT, PatchType.FLOWER),
			all.withNoteAllotmentsAndFlowers(true).notedTypes());
	}

	@Test
	public void underwaterStopsAreReachedFromTheirEntranceOnAnyLevel()
	{
		RunPreset coral = Presets.only(PatchType.CORAL);
		// Routes end at the Great Conch's steps, not underwater where Shortest Path can't plan to
		assertEquals(new WorldPoint(3271, 2463, 0), coral.pointFor(FarmLocation.CORAL_NURSERIES));
		assertEquals(new WorldPoint(3734, 3893, 0),
			Presets.only(PatchType.SEAWEED).pointFor(FarmLocation.FOSSIL_ISLAND_UNDERWATER));
		// The player counts as there whichever level the game puts them on
		assertTrue(FarmLocation.FOSSIL_ISLAND_UNDERWATER.isNear(new WorldPoint(3732, 10270, 1), 0));
		assertTrue(FarmLocation.CORAL_NURSERIES.isNear(new WorldPoint(3290, 8866, 1), 0));
		// Elsewhere levels still count
		assertFalse(FarmLocation.FALADOR.isNear(new WorldPoint(3058, 3311, 1), 0));
	}
}
