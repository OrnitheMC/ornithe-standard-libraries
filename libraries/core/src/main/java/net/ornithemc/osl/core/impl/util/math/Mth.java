package net.ornithemc.osl.core.impl.util.math;

public final class Mth {

	public static int smallestEncompassingPowerOfTwo(int x) {
		int result = x - 1;

		result |= result >> 1;
		result |= result >> 2;
		result |= result >> 4;
		result |= result >> 8;
		result |= result >> 16;

		return result + 1;
	}
}
