package net.ornithemc.osl.blocks.impl.mixin.common;

import org.objectweb.asm.Opcodes;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.mob.monster.EndermanEntity;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.GameSide;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.blocks.api.BlockRegistry;
import net.ornithemc.osl.blocks.api.block.BlockExtension;
import net.ornithemc.osl.blocks.impl.BlockRegistryImpl;
import net.ornithemc.osl.blocks.impl.BlocksInit;
import net.ornithemc.osl.blocks.impl.VanillaBlocks;
import net.ornithemc.osl.blocks.impl.block.BlockPostInit;
import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.core.impl.util.Util;
import net.ornithemc.osl.registries.api.registry.RegistryKeys;
import net.ornithemc.osl.registries.api.registry.SyncedRegistries;
import net.ornithemc.osl.registries.api.registry.sync.ArrayMapper;
import net.ornithemc.osl.registries.api.registry.sync.BooleanArrayMapper;
import net.ornithemc.osl.registries.api.registry.sync.DynamicArray;
import net.ornithemc.osl.registries.api.registry.sync.DynamicBooleanArray;
import net.ornithemc.osl.registries.api.registry.sync.DynamicIntArray;
import net.ornithemc.osl.registries.api.registry.sync.IntArrayMapper;

@Mixin(Block.class)
public abstract class BlockMixin implements BlockExtension {

	@Shadow @Final @Mutable
	private static Block[] BY_ID;
	@Shadow @Final @Mutable
	private static boolean[] IS_SOLID_RENDER;
	@Shadow @Final @Mutable
	private static int[] OPACITIES;
	@Shadow @Final @Mutable
	private static boolean[] IS_TRANSLUCENT;
	@Shadow @Final @Mutable
	private static int[] LIGHT;
	@Conditional(minecraftVersion = @Version("<=12w06a"))
	@Shadow @Final @Mutable
	private static boolean[] f_08006312;
	@Conditional(minecraftVersion = @Version(">=b1.9-pre5 <=12w38b"))
	@Shadow @Final @Mutable
	private static boolean[] f_81217054;
	@Conditional(minecraftVersion = @Version(">=12w40a"))
	@Shadow @Final @Mutable
	private static boolean[] USES_NEIGHBOR_LIGHT;
	@Conditional(minecraftVersion = {
		@Version(value = ">=a1.1.0 <=12w06a", gameSide = GameSide.CLIENT),
		@Version(value = ">=a0.2.0 <=12w06a", gameSide = GameSide.SERVER),
	})
	@Shadow @Final @Mutable
	private static boolean[] f_72646756;
	@Conditional(minecraftVersion = @Version(">=b1.6-tb3 <=1.4.7"))
	@Shadow @Final @Mutable
	private static boolean[] f_47406756;

	@Conditional(minecraftVersion = @Version("<b1.0"))
	@Unique
	private String _key;
	@Conditional(minecraftVersion = @Version(">=b1.0"))
	@Shadow
	private String key;

	@Inject(
		method = "<clinit>",
		at = @At(
			value = "HEAD"
		)
	)
	private static void osl$blocks$unlockBlockRegistry(CallbackInfo ci) {
		BlockRegistryImpl.unlock();
	}

	@Inject(
		method = "<clinit>",
		at = @At(
			// inject before the for-loop for checking USES_NEIGHBOR_LIGHT
			value = "JUMP",
			opcode = Opcodes.IF_ICMPGE,
			shift = Shift.BY,
			// it's extreme but this ensures that the injector is only invoked once
			by = -5
		)
	)
	private static void osl$blocks$registerBlocks(CallbackInfo ci) {
		// in Beta 1.2 and above Item class init will happen before this point
		// but that should not matter as there is a separate event for block
		// item registration
		BlockRegistryImpl.registerBlocks();
	}

	@Inject(
		method = "<clinit>",
		at = @At(
			value = "TAIL"
		)
	)
	private static void osl$blocks$registerArrayMappers(CallbackInfo ci) {
		BlockRegistryImpl.registerUnknownBlocks();

		SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/by_id"), ArrayMapper.of(() -> BY_ID, a -> BY_ID = a));
		if (BlocksInit.BLOCK_IS_SOLID_ARRAY) {
			SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/is_solid"), BooleanArrayMapper.of(() -> IS_SOLID_RENDER, a -> IS_SOLID_RENDER = a));
		} else {
			SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/is_solid_render"), BooleanArrayMapper.of(() -> IS_SOLID_RENDER, a -> IS_SOLID_RENDER = a));
		}
		SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/opacity"), IntArrayMapper.of(() -> OPACITIES, a -> OPACITIES = a));
		SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/is_translucent"), BooleanArrayMapper.of(() -> IS_TRANSLUCENT, a -> IS_TRANSLUCENT = a));
		SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/light"), IntArrayMapper.of(() -> LIGHT, a -> LIGHT = a));
		if (BlocksInit.BLOCK_TICKS_RANDOMLY_ARRAY) {
			SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/ticks_randomly"), BooleanArrayMapper.of(() -> f_08006312, a -> f_08006312 = a));
		}
		if (BlocksInit.BLOCK_USES_NEIGHROBR_LIGHT_OLD_ARRAY) {
			SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/uses_neighbor_light"), BooleanArrayMapper.of(() -> f_81217054, a -> f_81217054 = a));
		} else if (BlocksInit.BLOCK_USES_NEIGHROBR_LIGHT_NEW_ARRAY) {
			SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/uses_neighbor_light"), BooleanArrayMapper.of(() -> USES_NEIGHBOR_LIGHT, a -> USES_NEIGHBOR_LIGHT = a));
		}
		if (BlocksInit.BLOCK_HAS_BLOCK_ENTITY_ARRAY) {
			SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/has_block_entity"), BooleanArrayMapper.of(() -> f_72646756, a -> f_72646756 = a));
		}
		if (BlocksInit.BLOCK_UPDATE_CLIENTS_ARRAY) {
			SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/update_clients"), BooleanArrayMapper.of(() -> f_47406756, a -> f_47406756 = a));
		}

		if (BlocksInit.ENDERMEN_CAN_HOLD_BLOCKS) {
			SyncedRegistries.registerMapper(RegistryKeys.BLOCK, NamespacedIdentifiers.from("block/enderman_holdable"), BooleanArrayMapper.of(() -> EndermanEntity.HOLDABLE_BLOCKS, a -> EndermanEntity.HOLDABLE_BLOCKS = a));
		}

		for (Block block : BY_ID) {
			if (block instanceof BlockPostInit) {
				((BlockPostInit) block).osl$blocks$postInit();
			}
		}
	}

	@ModifyVariable(
		method = "<init>",
		argsOnly = true,
		ordinal = 0,
		at = @At(
			value = "INVOKE",
			target = "Ljava/lang/Object;<init>()V",
			shift = Shift.AFTER
		)
	)
	private int osl$blocks$handleAutoAssignId(int id) {
		if (id == AUTO_ASSIGN_ID) {
			if (!BlocksInit.BLOCK_IDS_BEYOND_255_SUPPORTED) {
				throw new IllegalStateException("Automatic block ID assignment is not supported at this time!"
						+ " Block IDs should be limited to the range 0-255"
						+ " unless the save format and packet format have been modified to support IDs beyond 255.");
			}

			// the Block[] array must contain all blocks so this should
			// give us a valid ID for the Block registry to use.
			id = DynamicArray.length(BY_ID);

			// keep 0-255 free for all Vanilla blocks
			if (id <= VanillaBlocks.MAX_ID) {
				id = VanillaBlocks.MAX_ID + 1;
			}
		}

		return id;
	}

	@Inject(
		method = "<init>",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;",
			opcode = Opcodes.GETSTATIC,
			args = "array=set"
		)
	)
	private void osl$blocks$growArrays(int id, Material material, CallbackInfo ci) {
		int capacity = id + 1;

		BY_ID = DynamicArray.grow(BY_ID, capacity);
		IS_SOLID_RENDER = DynamicBooleanArray.grow(IS_SOLID_RENDER, capacity);
		OPACITIES = DynamicIntArray.grow(OPACITIES, capacity);
		IS_TRANSLUCENT = DynamicBooleanArray.grow(IS_TRANSLUCENT, capacity);
		LIGHT = DynamicIntArray.grow(LIGHT, capacity);
		if (BlocksInit.BLOCK_TICKS_RANDOMLY_ARRAY) {
			f_08006312 = DynamicBooleanArray.grow(f_08006312, capacity);
		}
		if (BlocksInit.BLOCK_USES_NEIGHROBR_LIGHT_OLD_ARRAY) {
			f_81217054 = DynamicBooleanArray.grow(f_81217054, capacity);
		} else if (BlocksInit.BLOCK_USES_NEIGHROBR_LIGHT_NEW_ARRAY) {
			USES_NEIGHBOR_LIGHT = DynamicBooleanArray.grow(USES_NEIGHBOR_LIGHT, capacity);
		}
		if (BlocksInit.BLOCK_HAS_BLOCK_ENTITY_ARRAY) {
			f_72646756 = DynamicBooleanArray.grow(f_72646756, capacity);
		}
		if (BlocksInit.BLOCK_UPDATE_CLIENTS_ARRAY) {
			f_47406756 = DynamicBooleanArray.grow(f_47406756, capacity);
		}
	}

	@Conditional(minecraftVersion = @Version(">=b1.0 <1.3.1"))
	@Inject(
		method = "m_27822537",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$blocks$autoAssignTranslationKey1(CallbackInfoReturnable<String> cir) {
		this.ensureTranslationKeyExists();
	}

	@Conditional(minecraftVersion = @Version(">=1.3.1"))
	@Inject(
		method = "getTranslationKey",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$blocks$autoAssignTranslationKey2(CallbackInfoReturnable<String> cir) {
		this.ensureTranslationKeyExists();
	}

	@Conditional(minecraftVersion = @Version(">=13w02 <13w24a"), gameSide = GameSide.CLIENT)
	@Inject(
		method = {
			"m_38282266",
			"loadSprites"
		},
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$blocks$autoAssignTranslationKey3(CallbackInfoReturnable<String> cir) {
		this.ensureTranslationKeyExists();
	}

	@Unique
	private void ensureTranslationKeyExists() {
		if (BlocksInit.TRANSLATION_KEY_EXISTS ? this.key == null : this._key == null) {
			NamespacedIdentifier identifier = BlockRegistry.getIdentifier((Block) (Object) this);

			if (identifier == null) {
				if (BlocksInit.TRANSLATION_KEY_EXISTS) {
					this.key = BlocksInit.TRANSLATION_KEY_HAS_TILE_PREFIX
						? "tile.unknown"
						: "unknown";
				} else {
					this._key = "tile.unknown";
				}
			} else {
				if (BlocksInit.TRANSLATION_KEY_EXISTS) {
					this.key = BlocksInit.TRANSLATION_KEY_HAS_TILE_PREFIX
						? Util.makeTranslationKey("tile", identifier)
						: Util.makeTranslationKey(identifier);
				} else {
					this._key = Util.makeTranslationKey("tile", identifier);
				}
			}
		}
	}

	@Override
	public String toString() {
		return "Block{" + BlockRegistryImpl.getIdentifier((Block) (Object) this) + "}";
	}

	@Conditional(minecraftVersion = @Version("<b1.0"))
	@Override
	public Block setKey(String key) {
		this._key = "tile." + key;
		return (Block) (Object) this;
	}

	@Conditional(minecraftVersion = @Version("<b1.0"))
	@Override
	public String getTranslationKey() {
		this.ensureTranslationKeyExists();
		return this._key;
	}
}
