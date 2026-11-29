package com.plugandplant;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;

/**
 * The Arceuus spell that brings a dead crop back to life. It works half the time at the level it
 * takes and three times in four at 99; when it fails the game clears the patch. A crop can only be
 * brought back once.
 */
final class ResurrectCrops
{
	static final int MAGIC_LEVEL = 78;

	/**
	 * Rune id to the amount one cast takes.
	 */
	static final Map<Integer, Integer> RUNES = Map.of(
		ItemID.EARTHRUNE, 25,
		ItemID.BLOODRUNE, 8,
		ItemID.NATURERUNE, 12,
		ItemID.SOULRUNE, 8);

	/**
	 * What the game says when the spell is cast on a crop it has already brought back once.
	 */
	static final String ALREADY_RESURRECTED = "You already resurrected these crops once";

	/**
	 * Whether a run brings the runes for the spell, or only says when it could save a patch.
	 */
	@Getter
	@RequiredArgsConstructor
	enum Mode
	{
		OFF("Off"),
		/**
		 * At a dead patch, say the spell could save it, and show the runes in the bank filter.
		 */
		REMIND("Remind me"),
		/**
		 * Bring the runes on every run, to cast at any dead patch.
		 */
		BRING("Bring runes");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	private ResurrectCrops()
	{
	}

	/**
	 * The items to show in the bank for the spell: its runes, the rune pouches that hold them, and
	 * the staves and tome that stand in for its earth runes.
	 */
	static List<Integer> bankItemIds()
	{
		Set<Integer> ids = new LinkedHashSet<>(RUNES.keySet());
		ids.addAll(Teleport.RUNE_POUCHES);
		ids.addAll(Runes.suppliersOf(ItemID.EARTHRUNE));
		return List.copyOf(ids);
	}
}
