package net.ornithemc.osl.lifecycle.impl.world;

import net.ornithemc.osl.lifecycle.api.world.WorldDataExtension;

public interface WorldDataExtensionImpl extends WorldDataExtension {

	@Override
	default String getName() {
		throw new AbstractMethodError();
	}
}
