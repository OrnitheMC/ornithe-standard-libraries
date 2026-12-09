package net.ornithemc.osl.lifecycle.api.world;

import java.nio.file.Path;

import net.minecraft.world.WorldData;

/**
 * Access to world save data.
 */
public interface WorldSave {

	/**
	 * Returns the name of the world save. This name may be different from the file
	 * name of the world save folder.
	 * 
	 * @return the name of the world.
	 */
	String name();

	/**
	 * @return the {@linkplain Path} to the world save folder.
	 */
	Path directory();

	/**
	 * @return the world data parsed from the {@code level.dat} file.
	 */
	WorldData data();

	/**
	 * Returns whether this world save is opened on a server. This method will
	 * return {@code false} only if the world is run directly in the Minecraft
	 * client (i.e. in singleplayer in 12w17a and below).
	 * 
	 * @return whether this world save is opened on a server.
	 */
	boolean isServer();

}
