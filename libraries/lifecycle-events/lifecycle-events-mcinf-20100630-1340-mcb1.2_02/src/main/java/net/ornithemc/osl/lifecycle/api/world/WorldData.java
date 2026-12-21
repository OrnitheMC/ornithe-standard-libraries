package net.ornithemc.osl.lifecycle.api.world;

import java.util.List;

import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

public interface WorldData {

	NbtCompound toNbt();

	NbtCompound toNbt(List<PlayerEntity> players);

	long getSeed();

	int getSpawnX();

	int getSpawnY();

	int getSpawnZ();

	long getTime();

	long getSizeOnDisk();

	NbtCompound getPlayerData();

	int getDimension();

	String getName();

	void setSpawnX(int x);

	void setSpawnY(int y);

	void setSpawnZ(int z);

	void setSpawnPoint(int x, int y, int z);

	void setTime(long time);

	void setSizeOnDisk(long size);

	void setPlayerData(NbtCompound playerData);

	void setName(String name);

}
