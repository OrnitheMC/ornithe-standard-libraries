package net.ornithemc.osl.resource.loader.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.server.AdvancementManager;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.gen.loot.LootTableManager;
import net.minecraft.world.storage.WorldStorage;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.resource.loader.impl.mixin.common.MinecraftServerMixin;

@Mixin(IntegratedServer.class)
public abstract class IntegratedServerMixin extends MinecraftServerMixin {

	@Conditional(minecraftVersion = @Version(">=15w31a"))
	@Inject(
		method = "loadWorld",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/storage/WorldStorageSource;get(Ljava/lang/String;Z)Lnet/minecraft/world/storage/WorldStorage;",
			shift = Shift.BY,
			by = 2 // after local store
		)
	)
	private void osl$resource_loader$captureWorldStorage(CallbackInfo ci, @Local WorldStorage storage) {
		this.worldStorage = storage;
	}

	@Conditional(minecraftVersion = @Version(">=15w43a <17w18a"))
	@Redirect(
		method = "m_90502033",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/gen/loot/LootTableManager;reload()V"
		)
	)
	private void osl$resource_loader$cancelLootTablesReload(LootTableManager lootTables) {
		// the loot table manager is added as a resource reload listener
	}

	@Conditional(minecraftVersion = @Version(">=17w15a <17w18a"))
	@Redirect(
		method = "m_90502033",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/AdvancementManager;reload()V"
		)
	)
	private void osl$resource_loader$cancelAdvancementsReload(AdvancementManager advancements) {
		// the advancement manager is added as a resource reload listener
	}

	@Conditional(minecraftVersion = @Version(">=15w43a <17w15a"))
	@Inject(
		method = "m_90502033",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/gen/loot/LootTableManager;reload()V",
			shift = Shift.AFTER
		)
	)
	private void osl$resource_loader$reloadResourcesPreAdvancements(CallbackInfo ci) {
		this.resourceManager.reloadDataPacks(this.worlds[0].getData());
	}

	@Conditional(minecraftVersion = @Version(">=17w15a <17w18a"))
	@Inject(
		method = "m_90502033",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/PlayerManager;reloadResources()V"
		)
	)
	private void osl$resource_loader$reloadResourcesPostAdvancements(CallbackInfo ci) {
		this.resourceManager.reloadDataPacks(this.worlds[0].getData());
	}
}
