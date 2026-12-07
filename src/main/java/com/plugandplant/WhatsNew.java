package com.plugandplant;

import java.util.List;

/**
 * What the side panel's "What's new" card says, until the player dismisses it.
 */
final class WhatsNew
{
	/**
	 * Change it along with {@link #LINES}, so the card shows again for those who dismissed the last one.
	 */
	static final String ID = "2026-12-07";

	static final List<String> LINES = List.of(
		"Each run picks its own stop order under Locations. Choose \"My order\" and move the locations with the arrows.",
		"The hardwood patch at Anglers' Retreat, once you've built the rowboat at Corsair Cove.",
		"Kastori's flower patch.",
		"In the wiki guides' order, a run with trees does the trees first.",
		"A setting to hide the bank button.");

	private WhatsNew()
	{
	}
}
