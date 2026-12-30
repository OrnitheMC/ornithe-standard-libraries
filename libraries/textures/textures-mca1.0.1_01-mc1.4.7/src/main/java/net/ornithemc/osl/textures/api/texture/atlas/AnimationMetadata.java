package net.ornithemc.osl.textures.api.texture.atlas;

import java.util.Set;

import net.ornithemc.osl.resource.loader.api.resource.ResourceMetadata;
import net.ornithemc.osl.textures.impl.texture.SimpleAnimationMetadata;

public interface AnimationMetadata {

	String NAME = "animation";
	ResourceMetadata.Section.Serializer<AnimationMetadata> SERIALIZER = SimpleAnimationMetadata.SERIALIZER;
	ResourceMetadata.Section<AnimationMetadata> SECTION = ResourceMetadata.Section.of(NAME, SERIALIZER);

	int frameWidth();

	int frameHeight();

	int frameCount();

	int defaultFrameTime();

	boolean isInterpolated();

	int getFrameTime(int i);

	boolean hasFrameTime(int i);

	int getFrameIndex(int i);

	Set<Integer> getUniqueFrameIndices();

}
