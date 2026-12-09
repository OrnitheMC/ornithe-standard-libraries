package net.ornithemc.osl.lifecycle.impl.world;

import java.util.List;

import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

import net.ornithemc.osl.lifecycle.api.world.WorldData;

public class SimpleWorldData implements WorldData {

	private World world;
	private int dimension;

	public SimpleWorldData(World world, long seed) {
		this.world = world;

		this.setSeed(seed);
	}

	public SimpleWorldData(World world) {
		this.world = world;
	}

	public SimpleWorldData(World world, NbtCompound nbt) {
		this.world = world;

		this.setSeed(nbt.getLong("RandomSeed"));
		this.setSpawnPoint(
			nbt.getInt("SpawnX"),
			nbt.getInt("SpawnY"),
			nbt.getInt("SpawnZ")
		);
		this.setTime(nbt.getLong("Time"));
		this.setSizeOnDisk(nbt.getLong("SizeOnDisk"));

		if (nbt.contains("Player")) {
			this.setPlayerData(nbt.getCompound("Player"));
			if (SimpleWorldSave.DIMENSIONS) {
				this.setDimension(this.getPlayerData().getInt("Dimension"));
			}
		}

		this.readExtraNbt(nbt);
	}

	public void readExtraNbt(NbtCompound nbt) {
	}

	@Override
	public NbtCompound toNbt() {
		NbtCompound nbt = new NbtCompound();
		NbtCompound playerNbt = this.getPlayerData();

		this.writeNbt(nbt, playerNbt);

		return nbt;
	}

	@Override
	public NbtCompound toNbt(List<PlayerEntity> players) {
		NbtCompound nbt = new NbtCompound();
		NbtCompound playerNbt = null;

		if (players.size() > 0) {
			playerNbt = new NbtCompound();
			players.get(0).writeNbtWithoutId(playerNbt);
		}

		this.writeNbt(nbt, playerNbt);

		return nbt;
	}

	private void writeNbt(NbtCompound nbt, NbtCompound playerNbt) {
		nbt.putLong("RandomSeed", this.getSeed());
		nbt.putInt("SpawnX", this.getSpawnX());
		nbt.putInt("SpawnY", this.getSpawnY());
		nbt.putInt("SpawnZ", this.getSpawnZ());
		nbt.putLong("Time", this.getTime());
		nbt.putLong("SizeOnDisk", this.getSizeOnDisk());
		nbt.putLong("LastPlayed", System.currentTimeMillis());

		if (playerNbt != null) {
			nbt.putCompound("Player", playerNbt);
		}

		this.writeExtraNbt(nbt);
	}

	public void writeExtraNbt(NbtCompound nbt) {
	}

	public void setWorld(World world) {
		this.world = world;
	}

	@Override
	public long getSeed() {
		return this.world.seed;
	}

	@Override
	public int getSpawnX() {
		return this.world.spawnPointX;
	}

	@Override
	public int getSpawnY() {
		return this.world.spawnPointY;
	}

	@Override
	public int getSpawnZ() {
		return this.world.spawnPointZ;
	}

	@Override
	public long getTime() {
		return this.world.ticks;
	}

	@Override
	public long getSizeOnDisk() {
		return this.world.sizeOnDisk;
	}

	@Override
	public NbtCompound getPlayerData() {
		return this.world.playerData;
	}

	@Override
	public int getDimension() {
		if (SimpleWorldSave.DIMENSIONS) {
			// ensure valid return value during LOAD_WORLD_SAVE event
			return this.world.dimension == null ? this.dimension : this.world.dimension.id;
		} else {
			throw new UnsupportedOperationException();
		}
	}

	@Override
	public String getName() {
		return this.world.saveName;
	}

	public void setSeed(long seed) {
		this.world.seed = seed;
	}

	@Override
	public void setSpawnX(int x) {
		this.world.spawnPointX = x;
	}

	@Override
	public void setSpawnY(int y) {
		this.world.spawnPointY = y;
	}

	@Override
	public void setSpawnZ(int z) {
		this.world.spawnPointZ = z;
	}

	@Override
	public void setSpawnPoint(int x, int y, int z) {
		this.world.spawnPointX = x;
		this.world.spawnPointY = y;
		this.world.spawnPointZ = z;
	}

	@Override
	public void setTime(long time) {
		this.world.ticks = time;
	}

	@Override
	public void setSizeOnDisk(long size) {
		this.world.sizeOnDisk = size;
	}

	@Override
	public void setPlayerData(NbtCompound playerData) {
		this.world.playerData = playerData;
	}

	public void setDimension(int dimension) {
		if (SimpleWorldSave.DIMENSIONS) {
			this.dimension = dimension;
		} else {
			throw new UnsupportedOperationException();
		}
	}

	@Override
	public void setName(String name) {
		throw new UnsupportedOperationException();
	}
}
