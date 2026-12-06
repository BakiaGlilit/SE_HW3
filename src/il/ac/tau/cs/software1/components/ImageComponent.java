package il.ac.tau.cs.software1.components;

import il.ac.tau.cs.software1.math.*;

public class ImageComponent implements IComponent {
	public static final float DEFAULT_DEPTH = 1.f;
	
	public Vector4 colorOverlay = new Vector4(1.f, 1.f, 1.f, 1.f);
	public boolean hasImage = true;
	public String imageName;
	
	// How far the image is from the viewer: between 0.0 (nearest) and 1.0 (farthest).
	// An image is drawn in front of every image with a larger depth.
	public float depth;
	
	public ImageComponent(String imageName) {
		this(imageName, DEFAULT_DEPTH);
	}
	
	public ImageComponent(String imageName, float depth) {
		this.imageName = imageName;
		this.depth = depth;
	}
	
}
