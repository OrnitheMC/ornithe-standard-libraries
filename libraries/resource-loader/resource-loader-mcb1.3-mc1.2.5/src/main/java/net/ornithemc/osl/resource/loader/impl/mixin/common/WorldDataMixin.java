package net.ornithemc.osl.resource.loader.impl.mixin.common;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.resource.loader.api.world.WorldDataExtension;

@Mixin(WorldData.class)
public class WorldDataMixin implements WorldDataExtension {

	private static final boolean NBT_ELEMENTS_STORE_NAME = MinecraftVersion.resolve().compareTo("b1.9-pre4") > 0;

	private static final String DATA_PACKS = "DataPacks";
	private static final String DATA_PACKS_DISABLED = "Disabled";
	private static final String DATA_PACKS_ENABLED = "Enabled";

	@Unique
	private Set<String> disabledDataPacks;
	@Unique
	private Set<String> enabledDataPacks;

	@Conditional(minecraftVersion = @Version("<b1.8-pre1"))
	@Inject(
		method = "<init>(JLjava/lang/String;)V",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$resource_loader$initDataPacks(long seed, String name, CallbackInfo ci) {
		this.disabledDataPacks = new HashSet<>();
		this.enabledDataPacks = new LinkedHashSet<>();
	}

	@Conditional(minecraftVersion = @Version(">=b1.8-pre1"))
	@Inject(
		method = "<init>(Lnet/minecraft/world/WorldSettings;Ljava/lang/String;)V",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$resource_loader$initDataPacks(WorldSettings settings, String name, CallbackInfo ci) {
		this.disabledDataPacks = new HashSet<>();
		this.enabledDataPacks = new LinkedHashSet<>();
	}

	@Inject(
		method = "<init>(Lnet/minecraft/nbt/NbtCompound;)V",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$resource_loader$readDataPacks(NbtCompound nbt, CallbackInfo ci) {
		this.disabledDataPacks = new HashSet<>();
		this.enabledDataPacks = new LinkedHashSet<>();

		if (nbt.contains(DATA_PACKS)) {
			NbtCompound dataPacksNbt = nbt.getCompound(DATA_PACKS);
			NbtList disabledNbt = dataPacksNbt.getList(DATA_PACKS_DISABLED);
			NbtList enabledNbt = dataPacksNbt.getList(DATA_PACKS_ENABLED);

			for (int i = 0; i < disabledNbt.size(); i++) {
				NbtString packNbt = (NbtString) disabledNbt.get(i);
				this.disabledDataPacks.add(packNbt.value);
			}
			for (int i = 0; i < enabledNbt.size(); i++) {
				NbtString packNbt = (NbtString) enabledNbt.get(i);
				this.enabledDataPacks.add(packNbt.value);
			}
		}
	}

	@Inject(
		method = "<init>(Lnet/minecraft/world/WorldData;)V",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$resource_loader$copyDataPacks(WorldData data, CallbackInfo ci) {
		this.disabledDataPacks = data.getDisabledDataPacks();
		this.enabledDataPacks = data.getEnabledDataPacks();
	}

	@Inject(
		method = "writeNbt",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$resource_loader$writeDataPacks(NbtCompound nbt, NbtCompound playerNbt, CallbackInfo ci) {
		NbtCompound dataPacksNbt = new NbtCompound();
		NbtList disabledNbt = new NbtList();
		NbtList enabledNbt = new NbtList();

		for (String id : this.enabledDataPacks) {
			enabledNbt.addElement(this.makeNbtString(id));
		}
		for (String id : this.disabledDataPacks) {
			disabledNbt.addElement(this.makeNbtString(id));
		}

		dataPacksNbt.put(DATA_PACKS_ENABLED, enabledNbt);
		dataPacksNbt.put(DATA_PACKS_DISABLED, disabledNbt);
		nbt.put(DATA_PACKS, dataPacksNbt);
	}

	@Unique
	private NbtString makeNbtString(String value) {
		NbtString nbt;

		if (NBT_ELEMENTS_STORE_NAME) {
			nbt = new NbtString("");
			nbt.value = value;
		} else {
			nbt = new NbtString(value);
		}

		return nbt;
	}

	@Override
	public Set<String> getDisabledDataPacks() {
		return this.disabledDataPacks;
	}

	@Override
	public Set<String> getEnabledDataPacks() {
		return this.enabledDataPacks;
	}
}
