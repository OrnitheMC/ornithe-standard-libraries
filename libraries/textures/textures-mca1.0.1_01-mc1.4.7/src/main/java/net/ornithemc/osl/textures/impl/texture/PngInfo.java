package net.ornithemc.osl.textures.impl.texture;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class PngInfo {

	private final int width;
	private final int height;

	public PngInfo(int width, int height) {
		this.width = width;
		this.height = height;
	}

	public int width() {
		return this.width;
	}

	public int height() {
		return this.height;
	}

	public static PngInfo from(InputStream resource) throws IOException {
		try (DataInputStream dis = new DataInputStream(resource)) {
			if (dis.readLong() != 0x89504E470D0A1A0AL) {
				throw new IOException("Bad PNG Signature");
			}
			if (dis.readInt() != 13) {
				throw new IOException("Bad length for IHDR chunk!");
			}
			if (dis.readInt() != 0x49484452) {
				throw new IOException("Bad type for IHDR chunk!");
			}

			return new PngInfo(dis.readInt(), dis.readInt());
		}
	}
}
