package net.ornithemc.osl.lifecycle.impl.world;

import java.io.File;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

import net.ornithemc.osl.lifecycle.api.world.WorldData;

public class SimpleWorldStorage implements WorldStorage {

	private final World world;
	private final NbtCompound nbt;

	public SimpleWorldStorage(World world, NbtCompound nbt) {
		this.world = world;
		this.nbt = nbt;
	}

	@Override
	public File getDirectory() {
		return this.world.saveDir;
	}

	@Override
	public WorldData loadData() {
		if (this.nbt == null) {
			return null;
		} else {
			SimpleWorldData data = new SimpleWorldData(this.world);
			data.readExtraNbt(this.nbt);

			return data;
		}
	}
}
