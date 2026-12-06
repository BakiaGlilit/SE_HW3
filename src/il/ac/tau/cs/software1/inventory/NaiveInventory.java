package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (this is a solution of Assignment #2).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	private Collectible[] collectibles;
	private int count;

	public NaiveInventory() {
		collectibles = new Collectible[INITIAL_CAPACITY];
		count = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		if (count == collectibles.length) {
			Collectible[] larger = new Collectible[collectibles.length * 2];
			for (int i = 0; i < count; i++) {
				larger[i] = collectibles[i];
			}
			collectibles = larger;
		}
		collectibles[count++] = collectible;
	}

	@Override
	public float getTotalWeight() {
		float total = 0.f;
		for (int i = 0; i < count; i++) {
			total += collectibles[i].getWeight();
		}
		return total;
	}

	@Override
	public int getCurrentCount() {
		return count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return collectibles;
	}
}
