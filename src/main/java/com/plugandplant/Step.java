package com.plugandplant;

import java.awt.Color;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The next thing to do at a patch.
 */
@Getter
@RequiredArgsConstructor
public enum Step
{
	/**
	 * Go to a patch Time Tracking has no data for, so it sees what is there.
	 */
	LOOK("Look at patch", new Color(0xC8, 0xC8, 0xC8)),
	HARVEST("Harvest", new Color(0x4C, 0xD9, 0x64)),
	CHECK_HEALTH("Check health", new Color(0x4C, 0xD9, 0x64)),
	/**
	 * Take down a grown tree: chop it, or pay the gardener to.
	 */
	REMOVE("Remove", new Color(0xB0, 0x8C, 0xF0)),
	DIG("Dig up", new Color(0xE0, 0x5A, 0x4E)),
	CLEAR("Clear", new Color(0xE0, 0x5A, 0x4E)),
	/**
	 * Cast Resurrect Crops on a dead patch.
	 */
	RESURRECT("Resurrect", new Color(0x9B, 0x59, 0xD0)),
	CURE("Cure", new Color(0xE0, 0x5A, 0x4E)),
	RAKE("Rake", new Color(0xE6, 0xC8, 0x3C)),
	COMPOST("Compost", new Color(0xD9, 0x8E, 0x3A)),
	PLANT("Plant", new Color(0x4C, 0xC3, 0xF0)),
	/**
	 * Put what the player carries to compost into a compost bin.
	 */
	FILL("Fill", new Color(0xB5, 0x8B, 0x5A)),
	/**
	 * Close a full compost bin, so it starts to rot.
	 */
	CLOSE("Close", new Color(0xB5, 0x8B, 0x5A)),
	/**
	 * Pay the gardener to protect a newly planted tree.
	 */
	PAY("Pay", new Color(0xFF, 0x6E, 0xC7)),
	/**
	 * Use harvested produce on the tool leprechaun to note it.
	 */
	NOTE("Note produce", new Color(0x2E, 0xC4, 0xA6));

	private final String label;
	private final Color color;
}
