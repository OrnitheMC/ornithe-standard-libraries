package net.ornithemc.osl.lifecycle.impl.world;

import net.ornithemc.osl.lifecycle.api.world.WorldDataExtension;

public interface WorldDataExtensionImpl extends WorldDataExtension {

	@Override
	default String getName() {
		throw new AbstractMethodError();
	}

	@Override
	default boolean isInitialized() {
		throw new AbstractMethodError();
	}

	@Override
	default void setInitialized(boolean initialized) {
		throw new AbstractMethodError();
	}
}
