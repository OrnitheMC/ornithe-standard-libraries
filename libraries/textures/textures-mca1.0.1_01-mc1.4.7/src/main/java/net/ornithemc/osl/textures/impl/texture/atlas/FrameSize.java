package net.ornithemc.osl.textures.impl.texture.atlas;

public class FrameSize {

	public static FrameSize of(int size) {
		return new FrameSize(size, size);
	}

	public static FrameSize of(int width, int height) {
		return new FrameSize(width, height);
	}

	private final int width;
	private final int height;

	private FrameSize(int width, int height) {
		this.width = width;
		this.height = height;
	}

	public int width() {
		return this.width;
	}

	public int height() {
		return this.height;
	}
}
