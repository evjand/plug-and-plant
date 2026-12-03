package com.plugandplant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The headings the side panel lists the kinds of patch under.
 */
@Getter
@RequiredArgsConstructor
enum PatchGroup
{
	/**
	 * The herb patches, and the allotments and flower patch beside each.
	 */
	HERB_RUN("Herb run"),
	TREES("Trees"),
	SPECIAL_TREES("Special trees"),
	HOPS_AND_BUSHES("Hops & bushes"),
	/**
	 * Patches of their own, which the seed vault files under Exotic.
	 */
	EXOTIC("Exotic"),
	COMPOST("Compost");

	private final String label;
}
