package com.plugandplant;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PatchDecoderTest
{
	// 1,000,000 is 400 seconds into both a 20 and a 10 minute growth tick, which started at 999,600
	private static final long SEEN_AT = 1_000_000;
	private static final long SEEN_TICK = 999_600;
	private static final long MINUTE = 60;

	private static final int GROWING = 0;
	private static final int HARVESTABLE = 1;
	private static final int DISEASED = 2;
	private static final int DEAD = 3;
	private static final int WEEDS = 4;
	private static final int RAKED = 5;
	private static final int UNUSED = 6;
	/**
	 * Every herb varbit range from Time Tracking's PatchImplementation.HERB: {first, last, kind}.
	 * Herbs have four growing values, so a growing range's first value has four growth ticks to go.
	 */
	private static final int[][] HERB_RANGES = {
		{0, 2, WEEDS}, {3, 3, RAKED},
		{4, 7, GROWING}, {8, 10, HARVESTABLE},
		{11, 14, GROWING}, {15, 17, HARVESTABLE},
		{18, 21, GROWING}, {22, 24, HARVESTABLE},
		{25, 28, GROWING}, {29, 31, HARVESTABLE},
		{32, 35, GROWING}, {36, 38, HARVESTABLE},
		{39, 42, GROWING}, {43, 45, HARVESTABLE},
		{46, 49, GROWING}, {50, 52, HARVESTABLE},
		{53, 56, GROWING}, {57, 59, HARVESTABLE},
		{60, 63, GROWING}, {64, 66, HARVESTABLE},
		{67, 67, WEEDS},
		{68, 71, GROWING}, {72, 74, HARVESTABLE},
		{75, 78, GROWING}, {79, 81, HARVESTABLE},
		{82, 85, GROWING}, {86, 88, HARVESTABLE},
		{89, 92, GROWING}, {93, 95, HARVESTABLE},
		{96, 99, GROWING}, {100, 102, HARVESTABLE},
		{103, 106, GROWING}, {107, 109, HARVESTABLE},
		{110, 127, UNUSED},
		{128, 169, DISEASED},
		{170, 172, DEAD},
		{173, 175, DISEASED},
		{176, 191, WEEDS},
		{192, 195, GROWING}, {196, 197, HARVESTABLE},
		{198, 200, DISEASED},
		{201, 203, DEAD},
		{204, 219, WEEDS},
		{220, 220, UNUSED},
		{221, 255, WEEDS},
	};

	@Test
	public void everyHerbVarbitValueDecodesAsTimeTrackingDoes()
	{
		int next = 0;
		for (int[] range : HERB_RANGES)
		{
			assertEquals("ranges must be contiguous", next, range[0]);
			for (int value = range[0]; value <= range[1]; value++)
			{
				PatchState state = predict(PatchType.HERB, value + ":" + SEEN_AT, SEEN_AT);
				String message = "value " + value;
				if (range[2] == GROWING)
				{
					int ticksLeft = 4 - (value - range[0]);
					assertEquals(message, new PatchState(PatchStatus.GROWING, SEEN_TICK + ticksLeft * 20 * MINUTE), state);
				}
				else
				{
					assertEquals(message, new PatchState(expectedStatus(range[2]), 0), state);
				}
			}
			next = range[1] + 1;
		}
		assertEquals(256, next);
	}

	private static PatchStatus expectedStatus(int kind)
	{
		switch (kind)
		{
			case HARVESTABLE:
				return PatchStatus.READY;
			case DISEASED:
				return PatchStatus.DISEASED;
			case DEAD:
				return PatchStatus.DEAD;
			case WEEDS:
				return PatchStatus.WEEDS;
			case RAKED:
				return PatchStatus.EMPTY;
			default:
				return PatchStatus.UNKNOWN;
		}
	}

	@Test
	public void growingCropTurnsReadyAtItsLastGrowthTick()
	{
		long readyAt = SEEN_TICK + 4 * 20 * MINUTE;
		// 32 is a ranarr at growth stage 0
		assertEquals(new PatchState(PatchStatus.GROWING, readyAt), predict(PatchType.HERB, "32:" + SEEN_AT, readyAt - 1));
		assertEquals(new PatchState(PatchStatus.READY, 0), predict(PatchType.HERB, "32:" + SEEN_AT, readyAt));
	}

	@Test
	public void allotmentsGrowInTenMinuteTicksAndCropsDifferInStages()
	{
		// 6 is a freshly planted potato, which has four growth ticks to go
		assertEquals(new PatchState(PatchStatus.GROWING, SEEN_TICK + 4 * 10 * MINUTE), predict(PatchType.ALLOTMENT, "6:" + SEEN_AT, SEEN_AT));
		// 52 is a freshly planted watermelon, which has eight
		assertEquals(new PatchState(PatchStatus.GROWING, SEEN_TICK + 8 * 10 * MINUTE), predict(PatchType.ALLOTMENT, "52:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.GROWING, SEEN_TICK + 10 * MINUTE), predict(PatchType.ALLOTMENT, "59:" + SEEN_AT, SEEN_AT));

		assertEquals(PatchStatus.READY, predict(PatchType.ALLOTMENT, "10:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.READY, predict(PatchType.ALLOTMENT, "60:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DISEASED, predict(PatchType.ALLOTMENT, "181:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DEAD, predict(PatchType.ALLOTMENT, "245:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.WEEDS, predict(PatchType.ALLOTMENT, "0:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.EMPTY, predict(PatchType.ALLOTMENT, "3:" + SEEN_AT, SEEN_AT).getStatus());
	}

	@Test
	public void flowersGrowInFiveMinuteTicks()
	{
		// 1,000,000 is 100 seconds into a 5 minute growth tick that started at 999,900; 8 is a freshly planted marigold
		assertEquals(new PatchState(PatchStatus.GROWING, 999_900 + 4 * 5 * MINUTE), predict(PatchType.FLOWER, "8:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchStatus.READY, predict(PatchType.FLOWER, "12:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DISEASED, predict(PatchType.FLOWER, "137:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DEAD, predict(PatchType.FLOWER, "201:" + SEEN_AT, SEEN_AT).getStatus());
	}

	@Test
	public void growthTicksShiftByTheAccountsTickOffset()
	{
		// A 5 minute offset moves every growth tick 300 seconds earlier
		PatchState state = PatchDecoder.predict(PatchType.HERB, "32:" + SEEN_AT, SEEN_AT, 20, 5);
		assertEquals(new PatchState(PatchStatus.GROWING, SEEN_TICK - 300 + 4 * 20 * MINUTE), state);
	}

	@Test
	public void tickOffsetTooImpreciseForTheCropIsIgnored()
	{
		PatchState state = PatchDecoder.predict(PatchType.HERB, "32:" + SEEN_AT, SEEN_AT, 5, 3);
		assertEquals(new PatchState(PatchStatus.GROWING, SEEN_TICK + 4 * 20 * MINUTE), state);
	}

	@Test
	public void missingOrMalformedDataIsUnknown()
	{
		assertEquals(PatchState.UNKNOWN, predict(PatchType.HERB, null, SEEN_AT));
		assertEquals(PatchState.UNKNOWN, predict(PatchType.HERB, "", SEEN_AT));
		assertEquals(PatchState.UNKNOWN, predict(PatchType.HERB, "32", SEEN_AT));
		assertEquals(PatchState.UNKNOWN, predict(PatchType.HERB, "x:y", SEEN_AT));
		assertEquals(PatchState.UNKNOWN, predict(PatchType.HERB, "32:0", SEEN_AT));
		assertEquals(PatchState.UNKNOWN, predict(PatchType.HERB, "256:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchState.UNKNOWN, predict(PatchType.HERB, "-1:" + SEEN_AT, SEEN_AT));
	}

	private static PatchState predict(PatchType type, String stored, long now)
	{
		return PatchDecoder.predict(type, stored, now, null, null);
	}

	@Test
	public void treeGrowsToItsHealthCheckThenStandsUntilRemoved()
	{
		// 1,000,000 is 1,600 seconds into a 40 minute growth tick that started at 998,400; 8 is a freshly planted oak
		long treeTick = 998_400;
		assertEquals(new PatchState(PatchStatus.GROWING, treeTick + 4 * 40 * MINUTE, Sapling.OAK),
			predict(PatchType.TREE, "8:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.OAK),
			predict(PatchType.TREE, "8:" + SEEN_AT, treeTick + 4 * 40 * MINUTE));
		assertEquals(new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.OAK), predict(PatchType.TREE, "12:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.GROWN, 0, Sapling.OAK), predict(PatchType.TREE, "13:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.STUMP, 0, Sapling.OAK), predict(PatchType.TREE, "14:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.MAGIC), predict(PatchType.TREE, "60:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchStatus.DISEASED, predict(PatchType.TREE, "113:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DEAD, predict(PatchType.TREE, "177:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(new PatchState(PatchStatus.WEEDS, 0), predict(PatchType.TREE, "0:" + SEEN_AT, SEEN_AT));
	}

	@Test
	public void fruitTreeWithFruitCountsAsGrown()
	{
		// 34 is an apple tree waiting for its health check; 14 to 20 are apple trees with 0 to 6 apples
		assertEquals(new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.APPLE), predict(PatchType.FRUIT_TREE, "34:" + SEEN_AT, SEEN_AT));
		for (int value = 14; value <= 20; value++)
		{
			assertEquals(new PatchState(PatchStatus.GROWN, 0, Sapling.APPLE), predict(PatchType.FRUIT_TREE, value + ":" + SEEN_AT, SEEN_AT));
		}
		assertEquals(new PatchState(PatchStatus.STUMP, 0, Sapling.APPLE), predict(PatchType.FRUIT_TREE, "33:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.DRAGONFRUIT), predict(PatchType.FRUIT_TREE, "253:" + SEEN_AT, SEEN_AT));
		// A fruit tree takes six 160 minute ticks
		assertEquals(PatchStatus.GROWING, predict(PatchType.FRUIT_TREE, "8:" + SEEN_AT, SEEN_AT).getStatus());
	}

	@Test
	public void growingPatchIsDescribedWithTheTimeLeft()
	{
		assertEquals("Growing, 1h 20m", PlugAndPlantPlugin.describe(new PatchState(PatchStatus.GROWING, SEEN_AT + 80 * MINUTE), SEEN_AT));
		assertEquals("Growing, 1m", PlugAndPlantPlugin.describe(new PatchState(PatchStatus.GROWING, SEEN_AT + 5), SEEN_AT));
		assertEquals("Check health", PlugAndPlantPlugin.describe(new PatchState(PatchStatus.CHECK_HEALTH, 0), SEEN_AT));
	}

	private static PatchState decode(PatchType type, int value)
	{
		return PatchDecoder.predict(type, value + ":" + SEEN_AT, SEEN_AT, null, null);
	}

	@Test
	public void specialTreesDecodeWhatIsLeftToDoWithThem()
	{
		// A spirit tree that has had its health checked stands there, fully grown
		assertEquals(new PatchState(PatchStatus.GROWN, 0, Sapling.SPIRIT_TREE), decode(PatchType.SPIRIT_TREE, 20));
		assertEquals(new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.SPIRIT_TREE), decode(PatchType.SPIRIT_TREE, 44));
		// Celastrus bark and crystal shards are harvested; a stripped celastrus is taken down after
		assertEquals(new PatchState(PatchStatus.READY, 0, Sapling.CELASTRUS), decode(PatchType.CELASTRUS, 14));
		assertEquals(new PatchState(PatchStatus.GROWN, 0, Sapling.CELASTRUS), decode(PatchType.CELASTRUS, 17));
		assertEquals(new PatchState(PatchStatus.STUMP, 0, Sapling.CELASTRUS), decode(PatchType.CELASTRUS, 28));
		assertEquals(new PatchState(PatchStatus.READY, 0, Sapling.CRYSTAL_TREE), decode(PatchType.CRYSTAL_TREE, 15));
		// A calquat with fruit on it is grown, like a fruit tree
		assertEquals(new PatchState(PatchStatus.GROWN, 0, Sapling.CALQUAT), decode(PatchType.CALQUAT, 12));
		assertEquals(PatchStatus.EMPTY, decode(PatchType.REDWOOD, 3).getStatus());

		// A teak sapling just planted has seven growth ticks of 640 minutes to go
		PatchState teak = decode(PatchType.HARDWOOD_TREE, 8);
		assertEquals(PatchStatus.GROWING, teak.getStatus());
		assertEquals(Sapling.TEAK, teak.getCrop());
		assertEquals(PatchDecoder.tickTime(640, 7, SEEN_AT, null, null), teak.getReadyAt());
		assertEquals(Sapling.MAHOGANY, decode(PatchType.HARDWOOD_TREE, 30).getCrop());
	}

	@Test
	public void mushroomsAndBelladonnaDecodeAsTimeTrackingDoes()
	{
		// 998,400 starts both a 40 and an 80 minute growth tick; 4 is freshly planted in both patches
		long tick = 998_400;
		assertEquals(new PatchState(PatchStatus.GROWING, tick + 6 * 40 * MINUTE), predict(PatchType.MUSHROOM, "4:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchStatus.READY, predict(PatchType.MUSHROOM, "4:" + SEEN_AT, tick + 6 * 40 * MINUTE).getStatus());
		assertEquals(PatchStatus.READY, predict(PatchType.MUSHROOM, "15:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DISEASED, predict(PatchType.MUSHROOM, "16:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DEAD, predict(PatchType.MUSHROOM, "25:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.EMPTY, predict(PatchType.MUSHROOM, "3:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.WEEDS, predict(PatchType.MUSHROOM, "26:" + SEEN_AT, SEEN_AT).getStatus());

		assertEquals(new PatchState(PatchStatus.GROWING, tick + 4 * 80 * MINUTE), predict(PatchType.BELLADONNA, "4:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchStatus.READY, predict(PatchType.BELLADONNA, "8:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DISEASED, predict(PatchType.BELLADONNA, "9:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DEAD, predict(PatchType.BELLADONNA, "14:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.WEEDS, predict(PatchType.BELLADONNA, "15:" + SEEN_AT, SEEN_AT).getStatus());
	}

	@Test
	public void cactiGrowToTheirHealthCheckAtTheirOwnPace()
	{
		// A cactus grows in 80 minute ticks from 8, a potato cactus in 10 minute ticks from 32
		long cactusTick = 998_400;
		assertEquals(new PatchState(PatchStatus.GROWING, cactusTick + 7 * 80 * MINUTE, Sapling.CACTUS),
			predict(PatchType.CACTUS, "8:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.CACTUS),
			predict(PatchType.CACTUS, "8:" + SEEN_AT, cactusTick + 7 * 80 * MINUTE));
		assertEquals(new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.CACTUS), predict(PatchType.CACTUS, "31:" + SEEN_AT, SEEN_AT));
		// Checked, it stands with its spines until cleared
		assertEquals(new PatchState(PatchStatus.GROWN, 0, Sapling.CACTUS), predict(PatchType.CACTUS, "15:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.GROWN, 0, Sapling.CACTUS), predict(PatchType.CACTUS, "18:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchStatus.DISEASED, predict(PatchType.CACTUS, "19:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DEAD, predict(PatchType.CACTUS, "30:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.WEEDS, predict(PatchType.CACTUS, "4:" + SEEN_AT, SEEN_AT).getStatus());

		assertEquals(new PatchState(PatchStatus.GROWING, SEEN_TICK + 7 * 10 * MINUTE, Sapling.POTATO_CACTUS),
			predict(PatchType.CACTUS, "32:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.POTATO_CACTUS), predict(PatchType.CACTUS, "58:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.GROWN, 0, Sapling.POTATO_CACTUS), predict(PatchType.CACTUS, "39:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchStatus.DEAD, predict(PatchType.CACTUS, "57:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.WEEDS, predict(PatchType.CACTUS, "59:" + SEEN_AT, SEEN_AT).getStatus());
	}

	@Test
	public void compostBinsDecodeAsTimeTrackingDoes()
	{
		FarmPatch bin = FarmLocation.FALADOR.patches(PatchType.COMPOST_BIN).get(0);
		FarmPatch bigBin = FarmLocation.FARMING_GUILD.patches(PatchType.COMPOST_BIN).get(0);
		assertEquals(15, bin.binCapacity());
		assertEquals(30, bigBin.binCapacity());

		assertEquals(PatchStatus.BIN_EMPTY, predict(bin, 0).getStatus());
		assertEquals(PatchStatus.FILLING, predict(bin, 5).getStatus());
		assertEquals(PatchStatus.FULL, predict(bin, 15).getStatus());
		assertEquals(PatchStatus.FULL, predict(bin, 47).getStatus());
		// 998,400 starts a 40 minute tick; 31 is a bin just closed, with two ticks to rot
		assertEquals(new PatchState(PatchStatus.GROWING, 998_400 + 2 * 40 * MINUTE), predict(bin, 31));
		assertEquals(PatchStatus.READY, predict(bin, 94).getStatus());
		assertEquals(PatchStatus.READY, predict(bin, 20).getStatus());
		assertEquals(PatchStatus.READY, predict(bin, 176).getStatus());
		assertEquals(PatchStatus.UNKNOWN, predict(bin, 200).getStatus());

		// The big bin is only full at 30
		assertEquals(PatchStatus.FILLING, predict(bigBin, 15).getStatus());
		assertEquals(PatchStatus.FULL, predict(bigBin, 77).getStatus());
		assertEquals(PatchStatus.READY, predict(bigBin, 93).getStatus());
		assertEquals(new PatchState(PatchStatus.GROWING, 998_400 + 2 * 40 * MINUTE), predict(bigBin, 97));
	}

	private static PatchState predict(FarmPatch patch, int value)
	{
		return PatchDecoder.predict(patch.getType(), patch.stateTable(), value + ":" + SEEN_AT, SEEN_AT, null, null);
	}

	@Test
	public void seaweedAndCoralDecodeAsTimeTrackingDoes()
	{
		// Seaweed grows in 10 minute ticks
		assertEquals(new PatchState(PatchStatus.GROWING, SEEN_TICK + 4 * 10 * MINUTE, Sapling.SEAWEED),
			predict(PatchType.SEAWEED, "4:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.READY, 0, Sapling.SEAWEED), predict(PatchType.SEAWEED, "8:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchStatus.EMPTY, predict(PatchType.SEAWEED, "3:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DISEASED, predict(PatchType.SEAWEED, "11:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DEAD, predict(PatchType.SEAWEED, "16:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.WEEDS, predict(PatchType.SEAWEED, "17:" + SEEN_AT, SEEN_AT).getStatus());

		// Coral in 40 minute ticks, and an empty nursery is never overgrown
		long tick = 998_400;
		assertEquals(new PatchState(PatchStatus.EMPTY, 0), predict(PatchType.CORAL, "0:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.EMPTY, 0), predict(PatchType.CORAL, "37:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.GROWING, tick + 4 * 40 * MINUTE, Sapling.ELKHORN_CORAL),
			predict(PatchType.CORAL, "4:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.READY, 0, Sapling.ELKHORN_CORAL), predict(PatchType.CORAL, "8:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.GROWING, tick + 4 * 40 * MINUTE, Sapling.PILLAR_CORAL),
			predict(PatchType.CORAL, "15:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.READY, 0, Sapling.UMBRAL_CORAL), predict(PatchType.CORAL, "30:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchStatus.DISEASED, predict(PatchType.CORAL, "31:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DEAD, predict(PatchType.CORAL, "36:" + SEEN_AT, SEEN_AT).getStatus());
	}

	@Test
	public void hopsBushesAndVinesDecodeAsTimeTrackingDoes()
	{
		// Hops grow in 10 minute ticks, flax, hemp and cotton in 20
		assertEquals(new PatchState(PatchStatus.GROWING, SEEN_TICK + 4 * 10 * MINUTE, Sapling.HAMMERSTONE),
			predict(PatchType.HOPS, "4:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.GROWING, SEEN_TICK + 3 * 20 * MINUTE, Sapling.FLAX),
			predict(PatchType.HOPS, "96:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.READY, 0, Sapling.HAMMERSTONE), predict(PatchType.HOPS, "8:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchStatus.DISEASED, predict(PatchType.HOPS, "11:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DEAD, predict(PatchType.HOPS, "139:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.EMPTY, predict(PatchType.HOPS, "3:" + SEEN_AT, SEEN_AT).getStatus());

		// A bush grows to its health check, then stands with its berries until dug up
		assertEquals(new PatchState(PatchStatus.GROWING, SEEN_TICK + 5 * 20 * MINUTE, Sapling.REDBERRY),
			predict(PatchType.BUSH, "5:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.CHECK_HEALTH, 0, Sapling.REDBERRY), predict(PatchType.BUSH, "250:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.GROWN, 0, Sapling.REDBERRY), predict(PatchType.BUSH, "10:" + SEEN_AT, SEEN_AT));
		assertEquals(new PatchState(PatchStatus.GROWN, 0, Sapling.POISON_IVY), predict(PatchType.BUSH, "205:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchStatus.DISEASED, predict(PatchType.BUSH, "70:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.DEAD, predict(PatchType.BUSH, "134:" + SEEN_AT, SEEN_AT).getStatus());

		// A vine grows in 5 minute ticks, from 999,900, to its health check
		assertEquals(PatchStatus.EMPTY, predict(PatchType.GRAPES, "0:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.EMPTY, predict(PatchType.GRAPES, "1:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(new PatchState(PatchStatus.GROWING, 999_900 + 7 * 5 * MINUTE), predict(PatchType.GRAPES, "2:" + SEEN_AT, SEEN_AT));
		assertEquals(PatchStatus.CHECK_HEALTH, predict(PatchType.GRAPES, "10:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.READY, predict(PatchType.GRAPES, "15:" + SEEN_AT, SEEN_AT).getStatus());
		assertEquals(PatchStatus.UNKNOWN, predict(PatchType.GRAPES, "16:" + SEEN_AT, SEEN_AT).getStatus());
	}
}
