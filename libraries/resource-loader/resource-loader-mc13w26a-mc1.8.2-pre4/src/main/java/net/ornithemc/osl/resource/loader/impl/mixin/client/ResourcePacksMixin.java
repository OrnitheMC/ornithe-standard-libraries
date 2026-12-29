package net.ornithemc.osl.resource.loader.impl.mixin.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.resource.pack.CustomResourcePack;
import net.minecraft.client.resource.pack.ResourcePacks;

import net.ornithemc.osl.resource.loader.api.resource.pack.PackPosition;
import net.ornithemc.osl.resource.loader.api.resource.pack.ResourcePack;
import net.ornithemc.osl.resource.loader.api.resource.repository.ClientPackSource;
import net.ornithemc.osl.resource.loader.api.resource.repository.PackSourcePosition;
import net.ornithemc.osl.resource.loader.api.resource.repository.ResourcePackRepository;
import net.ornithemc.osl.resource.loader.api.resource.repository.ResourcePackSummary;
import net.ornithemc.osl.resource.loader.impl.ClientResourcePacks;
import net.ornithemc.osl.resource.loader.impl.adapter.WrappedResourcePack;
import net.ornithemc.osl.resource.loader.impl.resource.repository.BundledModResourcePacks;
import net.ornithemc.osl.resource.loader.impl.resource.repository.DirectoryPackSource;
import net.ornithemc.osl.resource.loader.impl.resource.repository.SimpleResourcePackRepository;

@Mixin(ResourcePacks.class)
public class ResourcePacksMixin implements ResourcePackRepository.Source {

	@Shadow @Final
	private List<ResourcePacks.UnopenedPack> availablePacks;
	@Shadow @Final
	private List<ResourcePacks.UnopenedPack> selectedPacks;
	@Shadow @Final
	private net.minecraft.client.resource.pack.ResourcePack defaultPack;

	@Unique
	private SimpleResourcePackRepository packRepository;
	@Unique
	private Map<String, ResourcePacks.UnopenedPack> availablePacksById;

	@Unique
	private boolean vanillaReloading;
	@Unique
	private boolean reloading;

	@Shadow
	private void reload() { }

	@Inject(
		method = "<init>",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/resource/pack/ResourcePacks;reload()V"
		)
	)
	private void osl$resource_loader$initAvailable(CallbackInfo ci) {
		this.packRepository = SimpleResourcePackRepository.client();
		this.availablePacksById = new HashMap<>();

		this.packRepository.reset();
		this.packRepository.setCallbacks(null, this::selectionChanged);

		this.packRepository.addSource(new ClientResourcePacks((ResourcePacks) (Object) this), PackSourcePosition.FIRST);
		this.packRepository.addSource(BundledModResourcePacks.client());
		this.packRepository.addSource(this); // resourcepacks/ directory source

		this.packRepository.init();
//		this.packRepository.reload(); // handled by Vanilla
	}

	@Inject(
		method = "<init>",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$resource_loader$initSelection(CallbackInfo ci) {
		this.updateSelection();
	}

	@Inject(
		method = "reload",
		cancellable = true,
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$resource_loader$startReload(CallbackInfo ci) {
		if (!this.vanillaReloading) {
			this.vanillaReloading = true;

			if (!this.reloading) {
				this.packRepository.reload();

				// cancel this call as the pack repository will trigger
				// another recursive call through this.loadResourcePacks
				ci.cancel();
			}
		}
	}

	@Inject(
		method = "reload",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$resource_loader$endReload(CallbackInfo ci) {
		this.vanillaReloading = false;
	}

	@Inject(
		method = "setSelectedPacks",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$resource_loader$updateSelection(CallbackInfo ci) {
		this.updateSelection();
	}

	@Override
	public void loadResourcePacks(Consumer<ResourcePackSummary> consumer) {
		this.reloading = true;
		this.reload();
		this.reloading = false;

		this.availablePacksById.clear();

		for (ResourcePacks.UnopenedPack pack : this.availablePacks) {
			ResourcePack resourcePack = new WrappedResourcePack(pack.open());
			ResourcePackSummary summary = ResourcePackSummary.create(
				resourcePack,
				this.packId(pack),
				false,
				false,
				PackPosition.TOP
			);

			if (summary != null) {
				this.availablePacksById.put(summary.getId(), pack);
				consumer.accept(summary);
			}
		}
	}

	@Unique
	private void updateSelection() {
		this.packRepository.setSelectedPacks(this.selectedPacks.stream().map(this::packId).collect(Collectors.toList()));
	}

	@Unique
	private void selectionChanged() {
		this.selectedPacks.clear();

		for (ResourcePackSummary summary : this.packRepository.getSelectedPacks()) {
			ResourcePacks.UnopenedPack pack = this.availablePacksById.get(summary.getId());

			// vanilla and server packs are handled separately
			if (pack != null) {
				this.selectedPacks.add(pack);
			}
		}
	}

	@Unique
	private String packId(ResourcePacks.UnopenedPack unopenedPack) {
		net.minecraft.client.resource.pack.ResourcePack pack = unopenedPack.open();

		if (pack == this.defaultPack) {
			return ClientPackSource.DEFAULT_PACK_ID;
		} else if (ClientResourcePacks.NEW_RESOURCE_PACKS_GUI && pack == ((ResourcePacks)(Object)this).getServerResourcePack() /* @Shadow field/method would fail in 1.6! */) {
			return ClientPackSource.SERVER_PACK_ID;
		} else if (pack instanceof CustomResourcePack) {
			return DirectoryPackSource.packId(((CustomResourcePackAccess) pack).accessFile().toPath());
		} else {
			return "resourcepack/" + pack.getName();
		}
	}
}
