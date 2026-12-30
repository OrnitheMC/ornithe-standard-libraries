package net.ornithemc.osl.textures.api.texture.atlas;

public interface AnimationFrame {

	int index();

	int time();

	int timeOr(int defaultValue);

	boolean hasTime();

}
