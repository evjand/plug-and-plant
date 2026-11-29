package com.plugandplant;

import javax.annotation.Nullable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The spellbook a run is meant to be done on, which decides the teleport spells that can be cast.
 */
@Getter
@RequiredArgsConstructor
enum Spellbook
{
	/**
	 * Whatever the player is on; the checklist doesn't ask for one.
	 */
	ANY("Any spellbook", -1),
	STANDARD("Standard", 0),
	ANCIENT("Ancient", 1),
	LUNAR("Lunar", 2),
	ARCEUUS("Arceuus", 3);

	private final String label;
	/**
	 * The value of the game's spellbook varbit while on this spellbook.
	 */
	private final int varbitValue;

	/**
	 * The spellbook the game's varbit says the player is on, or null for one this version doesn't know.
	 */
	@Nullable
	static Spellbook fromVarbit(int value)
	{
		for (Spellbook spellbook : values())
		{
			if (spellbook != ANY && spellbook.varbitValue == value)
			{
				return spellbook;
			}
		}
		return null;
	}

	/**
	 * Whether a spell from this spellbook can be cast on a run meant for the other.
	 *
	 * @param runSpellbook the spellbook the run is meant for
	 */
	boolean castableOn(Spellbook runSpellbook)
	{
		return this == ANY || runSpellbook == ANY || this == runSpellbook;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
