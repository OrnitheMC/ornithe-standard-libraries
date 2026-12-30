package net.ornithemc.osl.textures.impl.texture;

import net.ornithemc.osl.textures.api.texture.atlas.AnimationFrame;

public class SimpleAnimationFrame implements AnimationFrame {

	private final int index;
	private final int time;

	public SimpleAnimationFrame(int index) {
		this(index, -1);
	}

	public SimpleAnimationFrame(int index, int time) {
		this.index = index;
		this.time = time;
	}

	@Override
	public int index() {
		return this.index;
	}

	@Override
	public int time() {
		return this.time;
	}

	@Override
	public int timeOr(int defaultValue) {
		return this.time != -1 ? this.time : defaultValue;
	}

	@Override
	public boolean hasTime() {
		return this.time != -1;
	}
}
