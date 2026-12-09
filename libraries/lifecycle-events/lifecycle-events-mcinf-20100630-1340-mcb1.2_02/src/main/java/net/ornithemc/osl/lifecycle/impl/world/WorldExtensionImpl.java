package net.ornithemc.osl.lifecycle.impl.world;

import net.ornithemc.osl.lifecycle.api.world.WorldData;
import net.ornithemc.osl.lifecycle.api.world.WorldExtension;

public interface WorldExtensionImpl extends WorldExtension {

	@Override
	default WorldData getData() {
		throw new AbstractMethodError();
	}
}
