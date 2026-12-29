package net.ornithemc.osl.resource.loader.impl.mixin.common;

import java.io.File;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.server.AdvancementManager;
import net.minecraft.server.FunctionManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.gen.loot.LootTableManager;
import net.minecraft.world.storage.WorldStorage;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.executors.api.MainThreadExecutor;
import net.ornithemc.osl.lifecycle.api.world.WorldSave;
import net.ornithemc.osl.resource.loader.api.resource.manager.ReloadableResourceManager;
import net.ornithemc.osl.resource.loader.api.resource.reload.ResourceReloader;
import net.ornithemc.osl.resource.loader.api.server.MinecraftServerExtension;
import net.ornithemc.osl.resource.loader.api.server.resource.reload.DataReloaders;
import net.ornithemc.osl.resource.loader.impl.DataPackServer;
import net.ornithemc.osl.resource.loader.impl.ServerResourceManager;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements MainThreadExecutor, MinecraftServerExtension, DataPackServer {

	private static final boolean LOOT_TABLE_MANAGER_EXISTS = MinecraftVersion.resolve().compareTo("15w43a") >= 0;
	private static final boolean FUNCTION_MANAGER_EXISTS = MinecraftVersion.resolve().compareTo("1.12-pre1") >= 0;
	private static final boolean ADVANCEMENT_MANAGER_EXISTS = MinecraftVersion.resolve().compareTo("17w13a") >= 0;
	private static final boolean STRUCTURE_MANAGER_EXISTS = MinecraftVersion.resolve().compareTo("15w31a") >= 0;
	private static final boolean PLAYER_MANAGER_IS_RELOADER = MinecraftVersion.resolve().compareTo("17w15a") >= 0;

	@Shadow
	private PlayerManager playerManager;
	@Shadow
	protected ServerWorld[] worlds;

	@Unique
	protected ServerResourceManager resourceManager;
	@Unique
	protected WorldStorage worldStorage;

	@Conditional(minecraftVersion = @Version(">=15w43a"))
	@Unique
	private LootTableManager lootTables;
	@Conditional(minecraftVersion = @Version(">=1.12-pre1"))
	@Unique
	private FunctionManager functions;
	@Conditional(minecraftVersion = @Version(">=17w13a"))
	@Unique
	private AdvancementManager advancements;

	@Inject(
		method = "<init>*",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$resource_loader$initDataPacks(CallbackInfo ci) {
		this.resourceManager = new ServerResourceManager(this);
	}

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

	@Conditional(minecraftVersion = @Version(">=17w18a"))
	@Redirect(
		method = "reloadResources",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/gen/loot/LootTableManager;reload()V"
		)
	)
	private void osl$resource_loader$cancelLootTablesReload(LootTableManager lootTables) {
		// the loot table manager is added as a resource reload listener
	}

	@Conditional(minecraftVersion = @Version(">=17w18a"))
	@Redirect(
		method = "reloadResources",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/AdvancementManager;reload()V"
		)
	)
	private void osl$resource_loader$cancelAdvancementsReload(AdvancementManager advancements) {
		// the advancement manager is added as a resource reload listener
	}

	@Conditional(minecraftVersion = @Version(">=1.12-pre1"))
	@Redirect(
		method = "reloadResources",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/FunctionManager;reload()V"
		)
	)
	private void osl$resource_loader$cancelFunctionsReload(FunctionManager functions) {
		// the function manager is added as a resource reload listener
	}

	@Conditional(minecraftVersion = @Version(">=17w18a"))
	@Inject(
		method = "reloadResources",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/PlayerManager;reloadResources()V"
		)
	)
	private void osl$resource_loader$reloadResources(CallbackInfo ci) {
		this.resourceManager.reloadDataPacks(this.worlds[0].getData());
	}

	@Conditional(minecraftVersion = @Version(">=15w43a"))
	@Override
	public LootTableManager getLootTables() {
		return this.lootTables;
	}

	@Conditional(minecraftVersion = @Version(">=1.12-pre1"))
	@Overwrite
	public FunctionManager getFunctions() {
		return this.functions;
	}

	@Conditional(minecraftVersion = @Version(">=17w13a"))
	@Overwrite
	public AdvancementManager getAdvancements() {
		return this.advancements;
	}

	@Conditional(minecraftVersion = @Version("<17w18a"))
	@Override
	public void reloadResources() {
		if (this.isRunningOnSameThread()) {
			this.resourceManager.reloadDataPacks(this.worlds[0].getData());
			if (PLAYER_MANAGER_IS_RELOADER) {
				this.playerManager.reloadResources();
			}
		} else {
			this.execute(this::reloadResources);
		}
	}

	@Override
	public void initDataPacks(WorldSave world) {
		File dataDir = new File(world.directory().toFile(), "data");

		if (LOOT_TABLE_MANAGER_EXISTS) {
			this.lootTables = new LootTableManager(new File(dataDir, "loot_tables"));
		}
		if (FUNCTION_MANAGER_EXISTS) {
			this.functions = new FunctionManager(new File(dataDir, "functions"), (MinecraftServer) (Object) this);
		}
		if (ADVANCEMENT_MANAGER_EXISTS) {
			this.advancements = new AdvancementManager(new File(dataDir, "advancements"));
		}

		this.resourceManager.loadDataPacks(world);
	}

	@Override
	public void registerDataReloaders(ReloadableResourceManager resourceManager) {
		// Vanilla's data reloaders all trigger a reload in <init>
		// we cancel those since we do a full reload here anyway
//		resourceManager.registerReloader(DataReloaders.CRAFTING_MANAGER, new RecipesManager()); // TODO
		if (LOOT_TABLE_MANAGER_EXISTS) {
			resourceManager.registerReloader(DataReloaders.LOOT_TABLE_MANAGER, (ResourceReloader) this.lootTables);
		}
		if (FUNCTION_MANAGER_EXISTS) {
			resourceManager.registerReloader(DataReloaders.FUNCTION_MANAGER, (ResourceReloader) this.functions);
		}
		if (ADVANCEMENT_MANAGER_EXISTS) {
			resourceManager.registerReloader(DataReloaders.ADVANCEMENT_MANAGER, (ResourceReloader) this.advancements);
		}
		if (STRUCTURE_MANAGER_EXISTS) {
			resourceManager.registerReloader(DataReloaders.STRUCTURE_MANAGER, (ResourceReloader) this.worldStorage.getStructureManager());
		}

		this.worldStorage = null;
	}
}
