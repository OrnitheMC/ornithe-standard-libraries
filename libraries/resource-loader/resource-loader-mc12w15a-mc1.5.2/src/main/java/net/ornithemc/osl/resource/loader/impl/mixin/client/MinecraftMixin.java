package net.ornithemc.osl.resource.loader.impl.mixin.client;

import java.util.stream.Collectors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.server.integrated.IntegratedServer;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.crashreports.api.crash.CrashReportDetail;
import net.ornithemc.osl.crashreports.impl.crash.ModifiableCrashReportSection;
import net.ornithemc.osl.resource.loader.api.client.MinecraftExtension;
import net.ornithemc.osl.resource.loader.api.client.resource.reload.AssetsReloaders;
import net.ornithemc.osl.resource.loader.api.resource.reload.ResourceReloader;
import net.ornithemc.osl.resource.loader.impl.ResourceLoader;
import net.ornithemc.osl.resource.loader.impl.resource.manager.SimpleReloadableResourceManager;
import net.ornithemc.osl.resource.loader.impl.resource.repository.SimpleResourcePackRepository;

@Mixin(Minecraft.class)
public class MinecraftMixin implements MinecraftExtension {

	private static final boolean TEXTURE_PACK_IN_CRASH_REPORT = MinecraftVersion.resolve().compareTo("1.3.1") >= 0;
	private static final boolean INTEGRATED_SERVER_EXISTS = MinecraftVersion.resolve().compareTo("12w21a") >= 0;

	@Shadow
	private TextureManager textureManager;
	@Shadow
	private WorldRenderer worldRenderer;

	@Conditional(minecraftVersion = @Version(">=12w21a"))
	@Shadow
	private IntegratedServer server;

	@Unique
	private SimpleResourcePackRepository packRepository;
	@Unique
	private SimpleReloadableResourceManager resourceManager;

	@Inject(
		method = "<init>",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$resource_loader$modifyCrashReports(CallbackInfo ci) {
		Minecraft minecraft = (Minecraft) (Object) this;

		minecraft.addCrashListener((report, section) -> {
			ModifiableCrashReportSection modifiableSection = (ModifiableCrashReportSection) section;
			CrashReportDetail<String> detail = () -> {
				return this.packRepository.getSelectedPacks().stream()
						.map(summary -> {
							String s = summary.getId();
							if (!summary.getCompatibility().isCompatible()) {
								s += " (incompatible)";
							}

							return s;
						})
						.collect(Collectors.joining(", "));
			};

			if (TEXTURE_PACK_IN_CRASH_REPORT) {
				modifiableSection.replaceDetail("Texture Pack", "Resource Packs", detail);
			} else {
				modifiableSection.addDetail("Resource Packs", detail);
			}
		});
	}

	@Inject(
		method = "init",
		at = @At(
			value = "NEW",
			target = "net/minecraft/client/resource/pack/TexturePacks"
		)
	)
	private void osl$resource_loader$initPackRepository(CallbackInfo ci) {
		this.packRepository = SimpleResourcePackRepository.client();
	}

	@Inject(
		method = "init",
		at = @At(
			value = "NEW",
			target = "net/minecraft/client/render/texture/TextureManager"
		)
	)
	private void osl$resource_loader$setResourceManager(CallbackInfo ci) {
		this.resourceManager = SimpleReloadableResourceManager.client();

		this.resourceManager.reset();
		this.resourceManager.addAll(this.packRepository.openSelectedPacks());

		this.reloadResources();
	}

	@Inject(
		method = "init",
		at = @At(
			value = "NEW",
			target = "net/minecraft/client/gui/GameGui" // after all Vanilla reload listeners
		)
	)
	private void osl$resource_loader$initResourceManager(CallbackInfo ci) {
		this.resourceManager.registerReloadedReloader(AssetsReloaders.TEXTURE_MANAGER, (ResourceReloader) this.textureManager);

		this.resourceManager.init();
		// Vanilla reloaders are triggered when registered
		// OSL reloaders are queued and reloaded at once
		this.resourceManager.partialReload();
	}

	@Conditional(minecraftVersion = @Version(">=13w01a"))
	@Redirect(
		method = "tick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/world/WorldRenderer;reload()V",
			ordinal = 0
		)
	)
	private void osl$resource_loader$cancelWorldRendererReload(WorldRenderer worldRenderer) {
		// WorldRenderer reload is handled in Minecraft.reloadResources()
	}

	@Override
	public void reloadResources() {
		if (INTEGRATED_SERVER_EXISTS && this.server != null) {
			this.server.reloadResources();
		}

		this.packRepository.reload();

		try { 
			this.resourceManager.reload(this.packRepository.openSelectedPacks());
		} catch (RuntimeException e) {
			ResourceLoader.LOGGER.warn("Error while reloading resources", e);
		}

		if (this.worldRenderer != null) {
			this.worldRenderer.reload();
		}
	}
}
