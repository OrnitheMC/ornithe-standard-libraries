package net.ornithemc.osl.textures.impl.texture;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.Validate;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import net.ornithemc.osl.core.api.json.Json;
import net.ornithemc.osl.resource.loader.api.resource.ResourceMetadata;
import net.ornithemc.osl.textures.api.texture.atlas.AnimationFrame;
import net.ornithemc.osl.textures.api.texture.atlas.AnimationMetadata;

public class SimpleAnimationMetadata implements AnimationMetadata {

	public static final Serializer SERIALIZER = new Serializer();

	private final List<AnimationFrame> frames;
	private final int frameWidth;
	private final int frameHeight;
	private final int defaultFrameTime;
	private final boolean interpolated;

	public SimpleAnimationMetadata(List<AnimationFrame> frames, int frameWidth, int frameHeight, int defaultFrameTime, boolean interpolated) {
		this.frames = frames;
		this.frameWidth = frameWidth;
		this.frameHeight = frameHeight;
		this.defaultFrameTime = defaultFrameTime;
		this.interpolated = interpolated;
	}

	@Override
	public int frameWidth() {
		return this.frameWidth;
	}

	@Override
	public int frameHeight() {
		return this.frameHeight;
	}

	@Override
	public int frameCount() {
		return this.frames.size();
	}

	@Override
	public int defaultFrameTime() {
		return this.defaultFrameTime;
	}

	@Override
	public boolean isInterpolated() {
		return this.interpolated;
	}

	public int getFrameIndex(int index) {
		return this.frames.get(index).index();
	}

	public int getFrameTime(int index) {
		return this.frames.get(index).timeOr(this.defaultFrameTime);
	}

	public boolean hasFrameTime(int index) {
		return this.frames.get(index).hasTime();
	}

	public Set<Integer> getUniqueFrameIndices() {
		Set<Integer> indices = new HashSet<>();

		for (AnimationFrame frame : this.frames) {
			indices.add(frame.index());
		}

		return indices;
	}

	public static class Serializer implements ResourceMetadata.Section.Serializer<AnimationMetadata> {

		private static final String FRAMES = "frames";
		private static final String WIDTH = "width";
		private static final String HEIGHT = "height";
		private static final String FRAMETIME = "frametime";
		private static final String INTERPOLATE = "interpolate";

		private static final String FRAMES_INDEX = "frames[%d]";
		private static final String INDEX = "index";
		private static final String TIME = "time";

		@Override
		public AnimationMetadata deserialize(JsonObject json) {
			List<AnimationFrame> frames = new ArrayList<>();

			if (json.has(FRAMES)) {
				try {
					JsonArray framesJson = Json.getJsonArray(json, FRAMES);

					for (int i = 0; i < framesJson.size(); i++) {
						JsonElement frameJson = framesJson.get(i);
						AnimationFrame frame = this.deserializeFrame(i, frameJson);

						if (frame != null) {
							frames.add(frame);
						}
					}
				} catch (ClassCastException e) {
					throw new JsonParseException("Invalid animation->frames: expected array, was " + json.get("frames"), e);
				}
			}

			int frameWidth = Json.getIntegerOrDefault(json, WIDTH, -1);
			int frameHeight = Json.getIntegerOrDefault(json, HEIGHT, -1);
			int defaultFrameTime = Json.getIntegerOrDefault(json, FRAMETIME, 1);
			boolean interpolated = Json.getBooleanOrDefault(json, INTERPOLATE, false);

			if (frameWidth != -1) {
				Validate.inclusiveBetween(1, 0x7FFFFFFF, frameWidth, "Invalid width");
			}
			if (frameHeight != -1) {
				Validate.inclusiveBetween(1, 0x7FFFFFFF, frameHeight, "Invalid height");
			}
			if (defaultFrameTime != 1) {
				Validate.inclusiveBetween(1, 0x7FFFFFFF, defaultFrameTime, "Invalid default frame time");
			}

			return new SimpleAnimationMetadata(frames, frameWidth, frameHeight, defaultFrameTime, interpolated);
		}

		private AnimationFrame deserializeFrame(int listIndex, JsonElement element) {
			if (element.isJsonPrimitive()) {
				return new SimpleAnimationFrame(Json.asInteger(element, String.format(FRAMES_INDEX, listIndex)));
			}
			if (element.isJsonObject()) {
				JsonObject json = Json.asJsonObject(element, String.format(FRAMES_INDEX, listIndex));

				int index = Json.getInteger(json, INDEX);
				int time = Json.getIntegerOrDefault(json, TIME, -1);

				Validate.inclusiveBetween(0, 0x7FFFFFFF, index, "Invalid frame index");
				if (time != -1) {
					Validate.inclusiveBetween(1, 0x7FFFFFFF, time, "Invalid frame time");
				}

				return new SimpleAnimationFrame(index, time);
			}

			return null;
		}

		public AnimationMetadata deserializeLegacy(InputStream is) throws IOException {
			if (is == null) {
				return null;
			}

			List<AnimationFrame> frames = new ArrayList<>();

			try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
				String line;

				while ((line = br.readLine()) != null) {
					line = line.trim();

					if (line.length() > 0) {
						for (String frame : line.split(",")) {
							int i = frame.indexOf('*');

							int frameIndex = 1;
							int frameTime = 1;

							if (i < 0) {
								frameIndex = Integer.parseInt(frame);
							} else {
								frameIndex = Integer.parseInt(frame.substring(0, i));
								frameTime = Integer.parseInt(frame.substring(i + 1));
							}

							frames.add(new SimpleAnimationFrame(frameIndex, frameTime));
						}
					}
				}
			}

			return new SimpleAnimationMetadata(frames, -1, -1, 1, false);
		}
	}
}
