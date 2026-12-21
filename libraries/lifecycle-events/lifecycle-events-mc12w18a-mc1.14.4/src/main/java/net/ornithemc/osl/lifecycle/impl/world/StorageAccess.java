package net.ornithemc.osl.lifecycle.impl.world;

import java.io.File;

@FunctionalInterface
public interface StorageAccess {

	File getDirectory();

}
