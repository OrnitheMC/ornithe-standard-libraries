package net.ornithemc.osl.textures.impl.texture.atlas;

import java.awt.image.BufferedImage;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import net.ornithemc.osl.resource.loader.api.resource.Resource;
import net.ornithemc.osl.textures.api.texture.atlas.AnimationFrame;
import net.ornithemc.osl.textures.api.texture.atlas.AnimationMetadata;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.impl.texture.PngInfo;
import net.ornithemc.osl.textures.impl.texture.SimpleAnimationFrame;
import net.ornithemc.osl.textures.impl.texture.SimpleAnimationMetadata;
import net.ornithemc.osl.textures.impl.texture.TextureUtil;

public class TextureAtlasSprite implements Sprite {

	private final SpriteName name;

	private int width;
	private int height;
	private AnimationMetadata animation;

	private int[] mainImage;
	private int[][] frames;

	private int x;
	private int y;
	private float u0;
	private float u1;
	private float v0;
	private float v1;
	private boolean rotated;

	private int frame;
	private int frameTime;

	TextureAtlasSprite(SpriteName name) {
		this.name = name;
	}

	TextureAtlasSprite(SpriteName name, int width, int height) {
		this.name = name;
		this.width = width;
		this.height = height;
	}

	void set(PngInfo image, AnimationMetadata animation) {
		if (animation != null) {
			FrameSize frame = getFrameSize(animation.frameWidth(), animation.frameHeight(), image.width(), image.height());

			if (!isDivisionInteger(image.width(), frame.width()) || !isDivisionInteger(image.height(), frame.height())) {
				throw new IllegalArgumentException(String.format("Image size %s,%s is not multiple of frame size %s,%s", image.width(), image.height(), frame.width(), frame.height()));
			}

			this.set(frame.width(), frame.height(), animation);
		} else {
			this.set(image.width(), image.height(), animation);
		}
	}

	void set(int width, int height, AnimationMetadata animation) {
		this.width = width;
		this.height = height;
		this.animation = animation;
	}

	private static FrameSize getFrameSize(int frameWidth, int frameHeight, int imageWidth, int imageHeight) {
		if (frameWidth != -1 && frameHeight != -1) {
			return FrameSize.of(frameWidth, frameHeight);
		}
		if (frameWidth != -1) {
			return FrameSize.of(frameWidth, imageHeight);
		}
		if (frameHeight != -1) {
			return FrameSize.of(imageWidth, frameHeight);
		}

		return FrameSize.of(Math.min(imageWidth, imageHeight));
	}

	private static boolean isDivisionInteger(int a, int b) {
		return a / b * b == a;
	}

	public void init(int atlasWidth, int atlasHeight, int x, int y, boolean rotated) {
		this.x = x;
		this.y = y;
		this.u0 = (float) x / atlasWidth;
		this.u1 = (float) (x + this.width) / atlasWidth;
		this.v0 = (float) y / atlasHeight;
		this.v1 = (float) (y + this.height) / atlasHeight;
		this.rotated = rotated;
	}

	public SpriteName getName() {
		return this.name;
	}

	public int x() {
		return this.x;
	}

	public int y() {
		return this.y;
	}

	@Override
	public int width() {
		return this.width;
	}

	@Override
	public int height() {
		return this.height;
	}

	@Override
	public float u0() {
		return this.u0;
	}

	@Override
	public float u1() {
		return this.u1;
	}

	@Override
	public float v0() {
		return this.v0;
	}

	@Override
	public float v1() {
		return this.v1;
	}

	public int getFrameCount() {
		return this.frames == null ? 0 : this.frames.length;
	}

	public boolean isAnimated() {
		return this.animation != null && this.animation.frameCount() > 1;
	}

	public void uploadFirstFrame() {
		this.uploadFrame(0);
	}

	private void uploadFrame(int frameIndex) {
		this.uploadFrame(this.frames[frameIndex]);
	}

	private void uploadFrame(int[] frame) {
		TextureUtil.upload(frame, this.width, this.height, this.x, this.y, false, false);
	}

	public void cycleFrames() {
		this.frameTime++;

		if (this.frameTime >= this.animation.getFrameTime(this.frame)) {
			int frameIndex = this.animation.getFrameIndex(this.frame);
			int frameCount = this.animation.frameCount() == 0 ? this.getFrameCount() : this.animation.frameCount();

			this.frame = (this.frame + 1) % frameCount;
			this.frameTime = 0;

			int nextFrameIndex = this.animation.getFrameIndex(this.frame);

			if (frameIndex != nextFrameIndex && nextFrameIndex >= 0 && nextFrameIndex < this.getFrameCount()) {
				this.uploadFrame(nextFrameIndex);
			}
		} else if (this.animation.isInterpolated()) {
			this.interpolateFrame();
		}
	}

	private void interpolateFrame() {
		double frameTimeLeft = 1.0 - (double) this.frameTime / this.animation.getFrameTime(this.frame);

		int frameIndex = this.animation.getFrameIndex(this.frame);
		int frameCount = this.animation.frameCount() == 0 ? this.getFrameCount() : this.animation.frameCount();
		int nextFrameIndex = this.animation.getFrameIndex((this.frame + 1) % frameCount);

		if (frameIndex != nextFrameIndex && nextFrameIndex >= 0 && nextFrameIndex < this.getFrameCount()) {
			int[] frame = this.frames[frameIndex];
			int[] nextFrame = this.frames[nextFrameIndex];

			if (this.mainImage == null || this.mainImage.length != frame.length) {
				this.mainImage = new int[frame.length];
			}

			if (nextFrame.length == frame.length) {
				for (int pixel = 0; pixel < frame.length; pixel++) {
					int color = frame[pixel];
					int nextColor = nextFrame[pixel];

					int a = (color & 0xFF000000) >> 24;
					int r = this.blendColor(frameTimeLeft, (color >> 16) & 0xFF, (nextColor >> 16) & 0xFF);
					int g = this.blendColor(frameTimeLeft, (color >>  8) & 0xFF, (nextColor >>  8) & 0xFF);
					int b = this.blendColor(frameTimeLeft, (color      ) & 0xFF, (nextColor      ) & 0xFF);

					this.mainImage[pixel] = (a << 24) | (r << 16) | (g << 8) | b;
				}
			}

			this.uploadFrame(this.mainImage);
		}
	}

	private int blendColor(double factor, int src, int dst) {
		return (int) (factor * src + (1.0 - factor) * dst);
	}

	public void load(Resource resource) throws IOException {
		BufferedImage image = TextureUtil.readImage(resource.open());
		AnimationMetadata animation = resource.metadata().getSection(AnimationMetadata.SECTION);

		this.load(image, animation);
	}

	public void load(InputStream resource, InputStream metadata) throws IOException {
		BufferedImage image = TextureUtil.readImage(resource);
		AnimationMetadata animation = SimpleAnimationMetadata.SERIALIZER.deserializeLegacy(metadata);

		this.load(image, animation);
	}

	private void load(BufferedImage image, AnimationMetadata animation) {
		int[] mainImage = new int[image.getWidth() * image.getHeight()];
		image.getRGB(0, 0, image.getWidth(), image.getHeight(), mainImage, 0, image.getWidth());

		if (animation == null) {
			this.frames = new int[][] { mainImage };
		} else {
			int frameCount = image.getHeight() / this.width;
			this.frames = new int[frameCount][];

			if (animation.frameCount() > 0) {
				for (int frameIndex : animation.getUniqueFrameIndices()) {
					if (frameIndex >= frameCount) {
						throw new IllegalStateException("frame index " + frameIndex + " exceeds maximum for frame count " + frameCount);
					}

					this.frames[frameIndex] = this.extractFrame(mainImage, this.width, this.height, frameIndex);
				}

				this.animation = animation;
			} else {
				List<AnimationFrame> frames = new ArrayList<>();

				for (int frameIndex = 0; frameIndex < frameCount; frameIndex++) {
					this.frames[frameIndex] = this.extractFrame(mainImage, this.width, this.height, frameIndex);
					frames.add(new SimpleAnimationFrame(frameIndex));
				}

				this.animation = new SimpleAnimationMetadata(frames, this.width, this.height, animation.defaultFrameTime(), animation.isInterpolated());
			}
		}
	}

	private int[] extractFrame(int[] mainImage, int width, int height, int frameIndex) {
		int[] frame = new int[(width) * (height)];
		System.arraycopy(mainImage, frameIndex * frame.length, frame, 0, frame.length);

		return frame;
	}

	void setFrames(int[][] frames) {
		this.frames = frames;
	}

	public String toString() {
		return "TextureAtlasSprite{"
				+ "name='" + this.name.identifier() + '\''
				+ ", frameCount=" + this.getFrameCount()
				+ ", rotated=" + this.rotated
				+ ", x=" + this.x
				+ ", y=" + this.y
				+ ", width=" + this.width
				+ ", height=" + this.height
				+ ", u0=" + this.u0
				+ ", u1=" + this.u1
				+ ", v0=" + this.v0
				+ ", v1=" + this.v1
				+ '}';
	}
}
