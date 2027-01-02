package net.ornithemc.osl.items.impl.mixin.common;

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

import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.gen.feature.DungeonFeature;
import net.minecraft.world.gen.structure.FortressPieces;
import net.minecraft.world.gen.structure.MineshaftPieces;
import net.minecraft.world.gen.structure.StrongholdPieces.ChestCorridor;
import net.minecraft.world.gen.structure.StrongholdPieces.Library;
import net.minecraft.world.gen.structure.StrongholdPieces.RoomCrossing;
import net.minecraft.world.gen.structure.TemplePieces.DesertPyramid;
import net.minecraft.world.gen.structure.TemplePieces.JungleTemple;
import net.minecraft.world.gen.structure.VillagePieces.BlacksmithHouse;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.GameSide;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.core.impl.util.Util;
import net.ornithemc.osl.items.api.ItemRegistry;
import net.ornithemc.osl.items.api.item.ItemExtension;
import net.ornithemc.osl.items.impl.ItemRegistryImpl;
import net.ornithemc.osl.items.impl.ItemsInit;
import net.ornithemc.osl.items.impl.VanillaBlockItems;
import net.ornithemc.osl.items.impl.VanillaItems;
import net.ornithemc.osl.items.impl.item.ItemPostInit;
import net.ornithemc.osl.items.impl.item.LootTableMapper;
import net.ornithemc.osl.registries.api.registry.RegistryKeys;
import net.ornithemc.osl.registries.api.registry.SyncedRegistries;
import net.ornithemc.osl.registries.api.registry.sync.ArrayMapper;
import net.ornithemc.osl.registries.api.registry.sync.DynamicArray;
import net.ornithemc.osl.registries.api.registry.sync.IntegerMapMapper;

@Mixin(Item.class)
public class ItemMixin implements ItemExtension {

	@Shadow @Final @Mutable
	private static Item[] BY_ID;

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
	private static void osl$items$unlockItemRegistry(CallbackInfo ci) {
		ItemRegistryImpl.unlock();
	}

	@Conditional(minecraftVersion = @Version("<b1.4"))
	@Inject(
		method = "<clinit>",
		at = @At(
			value = "TAIL"
		)
	)
	private static void osl$items$registerItems1(CallbackInfo ci) {
		ItemRegistryImpl.registerItems();
		ItemRegistryImpl.registerUnknownItems();
	}

	@Conditional(minecraftVersion = @Version(">=b1.4"))
	@Inject(
		method = "<clinit>",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/stat/Stats;initItemStats()V"
		)
	)
	private static void osl$items$registerItems2(CallbackInfo ci) {
		ItemRegistryImpl.registerItems();
		ItemRegistryImpl.registerUnknownItems();
	}

	@Inject(
		method = "<clinit>",
		at = @At(
			value = "TAIL"
		)
	)
	private static void osl$items$registerArrayMappers(CallbackInfo ci) {
		SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("item/by_id"), ArrayMapper.of(() -> BY_ID, a -> BY_ID = a));

		if (ItemsInit.VILLAGER_TRADE_OFFER_ARRAYS) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("trade/buy_offer"), IntegerMapMapper.of(VillagerEntity.BUY_OFFERS));
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("trade/sell_offer"), IntegerMapMapper.of(VillagerEntity.SELL_OFFERS));
		}
		if (ItemsInit.BONUS_CHEST_IN_WORLD) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/bonus_chest"), LootTableMapper.of(WorldAccess.osl$items$getBonusChestLootEntries()));
		} else if (ItemsInit.BONUS_CHEST_IN_SERVER_WORLD) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/bonus_chest"), LootTableMapper.of(ServerWorld.BONUS_CHEST_LOOT_ENTRIES));
		}
		if (ItemsInit.DUNGEON_LOOT_ENTRIES) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/dungeon"), LootTableMapper.of(DungeonFeature.LOOT_ENTRIES));
		}
		if (ItemsInit.VILLAGE_BLACKSMITH_LOOT_ENTRIES) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/village_blacksmith"), LootTableMapper.of(BlacksmithHouse.LOOT_ENTRIES));
		}
		if (ItemsInit.STRONGHOLD_ALTAR_LOOT_ENTRIES) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/stronghold_corridor_altar"), LootTableMapper.of(ChestCorridor.LOOT_ENTRIES));
		}
		if (ItemsInit.STRONGHOLD_LIBRARY_LOOT_ENTRIES) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/stronghold_library"), LootTableMapper.of(Library.LOOT_ENTRIES));
		}
		if (ItemsInit.STRONGHOLD_STORE_ROOM_LOOT_ENTRIES) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/stronghold_store_room"), LootTableMapper.of(RoomCrossing.LOOT_ENTRIES));
		}
		if (ItemsInit.DESERT_TEMPLE_LOOT_ENTRIES) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/desert_pyramid"), LootTableMapper.of(DesertPyramid.LOOT_ENTRIES));
		}
		if (ItemsInit.JUNGLE_TEMPLE_LOOT_ENTRIES) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/jungle_temple_treasure"), LootTableMapper.of(JungleTemple.TREASURE_LOOT_ENTRIES));
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/jungle_temple_trap"), LootTableMapper.of(JungleTemple.TRAP_LOOT_ENTRIES));
		}
		if (ItemsInit.FORTRESS_LOOT_ENTRIES) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/fortress"), LootTableMapper.of(FortressPieces.FortressPiece.LOOT_ENTRIES));
		}
		if (ItemsInit.MINESHAFT_LOOT_ENTRIES) {
			SyncedRegistries.registerMapper(RegistryKeys.ITEM, NamespacedIdentifiers.from("loot/mineshaft"), LootTableMapper.of(MineshaftPieces.LOOT_ENTRIES));
		}

		for (Item item : Item.REGISTRY) {
			if (item instanceof ItemPostInit) {
				((ItemPostInit) item).osl$items$postInit();;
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
	private int osl$items$handleAutoAssignId(int id) {
		if (id == AUTO_ASSIGN_ID) {
			// the Item[] array must contain all items so this should
			// give us a valid ID for the Item registry to use.
			id = DynamicArray.length(BY_ID);

			// keep 0-255 free for all Vanilla block items
			if (id <= VanillaBlockItems.MAX_ID) {
				id = VanillaBlockItems.MAX_ID + 1;
			}

			// we offset by -256 because the constructor logic adds 256
			id -= VanillaItems.ITEM_ID_OFFSET;
		}

		return id;
	}

	@Inject(
		method = "<init>",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/item/Item;BY_ID:[Lnet/minecraft/item/Item;",
			opcode = Opcodes.GETSTATIC,
			args = "array=set"
		)
	)
	private void osl$items$growArrays(int id, CallbackInfo ci) {
		// the constructor logic adds 256
		int capacity = (id + VanillaItems.ITEM_ID_OFFSET) + 1;

		BY_ID = DynamicArray.grow(BY_ID, capacity);
	}

	@Conditional(minecraftVersion = @Version(">=b1.0"))
	@Inject(
		method = "getTranslationKey",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$blocks$autoAssignTranslationKey1(CallbackInfoReturnable<String> cir) {
		this.ensureTranslationKeyExists();
	}

	@Conditional(minecraftVersion = @Version(">=13w02 <13w24a"), gameSide = GameSide.CLIENT)
	@Inject(
		method = "loadSprites",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$blocks$autoAssignTranslationKey3(CallbackInfoReturnable<String> cir) {
		this.ensureTranslationKeyExists();
	}

	@Unique
	private void ensureTranslationKeyExists() {
		if (ItemsInit.TRANSLATION_KEY_EXISTS ? this.key == null : this._key == null) {
			NamespacedIdentifier identifier = ItemRegistry.getIdentifier((Item) (Object) this);

			if (identifier == null) {
				if (ItemsInit.TRANSLATION_KEY_EXISTS) {
					this.key = ItemsInit.TRANSLATION_KEY_HAS_ITEM_PREFIX
						? "item.unknown"
						: "unknown";
				} else {
					this._key = "item.unknown";
				}
			} else {
				if (ItemsInit.TRANSLATION_KEY_EXISTS) {
					this.key = ItemsInit.TRANSLATION_KEY_HAS_ITEM_PREFIX
						? Util.makeTranslationKey("item", identifier)
						: Util.makeTranslationKey(identifier);
				} else {
					this._key = Util.makeTranslationKey("item", identifier);
				}
			}
		}
	}

	@Conditional(minecraftVersion = @Version("<b1.0"))
	@Override
	public Item setKey(String key) {
		this._key = "item." + key;
		return (Item) (Object) this;
	}

	@Conditional(minecraftVersion = @Version("<b1.0"))
	@Override
	public String getTranslationKey() {
		this.ensureTranslationKeyExists();
		return this._key;
	}
}
