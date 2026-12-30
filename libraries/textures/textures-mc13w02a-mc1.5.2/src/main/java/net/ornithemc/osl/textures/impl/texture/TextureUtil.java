package net.ornithemc.osl.textures.impl.texture;

import java.awt.image.BufferedImage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import javax.imageio.ImageIO;

import org.apache.commons.io.IOUtils;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL14;

import net.minecraft.client.render.platform.MemoryTracker;

import net.ornithemc.osl.lifecycle.api.client.MinecraftInstance;

public final class TextureUtil {

	private static final int BUFFER_SIZE = 0x40000;
	private static final IntBuffer BUFFER = MemoryTracker.createIntBuffer(BUFFER_SIZE);

	public static final SimpleDynamicTexture MISSING_TEXTURE = new SimpleDynamicTexture(16, 16);
	public static final int[] MISSING_TEXTURE_IMAGE = MISSING_TEXTURE.getImage();

	static {
		int color1 = 0xFF000000;
		int color2 = 0xFFF800F8;

		for (int x = 0; x < 16; x++) {
			for (int y = 0; y < 16; y++) {
				int pixel = x + y * 16;
				int color = (x < 8 ^ y < 8) ? color2 : color1;

				MISSING_TEXTURE_IMAGE[pixel] = color;
			}
		}

		MISSING_TEXTURE.upload();
	}

	public static int maxSupportedTextureSize() {
		for (int size = 0x4000; size > 0; size >>= 1) {
			GL11.glTexImage2D(GL11.GL_PROXY_TEXTURE_2D, 0, GL11.GL_RGBA, size, size, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
			int supportedSize = GL11.glGetTexLevelParameteri(GL11.GL_PROXY_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);

			if (supportedSize != 0) {
				return size;
			}
		}

		return -1;
	}

	public static void bind(int id) {
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
	}

	public static int generate() {
		return GL11.glGenTextures();
	}

	public static void delete(int id) {
		GL11.glDeleteTextures(id);
	}

	public static BufferedImage readImage(InputStream is) throws IOException {
		try {
			return ImageIO.read(is);
		} finally {
			IOUtils.closeQuietly(is);
		}
	}

	public static void prepare(int id, int width, int height) {
		prepare(id, 0, width, height);
	}

	public static void prepare(int id, int mips, int width, int height) {
		delete(id);
		bind(id);

		if (mips >= 0) {
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, mips);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MIN_LOD, 0);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, mips);
			GL11.glTexParameterf(GL11.GL_TEXTURE_2D, GL14.GL_TEXTURE_LOD_BIAS, 0.0F);
		}

		for (int mip = 0; mip <= mips; mip++) {
			GL11.glTexImage2D(GL11.GL_TEXTURE_2D, mip, GL11.GL_RGBA, width >> mip, height >> mip, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, (IntBuffer) null);
		}
	}

	public static void upload(int[] image, int width, int height, int x, int y, boolean blur, boolean clamp) {
		upload(0, image, width, height, x, y, blur, clamp, false);
	}

	private static void upload(int mip, int[] image, int width, int height, int x, int y, boolean blur, boolean clamp, boolean mipped) {
		setFilter(blur, mipped);
		setClamp(clamp);

		int maxRows = BUFFER_SIZE / width;
		int offset = 0;

		while (offset < width * height) {
			int rowsUsed = offset / width;
			int rowsLeft = height - rowsUsed;
			int rows = Math.min(maxRows, rowsLeft);
			int length = width * rows;

			putInBufferAt(image, offset, length);
			GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, mip, x, y + rowsUsed, width, rows, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, BUFFER);

			offset += width * rows;
		}
	}

	public static void uploadImage(int id, BufferedImage image, boolean blur, boolean clamp) {
		prepare(id, image.getWidth(), image.getHeight());
		uploadImage(image, 0, 0, blur, clamp);
	}

	private static void uploadImage(BufferedImage image, int x, int y, boolean blur, boolean clamp) {
		setFilter(blur, false);
		setClamp(clamp);

		int width = image.getWidth();
		int height = image.getHeight();

		int maxRows = BUFFER_SIZE / width;
		int offset = 0;

		int[] values = new int[maxRows * width];

		while (offset < width * height) {
			int rowsUsed = offset / width;
			int rowsLeft = height - rowsUsed;
			int rows = Math.min(maxRows, rowsLeft);
			int length = width * rows;

			image.getRGB(0, rowsUsed, width, rows, values, 0, width);

			putInBuffer(values, length);
			GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, x, y + rowsUsed, width, rows, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, BUFFER);

			offset += width * maxRows;
		}
	}

	public static void setClamp(boolean clamp) {
		int p = clamp ? GL11.GL_CLAMP : GL11.GL_REPEAT;

		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, p);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, p);
	}

	public static void setFilter(boolean blur, boolean mipmap) {
		int min = blur
			? (mipmap ? GL11.GL_LINEAR_MIPMAP_LINEAR : GL11.GL_LINEAR)
			: (mipmap ? GL11.GL_NEAREST_MIPMAP_LINEAR : GL11.GL_NEAREST);
		int mag = blur ? GL11.GL_LINEAR : GL11.GL_NEAREST;

		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, min);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, mag);
	}

	private static void putInBuffer(int[] values, int length) {
		putInBufferAt(values, 0, length);
	}

	private static void putInBufferAt(int[] values, int offset, int length) {
		int[] colors = values;
		if (MinecraftInstance.get().options.anaglyph) {
//			colors = getAnaglyphColors(values);
		}

		BUFFER.clear();
		BUFFER.put(colors, offset, length);
		BUFFER.position(0).limit(length);
	}

	public static int[] getAnaglyphColors(int[] colors) {
		int[] anaglyphColors = new int[colors.length];

		for (int i = 0; i < colors.length; i++) {
			anaglyphColors[i] = getAnaglyphColor(colors[i]);
		}

		return anaglyphColors;
	}

	public static int getAnaglyphColor(int color) {
		int j = color >> 24 & 0xFF;
		int k = color >> 16 & 0xFF;
		int l = color >>  8 & 0xFF;
		int m = color       & 0xFF;
		int n = (k * 30 + l * 59 + m * 11) / 100;
		int o = (k * 30 + l * 70) / 100;
		int p = (k * 30 + m * 70) / 100;
		return j << 24 | n << 16 | o << 8 | p;
	}
}
