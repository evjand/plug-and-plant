package com.plugandplant;

/**
 * How a run picks its next stop.
 */
enum StopOrder
{
	/**
	 * Whichever stop left is quickest to reach from where the player is, as Shortest Path finds.
	 */
	NEAREST("Nearest next"),
	/**
	 * The order of the OSRS Wiki's farming run guides.
	 */
	RECOMMENDED("Wiki guide order"),
	/**
	 * The order the player has put the run's locations in.
	 */
	CUSTOM("My order");

	private final String label;

	StopOrder(String label)
	{
		this.label = label;
	}

	/**
	 * Whether the stops are visited in a set order, rather than the nearest next.
	 */
	boolean isFixed()
	{
		return this != NEAREST;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
