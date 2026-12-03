package com.plugandplant;

import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;

@Getter
@RequiredArgsConstructor
public enum PatchType
{
	HERB("Herbs", "Herb patch", "Herb seeds", 20, PatchStateTables.HERB, null, 1, RunItems.HERB_SEEDS, List.of(), 1),
	ALLOTMENT("Allotments", "Allotment", "Allotment seeds", 10, PatchStateTables.ALLOTMENT, null, 3, RunItems.ALLOTMENT_SEEDS,
		List.of(), 1),
	FLOWER("Flowers", "Flower patch", "Flower seeds", 5, PatchStateTables.FLOWER, null, 1, RunItems.FLOWER_SEEDS, List.of(), 1),
	TREE("Trees", "Tree patch", "Tree saplings", 40, PatchStateTables.TREE, PatchStateTables.TREE_CROPS, 1,
		RunItems.TREE_SAPLINGS, RunItems.TREE_SEEDS, 1),
	FRUIT_TREE("Fruit trees", "Fruit tree patch", "Fruit tree saplings", 160, PatchStateTables.FRUIT_TREE,
		PatchStateTables.FRUIT_TREE_CROPS, 1, RunItems.FRUIT_TREE_SAPLINGS, RunItems.FRUIT_TREE_SEEDS, 1),
	HARDWOOD_TREE("Hardwood trees", "Hardwood patch", "Hardwood saplings", 640, PatchStateTables.HARDWOOD_TREE,
		PatchStateTables.HARDWOOD_TREE_CROPS, 1, RunItems.HARDWOOD_SAPLINGS, RunItems.HARDWOOD_SEEDS, 35),
	CALQUAT("Calquats", "Calquat patch", "Calquat saplings", 160, PatchStateTables.CALQUAT, PatchStateTables.CALQUAT_CROPS,
		1, RunItems.CALQUAT_SAPLINGS, RunItems.CALQUAT_SEEDS, 72),
	SPIRIT_TREE("Spirit trees", "Spirit tree patch", "Spirit saplings", 320, PatchStateTables.SPIRIT_TREE,
		PatchStateTables.SPIRIT_TREE_CROPS, 1, RunItems.SPIRIT_SAPLINGS, RunItems.SPIRIT_SEEDS, 83),
	CELASTRUS("Celastrus", "Celastrus patch", "Celastrus saplings", 160, PatchStateTables.CELASTRUS,
		PatchStateTables.CELASTRUS_CROPS, 1, RunItems.CELASTRUS_SAPLINGS, RunItems.CELASTRUS_SEEDS, 85),
	REDWOOD("Redwoods", "Redwood patch", "Redwood saplings", 640, PatchStateTables.REDWOOD, PatchStateTables.REDWOOD_CROPS,
		1, RunItems.REDWOOD_SAPLINGS, RunItems.REDWOOD_SEEDS, 90),
	CRYSTAL_TREE("Crystal trees", "Crystal tree patch", "Crystal saplings", 80, PatchStateTables.CRYSTAL_TREE,
		PatchStateTables.CRYSTAL_TREE_CROPS, 1, RunItems.CRYSTAL_SAPLINGS, RunItems.CRYSTAL_SEEDS, 74),
	/**
	 * Hops, barley and the fibre crops; see {@link #seedsPerPatch(int)} and {@link #tickMinutes(int)}.
	 */
	HOPS("Hops", "Hops patch", "Hop seeds", 10, PatchStateTables.HOPS, PatchStateTables.HOPS_CROPS, 4,
		List.of(ItemID.BARLEY_SEED, ItemID.HAMMERSTONE_HOP_SEED, ItemID.ASGARNIAN_HOP_SEED, ItemID.JUTE_SEED,
			ItemID.YANILLIAN_HOP_SEED, ItemID.FLAX_SEED, ItemID.KRANDORIAN_HOP_SEED, ItemID.WILDBLOOD_HOP_SEED,
			ItemID.HEMP_SEED, ItemID.COTTON_SEED), List.of(), 3),
	/**
	 * A berry bush, which takes a health check and a gardener's payment like a tree.
	 */
	BUSH("Bushes", "Bush patch", "Bush seeds", 20, PatchStateTables.BUSH, PatchStateTables.BUSH_CROPS, 1,
		List.of(ItemID.REDBERRY_BUSH_SEED, ItemID.CADAVABERRY_BUSH_SEED, ItemID.DWELLBERRY_BUSH_SEED,
			ItemID.JANGERBERRY_BUSH_SEED, ItemID.WHITEBERRY_BUSH_SEED, ItemID.POISONIVY_BUSH_SEED), List.of(), 10),
	MUSHROOM("Mushrooms", "Mushroom patch", "Mushroom spores", 40, PatchStateTables.MUSHROOM, null, 1,
		List.of(ItemID.MUSHROOM_SEED), List.of(), 53),
	BELLADONNA("Belladonna", "Belladonna patch", "Belladonna seeds", 80, PatchStateTables.BELLADONNA, null, 1,
		List.of(ItemID.BELLADONNA_SEED), List.of(), 63),
	/**
	 * A cactus or a potato cactus, which take a health check and a gardener's payment like a tree.
	 */
	CACTUS("Cacti", "Cactus patch", "Cactus seeds", 80, PatchStateTables.CACTUS, PatchStateTables.CACTUS_CROPS, 1,
		List.of(ItemID.CACTUS_SEED, ItemID.POTATO_CACTUS_SEED), List.of(), 55),
	/**
	 * Giant seaweed, underwater off Fossil Island.
	 */
	SEAWEED("Seaweed", "Seaweed patch", "Seaweed spores", 10, PatchStateTables.SEAWEED, PatchStateTables.SEAWEED_CROPS, 1,
		List.of(ItemID.SEAWEED_SEED), List.of(), 23),
	/**
	 * Grown from a frag underwater at the Great Conch; it can't be composted, and a diseased one is pruned.
	 */
	CORAL("Coral", "Coral nursery", "Coral frags", 40, PatchStateTables.CORAL, PatchStateTables.CORAL_CROPS, 1,
		List.of(ItemID.CORAL_ELKHORN_FRAG, ItemID.CORAL_PILLAR_FRAG, ItemID.CORAL_UMBRAL_FRAG), List.of(), 28),
	/**
	 * A vine in the Hosidius Vinery: planted on soil treated with saltpetre, never composted, and kept
	 * from disease by Gallow for free.
	 */
	GRAPES("Grape vines", "Grape vine", "Grape seeds", 5, PatchStateTables.GRAPES, null, 1, List.of(ItemID.GRAPE_SEED),
		List.of(), 36),
	/**
	 * Filled with what the player brings to compost, closed to rot, and emptied into buckets. The
	 * Farming Guild's big bin has a table of its own; see {@link FarmPatch#stateTable()}.
	 */
	COMPOST_BIN("Compost bins", "Compost bin", "Compost", 40, PatchStateTables.COMPOST_BIN, null, 0, List.of(), List.of(), 1);

	/**
	 * What the side panel calls patches of this kind, such as "Fruit trees".
	 */
	private final String pluralName;
	/**
	 * What a patch of this kind is called when it is the only one at its location.
	 */
	private final String patchName;
	private final String seedLabel;
	/**
	 * Minutes between growth ticks; see {@link #tickMinutes(int)} for a patch whose crops differ.
	 */
	private final int tickMinutes;
	/**
	 * What each varbit value means; see {@link PatchStateTables}.
	 */
	private final int[] stateTable;
	/**
	 * Which tree or cactus grows at each varbit value, which decides the gardener's payment; null for
	 * patches without a gardener.
	 */
	@Nullable
	private final Sapling[] crops;
	private final int seedsPerPatch;
	/**
	 * Any of these can be planted, so the player picks what to grow.
	 */
	private final List<Integer> seeds;
	/**
	 * The seeds and unwatered seedlings that grow into this kind's saplings.
	 */
	private final List<Integer> saplingSeeds;
	/**
	 * The Farming level it takes to plant anything here; 1 for kinds whose lowest crop is low enough
	 * not to matter.
	 */
	private final int plantLevel;

	PatchGroup group()
	{
		switch (this)
		{
			case HERB:
			case ALLOTMENT:
			case FLOWER:
				return PatchGroup.HERB_RUN;
			case TREE:
			case FRUIT_TREE:
				return PatchGroup.TREES;
			case HOPS:
			case BUSH:
				return PatchGroup.HOPS_AND_BUSHES;
			case MUSHROOM:
			case BELLADONNA:
			case CACTUS:
			case SEAWEED:
			case CORAL:
			case GRAPES:
				return PatchGroup.EXOTIC;
			case COMPOST_BIN:
				return PatchGroup.COMPOST;
			default:
				return PatchGroup.SPECIAL_TREES;
		}
	}

	/**
	 * Whether the patch grows a tree from a sapling.
	 */
	boolean isTree()
	{
		return group() == PatchGroup.TREES || group() == PatchGroup.SPECIAL_TREES;
	}

	boolean isCompostBin()
	{
		return this == COMPOST_BIN;
	}

	/**
	 * Whether a diseased crop here is pruned with secateurs rather than cured with plant cure.
	 */
	boolean isPruned()
	{
		return isTree() || this == CORAL || this == BUSH;
	}

	/**
	 * Whether compost can go on the patch; coral nurseries can't be treated with it, and vines take
	 * saltpetre instead.
	 */
	boolean canBeComposted()
	{
		return this != CORAL && this != COMPOST_BIN && this != GRAPES;
	}

	/**
	 * How many of a seed a patch takes: three for jute, flax, hemp and cotton, four for hops and barley.
	 */
	int seedsPerPatch(int seed)
	{
		if (this == HOPS)
		{
			return seed == ItemID.JUTE_SEED || seed == ItemID.FLAX_SEED || seed == ItemID.HEMP_SEED || seed == ItemID.COTTON_SEED
				? 3 : 4;
		}
		return seedsPerPatch;
	}

	/**
	 * Whether the patch is one of the special tree patches, beyond trees and fruit trees.
	 */
	boolean isSpecialTree()
	{
		return group() == PatchGroup.SPECIAL_TREES;
	}

	/**
	 * Whether a gardener can be paid to protect what grows here; crystal trees can't get diseased.
	 */
	boolean isProtectable()
	{
		return crops != null && this != CRYSTAL_TREE;
	}

	/**
	 * Minutes between growth ticks for what the varbit value shows: a potato cactus grows faster than
	 * a cactus in the same patch.
	 */
	int tickMinutes(int varbitValue)
	{
		if (this == CACTUS && varbitValue >= PatchStateTables.POTATO_CACTUS_FIRST)
		{
			return 10;
		}
		if (this == HOPS)
		{
			Sapling crop = crops[varbitValue];
			return crop == Sapling.FLAX || crop == Sapling.HEMP || crop == Sapling.COTTON ? 20 : tickMinutes;
		}
		return tickMinutes;
	}

	/**
	 * What a crop is once it has finished growing: ready to harvest, or for a tree or cactus, waiting
	 * for its health check.
	 */
	PatchStatus grownStatus()
	{
		return isTree() || this == CACTUS || this == BUSH || this == GRAPES ? PatchStatus.CHECK_HEALTH : PatchStatus.READY;
	}

	/**
	 * Whether a grown tree here is taken down by paying the gardener (or chopping it). Calquats and
	 * spirit trees are cleared with a spade instead, and a crystal tree is gone once harvested.
	 */
	boolean isRemovedForCoins()
	{
		return isTree() && this != CALQUAT && this != SPIRIT_TREE && this != CRYSTAL_TREE;
	}

	/**
	 * What the patch yields that the tool leprechaun can note; nothing for trees.
	 */
	Set<Integer> produce()
	{
		switch (this)
		{
			case HERB:
				return RunItems.HERBS_TO_NOTE;
			case ALLOTMENT:
				return RunItems.ALLOTMENT_PRODUCE;
			case FLOWER:
				return RunItems.FLOWER_PRODUCE;
			default:
				return Set.of();
		}
	}

	/**
	 * What taking the crop takes: an axe for celastrus bark and crystal shards, nothing for mushrooms,
	 * belladonna, seaweed and coral, which are picked, and a spade for the rest.
	 */
	List<Integer> harvestItems()
	{
		switch (this)
		{
			case CELASTRUS:
			case CRYSTAL_TREE:
				return RunItems.AXES;
			case MUSHROOM:
			case BELLADONNA:
			case SEAWEED:
			case CORAL:
			case BUSH:
			case GRAPES:
				return List.of();
			case COMPOST_BIN:
				return RunItems.COMPOST_BIN_BUCKETS;
			default:
				return List.of(ItemID.SPADE);
		}
	}

	/**
	 * What taking down a grown tree here takes.
	 */
	List<Integer> removalItems()
	{
		return isRemovedForCoins() ? List.of(ItemID.COINS) : List.of(ItemID.SPADE);
	}
}
