/*
 * The tables in this file are derived from the Time Tracking plugin of RuneLite
 * (PatchImplementation and Produce), which is distributed under the following license:
 *
 * Copyright (c) 2018 Abex
 * Copyright (c) 2019 Abex
 * Copyright (c) 2018, NotFoxtrot <https://github.com/NotFoxtrot>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.plugandplant;

/**
 * What each value of a patch's varbit means, per kind of patch. Time Tracking keeps the classes that
 * interpret its saved data package-private, so its tables are mirrored here.
 *
 * An entry of zero or more is a healthy crop with that many growth ticks left before it is fully
 * grown. A negative entry is one of the constants below. For trees, the crop tables say which tree
 * is growing, which decides the gardener's payment.
 *
 * Two departures from Time Tracking, which only tells growing from done: a spirit tree whose health
 * has been checked is {@link #GROWN} rather than still growing, and celastrus bark and crystal tree
 * shards waiting to be taken are {@link #READY}, as taking them is what the visit is for.
 */
final class PatchStateTables
{
	static final int UNKNOWN = -1;
	/**
	 * Raked and ready to plant.
	 */
	static final int CLEAR = -2;
	static final int WEEDS = -3;
	static final int READY = -4;
	static final int DISEASED = -5;
	static final int DEAD = -6;
	/**
	 * A tree that has finished growing and waits for its health check.
	 */
	static final int CHECK_HEALTH = -7;
	/**
	 * A tree whose health has been checked, still standing.
	 */
	static final int GROWN = -8;
	static final int STUMP = -9;
	/**
	 * A compost bin with nothing in it.
	 */
	static final int BIN_EMPTY = -10;
	/**
	 * A compost bin with room for more.
	 */
	static final int FILLING = -11;
	/**
	 * A compost bin that is full and waits to be closed.
	 */
	static final int FULL = -12;

	private PatchStateTables()
	{
	}

	/**
	 * Growth tick: 20 minutes.
	 */
	static final int[] HERB = {
		-3, -3, -3, -2, 4, 3, 2, 1, -4, -4, -4, 4, 3, 2, 1, -4,
		-4, -4, 4, 3, 2, 1, -4, -4, -4, 4, 3, 2, 1, -4, -4, -4,
		4, 3, 2, 1, -4, -4, -4, 4, 3, 2, 1, -4, -4, -4, 4, 3,
		2, 1, -4, -4, -4, 4, 3, 2, 1, -4, -4, -4, 4, 3, 2, 1,
		-4, -4, -4, -3, 4, 3, 2, 1, -4, -4, -4, 4, 3, 2, 1, -4,
		-4, -4, 4, 3, 2, 1, -4, -4, -4, 4, 3, 2, 1, -4, -4, -4,
		4, 3, 2, 1, -4, -4, -4, 4, 3, 2, 1, -4, -4, -4, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5,
		-5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5,
		-5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -6, -6, -6, -5, -5, -5,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		4, 3, 2, 1, -4, -4, -5, -5, -5, -6, -6, -6, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -1, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
	};

	/**
	 * Growth tick: 10 minutes.
	 */
	static final int[] ALLOTMENT = {
		-3, -3, -3, -2, -3, -3, 4, 3, 2, 1, -4, -4, -4, 4, 3, 2,
		1, -4, -4, -4, 4, 3, 2, 1, -4, -4, -4, 4, 3, 2, 1, -4,
		-4, -4, 6, 5, 4, 3, 2, 1, -4, -4, -4, 6, 5, 4, 3, 2,
		1, -4, -4, -4, 8, 7, 6, 5, 4, 3, 2, 1, -4, -4, -4, 7,
		6, 5, 4, 3, 2, 1, 4, 3, 2, 1, -3, -3, -3, 4, 3, 2,
		1, -3, -3, -3, 4, 3, 2, 1, -3, -3, -3, 4, 3, 2, 1, -3,
		-3, -3, 6, 5, 4, 3, 2, 1, -3, -3, -3, 6, 5, 4, 3, 2,
		1, -3, -3, -3, 8, 7, 6, 5, 4, 3, 2, 1, -3, -3, -3, -3,
		7, 6, 5, 4, 3, 2, 1, -5, -5, -5, -4, -4, -4, -3, -5, -5,
		-5, -3, -3, -3, -3, -5, -5, -5, -3, -3, -3, -3, -5, -5, -5, -3,
		-3, -3, -3, -5, -5, -5, -5, -5, -3, -3, -3, -3, -5, -5, -5, -5,
		-5, -3, -3, -3, -3, -5, -5, -5, -5, -5, -5, -5, -3, -3, -3, -3,
		-3, -6, -6, -6, -5, -5, -5, -6, -6, -6, -5, -5, -5, -3, -6, -6,
		-6, -6, -6, -6, -3, -6, -6, -6, -3, -3, -3, -3, -6, -6, -6, -3,
		-3, -3, -3, -6, -6, -6, -6, -6, -3, -3, -3, -3, -6, -6, -6, -6,
		-6, -3, -3, -3, -3, -6, -6, -6, -6, -6, -6, -6, -3, -3, -3, -3,
	};

	/**
	 * Growth tick: 5 minutes.
	 */
	static final int[] FLOWER = {
		-3, -3, -3, -2, -3, -3, -3, -3, 4, 3, 2, 1, -4, 4, 3, 2,
		1, -4, 4, 3, 2, 1, -4, 4, 3, 2, 1, -4, 4, 3, 2, 1,
		-4, 1, 2, 3, 3, 4, 3, 2, 1, -4, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, 4, 3, 2, 1, -3, 4, 3, 2,
		1, -3, 4, 3, 2, 1, -3, 4, 3, 2, 1, -3, 4, 3, 2, 1,
		-3, -3, -3, -3, -3, 4, 3, 2, 1, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -5, -5, -5, -3, -3, -5, -5,
		-5, -3, -3, -5, -5, -5, -3, -3, -5, -5, -5, -3, -3, -5, -5, -5,
		-3, -3, -3, -3, -3, -3, -5, -5, -5, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -6, -6, -6, -6, -3, -6, -6,
		-6, -6, -3, -6, -6, -6, -6, -3, -6, -6, -6, -6, -3, -6, -6, -6,
		-6, -3, -3, -3, -3, -3, -6, -6, -6, -6, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
	};

	/**
	 * Growth tick: 40 minutes.
	 */
	static final int[] TREE = {
		-3, -3, -3, -2, -3, -3, -3, -3, 4, 3, 2, 1, -7, -8, -9, 6,
		5, 4, 3, 2, 1, -7, -8, -9, 8, 7, 6, 5, 4, 3, 2, 1,
		-7, -8, -9, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, -7, -8, -9,
		12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, -7, -8, -9, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -5, -5, -5, -1, -5, -3, -3,
		-5, -5, -5, -5, -5, -1, -5, -3, -3, -5, -5, -5, -5, -5, -5, -5,
		-1, -5, -3, -3, -5, -5, -5, -5, -5, -5, -5, -5, -5, -1, -5, -3,
		-3, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -1, -5, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -6, -6, -6, -1, -6, -3, -3,
		-6, -6, -6, -6, -6, -1, -6, -3, -3, -6, -6, -6, -6, -6, -6, -6,
		-1, -6, -3, -3, -6, -6, -6, -6, -6, -6, -6, -6, -6, -1, -6, -3,
		-3, -6, -6, -6, -6, -6, -6, -6, -6, -6, -6, -6, -1, -6, -3, -3,
		-8, -8, -8, -8, -8, -8, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
	};

	/**
	 * The crop growing at each tree varbit value, or null.
	 */
	static final Sapling[] TREE_CROPS = {
		null, null, null, null, null, null, null, null,
		Sapling.OAK, Sapling.OAK, Sapling.OAK, Sapling.OAK, Sapling.OAK, Sapling.OAK, Sapling.OAK, Sapling.WILLOW,
		Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW,
		Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE,
		Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW,
		Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW,
		Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC,
		Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, null,
		null, null, null, null, null, null, null, null,
		null, Sapling.OAK, Sapling.OAK, Sapling.OAK, null, Sapling.OAK, null, null,
		Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, null, Sapling.WILLOW, null,
		null, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE,
		null, Sapling.MAPLE, null, null, Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW,
		Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW, null, Sapling.YEW, null,
		null, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC,
		Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, null, Sapling.MAGIC, null, null,
		null, null, null, null, null, null, null, null,
		null, Sapling.OAK, Sapling.OAK, Sapling.OAK, null, Sapling.OAK, null, null,
		Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, null, Sapling.WILLOW, null,
		null, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE, Sapling.MAPLE,
		null, Sapling.MAPLE, null, null, Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW,
		Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW, Sapling.YEW, null, Sapling.YEW, null,
		null, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC,
		Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, Sapling.MAGIC, null, Sapling.MAGIC, null, null,
		Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, Sapling.WILLOW, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
	};

	/**
	 * Growth tick: 160 minutes.
	 */
	static final int[] FRUIT_TREE = {
		-3, -3, -3, -2, -3, -3, -3, -3, 6, 5, 4, 3, 2, 1, -8, -8,
		-8, -8, -8, -8, -8, -5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6,
		-6, -9, -7, 6, 5, 4, 3, 2, 1, -8, -8, -8, -8, -8, -8, -8,
		-5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6, -6, -9, -7, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, 6, 5, 4, 3, 2, 1, -8, -8,
		-8, -8, -8, -8, -8, -5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6,
		-6, -9, -7, 6, 5, 4, 3, 2, 1, -8, -8, -8, -8, -8, -8, -8,
		-5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6, -6, -9, -7, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, 6, 5, 4, 3, 2, 1, -8, -8,
		-8, -8, -8, -8, -8, -5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6,
		-6, -9, -7, 6, 5, 4, 3, 2, 1, -8, -8, -8, -8, -8, -8, -8,
		-5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6, -6, -9, -7, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, 6, 5, 4, 3, 2, 1, -8, -8,
		-8, -8, -8, -8, -8, -5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6,
		-6, -9, -7, 6, 5, 4, 3, 2, 1, -8, -8, -8, -8, -8, -8, -8,
		-5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6, -6, -9, -7, -3, -3,
	};

	/**
	 * The crop growing at each fruit tree varbit value, or null.
	 */
	static final Sapling[] FRUIT_TREE_CROPS = {
		null, null, null, null, null, null, null, null,
		Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE,
		Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE,
		Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.APPLE,
		Sapling.APPLE, Sapling.APPLE, Sapling.APPLE, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA,
		Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA,
		Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA,
		Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, Sapling.BANANA, null, null,
		null, null, null, null, null, null, null, null,
		Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE,
		Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE,
		Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE,
		Sapling.ORANGE, Sapling.ORANGE, Sapling.ORANGE, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY,
		Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY,
		Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY,
		Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, Sapling.CURRY, null, null,
		null, null, null, null, null, null, null, null,
		Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE,
		Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE,
		Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE,
		Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PINEAPPLE, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA,
		Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA,
		Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA,
		Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, Sapling.PAPAYA, null, null,
		null, null, null, null, null, null, null, null,
		Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM,
		Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM,
		Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.PALM,
		Sapling.PALM, Sapling.PALM, Sapling.PALM, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT,
		Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT,
		Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT,
		Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, Sapling.DRAGONFRUIT, null, null,
	};

	/**
	 * Growth tick: 640 minutes.
	 */
	static final int[] HARDWOOD_TREE = {
		-3, -3, -3, -2, -3, -3, -3, -3, 7, 6, 5, 4, 3, 2, 1, -7,
		-8, -9, -5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6, -6, 8, 7,
		6, 5, 4, 3, 2, 1, -7, -8, -9, -5, -5, -5, -5, -5, -5, -5,
		-6, -6, -6, -6, -6, -6, -6, 8, 7, 6, 5, 4, 3, 2, 1, -7,
		-8, -9, -5, -5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6, -6, -6,
		8, 7, 6, 5, 4, 3, 2, 1, -7, -8, -9, -5, -5, -5, -5, -5,
		-5, -5, -6, -6, -6, -6, -6, -6, -6, 9, 8, 7, 6, 5, 4, 3,
		2, 1, -7, -8, -9, -5, -5, -5, -5, -5, -5, -5, -5, -6, -6, -6,
		-6, -6, -6, -6, -6, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
	};

	/**
	 * The crop growing at each hardwood tree varbit value, or null.
	 */
	static final Sapling[] HARDWOOD_TREE_CROPS = {
		null, null, null, null, null, null, null, null,
		Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK,
		Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK,
		Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.TEAK, Sapling.MAHOGANY, Sapling.MAHOGANY,
		Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY,
		Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY,
		Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.MAHOGANY, Sapling.CAMPHOR,
		Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR,
		Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR,
		Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR, Sapling.CAMPHOR,
		Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD,
		Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD,
		Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD, Sapling.IRONWOOD,
		Sapling.IRONWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD,
		Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD,
		Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD,
		Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, Sapling.ROSEWOOD, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
	};

	/**
	 * Growth tick: 160 minutes.
	 */
	static final int[] CALQUAT = {
		-3, -3, -3, -2, 8, 7, 6, 5, 4, 3, 2, 1, -8, -8, -8, -8,
		-8, -8, -8, -5, -5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6, -6,
		-6, -6, -7, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
	};

	/**
	 * The crop growing at each calquat varbit value, or null.
	 */
	static final Sapling[] CALQUAT_CROPS = {
		null, null, null, null, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT,
		Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT,
		Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT,
		Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT,
		Sapling.CALQUAT, Sapling.CALQUAT, Sapling.CALQUAT, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
	};

	/**
	 * Growth tick: 320 minutes.
	 */
	static final int[] SPIRIT_TREE = {
		-3, -3, -3, -2, -3, -3, -3, -3, 12, 11, 10, 9, 8, 7, 6, 5,
		4, 3, 2, 1, -8, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5, -5,
		-6, -6, -6, -6, -6, -6, -6, -6, -6, -6, -6, -6, -7, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
	};

	/**
	 * The crop growing at each spirit tree varbit value, or null.
	 */
	static final Sapling[] SPIRIT_TREE_CROPS = {
		null, null, null, null, null, null, null, null,
		Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE,
		Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE,
		Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE,
		Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE,
		Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, Sapling.SPIRIT_TREE, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
	};

	/**
	 * Growth tick: 160 minutes.
	 */
	static final int[] CELASTRUS = {
		-3, -3, -3, -2, -3, -3, -3, -3, 5, 4, 3, 2, 1, -7, -4, -4,
		-4, -8, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6, -9, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
	};

	/**
	 * The crop growing at each celastrus varbit value, or null.
	 */
	static final Sapling[] CELASTRUS_CROPS = {
		null, null, null, null, null, null, null, null,
		Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS,
		Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS,
		Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, Sapling.CELASTRUS, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
	};

	/**
	 * Growth tick: 640 minutes.
	 */
	static final int[] REDWOOD = {
		-3, -3, -3, -2, -3, -3, -3, -3, 10, 9, 8, 7, 6, 5, 4, 3,
		2, 1, -8, -5, -5, -5, -5, -5, -5, -5, -5, -5, -6, -6, -6, -6,
		-6, -6, -6, -6, -6, -7, -1, -1, -1, -8, -8, -8, -8, -8, -8, -8,
		-8, -8, -8, -8, -8, -8, -8, -8, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
	};

	/**
	 * The crop growing at each redwood varbit value, or null.
	 */
	static final Sapling[] REDWOOD_CROPS = {
		null, null, null, null, null, null, null, null,
		Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD,
		Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD,
		Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD,
		Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, null, null,
		null, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD,
		Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD, Sapling.REDWOOD,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
	};

	/**
	 * Growth tick: 80 minutes.
	 */
	static final int[] CRYSTAL_TREE = {
		-3, -3, -3, -2, -1, -1, -1, -1, 6, 5, 4, 3, 2, 1, -7, -4,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
	};

	/**
	 * The crop growing at each crystal tree varbit value, or null.
	 */
	static final Sapling[] CRYSTAL_TREE_CROPS = {
		null, null, null, null, null, null, null, null,
		Sapling.CRYSTAL_TREE, Sapling.CRYSTAL_TREE, Sapling.CRYSTAL_TREE, Sapling.CRYSTAL_TREE, Sapling.CRYSTAL_TREE, Sapling.CRYSTAL_TREE, Sapling.CRYSTAL_TREE, Sapling.CRYSTAL_TREE,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
	};

	/**
	 * Growth tick: 40 minutes. Bittercap mushrooms, in the patch west of Canifis.
	 */
	static final int[] MUSHROOM = {
		-3, -3, -3, -2, 6, 5, 4, 3, 2, 1, -4, -4, -4, -4, -4, -4,
		-5, -5, -5, -5, -5, -6, -6, -6, -6, -6, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
	};

	/**
	 * Growth tick: 80 minutes.
	 */
	static final int[] BELLADONNA = {
		-3, -3, -3, -2, 4, 3, 2, 1, -4, -5, -5, -5, -6, -6, -6, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
	};

	/**
	 * Growth tick: 80 minutes for a cactus, 10 for a potato cactus, which grows from
	 * {@link #POTATO_CACTUS_FIRST} on. A cactus whose health has been checked stands with its spines or
	 * potatoes until it is cleared, so it reads as {@link #GROWN}, like a tree waiting to be taken down.
	 */
	static final int[] CACTUS = {
		-3, -3, -3, -2, -3, -3, -3, -3, 7, 6, 5, 4, 3, 2, 1, -8,
		-8, -8, -8, -5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6, -6, -7,
		7, 6, 5, 4, 3, 2, 1, -8, -8, -8, -8, -8, -8, -8, -5, -5,
		-5, -5, -5, -5, -6, -6, -6, -6, -6, -6, -7, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
	};

	/**
	 * The first varbit value of a potato cactus in a cactus patch.
	 */
	static final int POTATO_CACTUS_FIRST = 32;

	static final Sapling[] CACTUS_CROPS = {
		null, null, null, null, null, null, null, null,
		Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS,
		Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS,
		Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS, Sapling.CACTUS,
		Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS,
		Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS,
		Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS,
		Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, Sapling.POTATO_CACTUS, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
	};

	/**
	 * Growth tick: 40 minutes, for a closed bin's compost to rot. A bin that has finished rotting, open
	 * or still closed, is {@link #READY} to take from; ultracompost is made at once, by adding volcanic
	 * ash to supercompost.
	 */
	static final int[] COMPOST_BIN = {
		-10, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -12,
		-4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, 2,
		1, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -12,
		-4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -4, 2,
		1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -4, -1,
		-1, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -12,
		-4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, 2,
		1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
	};

	/**
	 * The Farming Guild's big compost bin, which takes 30 items. Growth tick: 40 minutes.
	 */
	static final int[] BIG_COMPOST_BIN = {
		-10, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11,
		-4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -1,
		-1, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11,
		-4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -11,
		-11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -12, -4, -4,
		-4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -1, -1,
		-1, 2, 1, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4,
		-4, -4, -4, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 2,
		1, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11,
		-4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, 2,
		1, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -12,
		-4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4,
		-4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -1, -4,
		-4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -11,
		-11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -11, -12, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
	};

	/**
	 * Growth tick: 10 minutes. Giant seaweed, in the two patches underwater off Fossil Island.
	 */
	static final int[] SEAWEED = {
		-3, -3, -3, -2, 4, 3, 2, 1, -4, -4, -4, -5, -5, -5, -6, -6,
		-6, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
	};

	static final Sapling[] SEAWEED_CROPS = {
		null, null, null, null, Sapling.SEAWEED, Sapling.SEAWEED, Sapling.SEAWEED, Sapling.SEAWEED,
		Sapling.SEAWEED, Sapling.SEAWEED, Sapling.SEAWEED, Sapling.SEAWEED, Sapling.SEAWEED, Sapling.SEAWEED, Sapling.SEAWEED, Sapling.SEAWEED,
		Sapling.SEAWEED, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
	};

	/**
	 * Growth tick: 40 minutes. A coral nursery is never overgrown, so an empty one is ready to plant.
	 */
	static final int[] CORAL = {
		-2, -2, -2, -2, 4, 3, 2, 1, -4, -5, -5, -5, -6, -6, -6, 4,
		3, 2, 1, -4, -5, -5, -5, -6, -6, -6, 4, 3, 2, 1, -4, -5,
		-5, -5, -6, -6, -6, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
		-2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2, -2,
	};

	static final Sapling[] CORAL_CROPS = {
		null, null, null, null, Sapling.ELKHORN_CORAL, Sapling.ELKHORN_CORAL, Sapling.ELKHORN_CORAL, Sapling.ELKHORN_CORAL,
		Sapling.ELKHORN_CORAL, Sapling.ELKHORN_CORAL, Sapling.ELKHORN_CORAL, Sapling.ELKHORN_CORAL, Sapling.ELKHORN_CORAL, Sapling.ELKHORN_CORAL, Sapling.ELKHORN_CORAL, Sapling.PILLAR_CORAL,
		Sapling.PILLAR_CORAL, Sapling.PILLAR_CORAL, Sapling.PILLAR_CORAL, Sapling.PILLAR_CORAL, Sapling.PILLAR_CORAL, Sapling.PILLAR_CORAL, Sapling.PILLAR_CORAL, Sapling.PILLAR_CORAL,
		Sapling.PILLAR_CORAL, Sapling.PILLAR_CORAL, Sapling.UMBRAL_CORAL, Sapling.UMBRAL_CORAL, Sapling.UMBRAL_CORAL, Sapling.UMBRAL_CORAL, Sapling.UMBRAL_CORAL, Sapling.UMBRAL_CORAL,
		Sapling.UMBRAL_CORAL, Sapling.UMBRAL_CORAL, Sapling.UMBRAL_CORAL, Sapling.UMBRAL_CORAL, Sapling.UMBRAL_CORAL, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
	};

	/**
	 * Growth tick: 10 minutes for hops and barley, 20 for flax, hemp and cotton; see
	 * {@link PatchType#tickMinutes(int)}.
	 */
	static final int[] HOPS = {
		-3, -3, -3, -2, 4, 3, 2, 1, -4, -4, -4, -5, -5, -5, 5, 4,
		3, 2, 1, -4, -4, -4, -5, -5, -5, -5, 6, 5, 4, 3, 2, 1,
		-4, -4, -4, -5, -5, -5, -5, -5, 7, 6, 5, 4, 3, 2, 1, -4,
		-4, -4, -5, -5, -5, -5, -5, -5, 8, 7, 6, 5, 4, 3, 2, 1,
		-4, -4, -4, -5, -5, -5, -5, -5, -5, -5, 4, 3, 2, 1, -4, -4,
		-4, -5, -5, -5, 5, 4, 3, 2, 1, -4, -4, -4, -5, -5, -5, -5,
		3, 2, 1, -4, -4, -4, -5, -5, 4, 3, 2, 1, -4, -4, -4, -5,
		-5, -5, 5, 4, 3, 2, 1, -4, -4, -4, -5, -5, -5, -5, -3, -3,
		-3, -3, -3, -3, 4, 3, 2, 1, -3, -3, -3, -6, -6, -6, 5, 4,
		3, 2, 1, -3, -3, -3, -6, -6, -6, -6, 6, 5, 4, 3, 2, 1,
		-3, -3, -3, -6, -6, -6, -6, -6, 7, 6, 5, 4, 3, 2, 1, -3,
		-3, -3, -6, -6, -6, -6, -6, -6, 8, 7, 6, 5, 4, 3, 2, 1,
		-3, -3, -3, -6, -6, -6, -6, -6, -6, -6, 4, 3, 2, 1, -3, -3,
		-3, -6, -6, -6, 5, 4, 3, 2, 1, -3, -3, -3, -6, -6, -6, -6,
		3, 2, 1, -3, -3, -3, -6, -6, 4, 3, 2, 1, -3, -3, -3, -6,
		-6, -6, 5, 4, 3, 2, 1, -3, -3, -3, -6, -6, -6, -6, -3, -3,
	};

	static final Sapling[] HOPS_CROPS = {
		null, null, null, null, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE,
		Sapling.HAMMERSTONE, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE, Sapling.ASGARNIAN, Sapling.ASGARNIAN,
		Sapling.ASGARNIAN, Sapling.ASGARNIAN, Sapling.ASGARNIAN, Sapling.ASGARNIAN, Sapling.ASGARNIAN, Sapling.ASGARNIAN, Sapling.ASGARNIAN, Sapling.ASGARNIAN,
		Sapling.ASGARNIAN, Sapling.ASGARNIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN,
		Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN,
		Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN,
		Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN,
		Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD,
		Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD,
		Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.BARLEY, Sapling.BARLEY, Sapling.BARLEY, Sapling.BARLEY, Sapling.BARLEY, Sapling.BARLEY,
		Sapling.BARLEY, Sapling.BARLEY, Sapling.BARLEY, Sapling.BARLEY, Sapling.JUTE, Sapling.JUTE, Sapling.JUTE, Sapling.JUTE,
		Sapling.JUTE, Sapling.JUTE, Sapling.JUTE, Sapling.JUTE, Sapling.JUTE, Sapling.JUTE, Sapling.JUTE, Sapling.JUTE,
		Sapling.FLAX, Sapling.FLAX, Sapling.FLAX, Sapling.FLAX, Sapling.FLAX, Sapling.FLAX, Sapling.FLAX, Sapling.FLAX,
		Sapling.HEMP, Sapling.HEMP, Sapling.HEMP, Sapling.HEMP, Sapling.HEMP, Sapling.HEMP, Sapling.HEMP, Sapling.HEMP,
		Sapling.HEMP, Sapling.HEMP, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON,
		Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, null, null,
		null, null, null, null, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE,
		null, null, null, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE, Sapling.HAMMERSTONE, Sapling.ASGARNIAN, Sapling.ASGARNIAN,
		Sapling.ASGARNIAN, Sapling.ASGARNIAN, Sapling.ASGARNIAN, null, null, null, Sapling.ASGARNIAN, Sapling.ASGARNIAN,
		Sapling.ASGARNIAN, Sapling.ASGARNIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN,
		null, null, null, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN, Sapling.YANILLIAN,
		Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, null,
		null, null, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN, Sapling.KRANDORIAN,
		Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD,
		null, null, null, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.WILDBLOOD,
		Sapling.WILDBLOOD, Sapling.WILDBLOOD, Sapling.BARLEY, Sapling.BARLEY, Sapling.BARLEY, Sapling.BARLEY, null, null,
		null, Sapling.BARLEY, Sapling.BARLEY, Sapling.BARLEY, Sapling.JUTE, Sapling.JUTE, Sapling.JUTE, Sapling.JUTE,
		Sapling.JUTE, null, null, null, Sapling.JUTE, Sapling.JUTE, Sapling.JUTE, Sapling.JUTE,
		Sapling.FLAX, Sapling.FLAX, Sapling.FLAX, null, null, null, Sapling.FLAX, Sapling.FLAX,
		Sapling.HEMP, Sapling.HEMP, Sapling.HEMP, Sapling.HEMP, null, null, null, Sapling.HEMP,
		Sapling.HEMP, Sapling.HEMP, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, null,
		null, null, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, Sapling.COTTON, null, null,
	};

	/**
	 * Growth tick: 20 minutes. A bush whose health has been checked stands with its berries until it is
	 * dug up, so it reads as {@link #GROWN}, like a tree waiting to be taken down.
	 */
	static final int[] BUSH = {
		-3, -3, -3, -2, -3, 5, 4, 3, 2, 1, -8, -8, -8, -8, -8, 6,
		5, 4, 3, 2, 1, -8, -8, -8, -8, -8, 7, 6, 5, 4, 3, 2,
		1, -8, -8, -8, -8, -8, 8, 7, 6, 5, 4, 3, 2, 1, -8, -8,
		-8, -8, -8, 8, 7, 6, 5, 4, 3, 2, 1, -8, -8, -8, -8, -8,
		-3, -3, -3, -3, -3, -3, -5, -5, -5, -5, -5, -3, -3, -3, -3, -3,
		-5, -5, -5, -5, -5, -5, -3, -3, -3, -3, -3, -5, -5, -5, -5, -5,
		-5, -5, -3, -3, -3, -3, -3, -5, -5, -5, -5, -5, -5, -5, -5, -3,
		-3, -3, -3, -3, -5, -5, -5, -5, -5, -5, -5, -5, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -6, -6, -6, -6, -6, -3, -3, -3, -3, -3,
		-6, -6, -6, -6, -6, -6, -3, -3, -3, -3, -3, -6, -6, -6, -6, -6,
		-6, -6, -3, -3, -3, -3, -3, -6, -6, -6, -6, -6, -6, -6, -6, -3,
		-3, -3, -3, -3, -6, -6, -6, -6, -6, -6, -6, -6, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, 8, 7, 6, 5, 4, 3, 2, 1, -8, -8, -8,
		-8, -8, -5, -5, -5, -5, -5, -5, -5, -6, -6, -6, -6, -6, -6, -6,
		-6, -5, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -3,
		-3, -3, -3, -3, -3, -3, -3, -3, -3, -3, -7, -7, -7, -7, -7, -7,
	};

	static final Sapling[] BUSH_CROPS = {
		null, null, null, null, null, Sapling.REDBERRY, Sapling.REDBERRY, Sapling.REDBERRY,
		Sapling.REDBERRY, Sapling.REDBERRY, Sapling.REDBERRY, Sapling.REDBERRY, Sapling.REDBERRY, Sapling.REDBERRY, Sapling.REDBERRY, Sapling.CADAVABERRY,
		Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY,
		Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY,
		Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY,
		Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY,
		Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY,
		Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY,
		null, null, null, null, null, null, Sapling.REDBERRY, Sapling.REDBERRY,
		Sapling.REDBERRY, Sapling.REDBERRY, Sapling.REDBERRY, null, null, null, null, null,
		Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, null, null,
		null, null, null, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY,
		Sapling.DWELLBERRY, Sapling.DWELLBERRY, null, null, null, null, null, Sapling.JANGERBERRY,
		Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, null,
		null, null, null, null, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY,
		Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, null, null, null, null,
		null, null, null, null, null, null, Sapling.REDBERRY, Sapling.REDBERRY,
		Sapling.REDBERRY, Sapling.REDBERRY, Sapling.REDBERRY, null, null, null, null, null,
		Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, Sapling.CADAVABERRY, null, null,
		null, null, null, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY, Sapling.DWELLBERRY,
		Sapling.DWELLBERRY, Sapling.DWELLBERRY, null, null, null, null, null, Sapling.JANGERBERRY,
		Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, Sapling.JANGERBERRY, null,
		null, null, null, null, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY,
		Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, Sapling.WHITEBERRY, null, null, null, null,
		null, null, null, null, null, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY,
		Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY,
		Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY,
		Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY, Sapling.POISON_IVY,
		Sapling.POISON_IVY, Sapling.POISON_IVY, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, null, null, null, null, null, null,
		null, null, Sapling.REDBERRY, Sapling.CADAVABERRY, Sapling.DWELLBERRY, Sapling.JANGERBERRY, Sapling.WHITEBERRY, Sapling.POISON_IVY,
	};

	/**
	 * Growth tick: 5 minutes. A vine in the Hosidius Vinery, which Gallow keeps from disease for free.
	 * Time Tracking tells no state apart before planting, so both read as {@link #CLEAR}: treated with
	 * saltpetre or not, the step is to plant, with saltpetre first if it needs it.
	 */
	static final int[] GRAPES = {
		-2, -2, 7, 6, 5, 4, 3, 2, 1, -7, -7, -4, -4, -4, -4, -4,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
	};
}
