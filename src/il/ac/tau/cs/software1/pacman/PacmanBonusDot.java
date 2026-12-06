package il.ac.tau.cs.software1.pacman;

import il.ac.tau.cs.software1.components.*;

public class PacmanBonusDot extends PacmanBonus {

	public PacmanBonusDot(PacmanGridComponent initialPosition) {
		super(initialPosition);
		addComponent(new ImageComponent("bonus-dot"));
		this.bonusScore = 10;
	}

	// The two methods below belong to the Collectible interface

	@Override
	public float getWeight() {
		return 1.0f;
	}

	@Override
	public float getPrice() {
		return 12.0f;
	}
}
