package net.ornithemc.osl.lifecycle.impl.world;

import net.ornithemc.osl.lifecycle.api.world.WorldData;

public interface WorldStorage extends StorageAccess {

	default WorldData loadData() {
		return null;
	}
}
