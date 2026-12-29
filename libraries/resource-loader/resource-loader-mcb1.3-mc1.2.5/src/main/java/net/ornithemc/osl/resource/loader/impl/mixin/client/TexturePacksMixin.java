package net.ornithemc.osl.resource.loader.impl.mixin.client;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.pack.TexturePack;
import net.minecraft.client.resource.pack.TexturePacks;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager;
import net.ornithemc.osl.resource.loader.api.resource.pack.PackPosition;
import net.ornithemc.osl.resource.loader.api.resource.pack.ResourcePack;
import net.ornithemc.osl.resource.loader.api.resource.repository.ClientPackSource;
import net.ornithemc.osl.resource.loader.api.resource.repository.PackSourcePosition;
import net.ornithemc.osl.resource.loader.api.resource.repository.ResourcePackRepository;
import net.ornithemc.osl.resource.loader.api.resource.repository.ResourcePackSummary;
import net.ornithemc.osl.resource.loader.impl.ClientResourcePacks;
import net.ornithemc.osl.resource.loader.impl.DirectoryTexturePack;
import net.ornithemc.osl.resource.loader.impl.access.TexturePacksAccess;
import net.ornithemc.osl.resource.loader.impl.adapter.ResourceManagerAdapter;
import net.ornithemc.osl.resource.loader.impl.adapter.WrappedTexturePack;
import net.ornithemc.osl.resource.loader.impl.resource.repository.BundledModResourcePacks;
import net.ornithemc.osl.resource.loader.impl.resource.repository.DirectoryPackSource;
import net.ornithemc.osl.resource.loader.impl.resource.repository.SimpleResourcePackRepository;

@Mixin(TexturePacks.class)
public class TexturePacksMixin implements TexturePacksAccess, ResourcePackRepository.Source {

	private static final boolean DIRECTORY_TEXTURE_PACKS_SUPPORTED = MinecraftVersion.resolve().compareTo("12w08a") >= 0;

	@Shadow
	private Minecraft minecraft;
	@Shadow
	private List<TexturePack> availablePacks;
	@Shadow
	private Map<String, TexturePack> availablePacksByKey;
	@Shadow
	private TexturePack defaultPack;
	@Shadow
	private TexturePack selectedPack;
	@Shadow
	private String selectedPackName;

	@Unique
	private SimpleResourcePackRepository packRepository;
	@Unique
	private TexturePack resourceManager;
	@Unique
	private Map<String, TexturePack> availablePacksById;

	@Unique
	private TexturePack actuallySelected;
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
			target = "Lnet/minecraft/client/resource/pack/TexturePacks;reload()V"
		)
	)
	private void osl$resource_loader$initResourcePackRepository(CallbackInfo ci) {
		this.packRepository = SimpleResourcePackRepository.client();
		// wrap the ResourceManager into a texture pack, and set this as selected
		// this way we don't have to redirect every call to TexturePack::getResource!
		this.resourceManager = new ResourceManagerAdapter(ResourceManager.client());
		this.availablePacksById = new HashMap<>();

		this.packRepository.reset();
		this.packRepository.setCallbacks(null, this::selectionChanged);

		this.packRepository.addSource(new ClientResourcePacks((TexturePacks) (Object) this), PackSourcePosition.FIRST);
		this.packRepository.addSource(BundledModResourcePacks.client());
		this.packRepository.addSource(this); // texturepacks/ directory source

		this.packRepository.init();
//		this.packRepository.reload(); // handled by Vanilla
	}

	@Inject(
		method = "<init>",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/resource/pack/TexturePack;open()V"
		)
	)
	private void osl$resource_loader$initSelected(CallbackInfo ci) {
		TexturePack selected = this.defaultPack;

		for (TexturePack pack : this.availablePacks) {
			if (pack.name.equals(this.minecraft.options.skin)) {
				selected = pack;
			}
		}

		this.selectPack(selected);
	}

	@Inject(
		method = "select",
		cancellable = true,
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$resource_loader$select(TexturePack pack, CallbackInfoReturnable<Boolean> cir) {
		if (pack == this.actuallySelected) {
			cir.setReturnValue(false);
		}
	}

	@Inject(
		method = "select",
		at = @At(
			value = "RETURN",
			ordinal = 1 // only on texture pack change
		)
	)
	private void osl$resource_loader$selected(TexturePack pack, CallbackInfoReturnable<Boolean> cir) {
		this.selectPack(this.selectedPack);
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

	@Conditional(minecraftVersion = @Version("<12w08a"))
	@Inject(
		method = "reload",
		at = @At(
			value = "INVOKE",
			target = "Ljava/io/File;isFile()Z"
		)
	)
	private void osl$resource_loader$supportDirectoryTexturePacks(CallbackInfo ci, @Local  ArrayList<TexturePack> packs, @Local File file) {
		if (file.isDirectory() && new File(file, "pack.txt").exists()) {
			String key = file.getName() + ":folder:" + file.lastModified();

			try {
				if (!this.availablePacksByKey.containsKey(key)) {
					TexturePack pack = new DirectoryTexturePack(file);
					pack.key = key;
					this.availablePacksByKey.put(key, pack);
					pack.load(this.minecraft);
				}

				TexturePack pack = this.availablePacksByKey.get(key);
				if (pack.name.equals(this.selectedPackName)) {
					this.selectedPack = pack;
				}

				packs.add(pack);
			} catch (Throwable t) {
				// throws clause patches are missing but TexturePack.load could throw an IOException
				if (t instanceof IOException) {
					t.printStackTrace();
				} else {
					throw t;
				}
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

		if (this.actuallySelected != this.resourceManager) {
			this.actuallySelected = this.selectedPack;
			this.selectedPack = this.resourceManager;
		}
	}

	@Override
	public void loadResourcePacks(Consumer<ResourcePackSummary> consumer) {
		this.reloading = true;
		this.reload();
		this.reloading = false;

		this.availablePacksById.clear();

		for (TexturePack pack : this.availablePacks) {
			if (pack == this.defaultPack) {
				continue;
			}

			ResourcePack resourcePack = new WrappedTexturePack(pack);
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

	@Override
	public TexturePack osl$resource_loader$getDefaultPack() {
		return this.defaultPack;
	}

	@Override
	public TexturePack osl$resource_loader$getActuallySelected() {
		return this.actuallySelected;
	}

	@Unique
	private void selectPack(TexturePack pack) {
		this.actuallySelected = pack;
		this.selectedPack = this.resourceManager;

		if (pack == null || pack == this.defaultPack) {
			this.packRepository.setSelectedPacks(Collections.emptyList());
		} else {
			this.packRepository.setSelectedPacks(Collections.singletonList(this.packId(pack)));
		}
	}

	@Unique
	private void selectionChanged() {
		this.actuallySelected = this.defaultPack;

		for (ResourcePackSummary summary : this.packRepository.getSelectedPacks()) {
			TexturePack pack = this.availablePacksById.get(summary.getId());

			// vanilla pack is handled separately
			if (pack != null) {
				this.actuallySelected = pack;
			}
		}
	}

	@Unique
	private String packId(TexturePack pack) {
		if (pack == this.defaultPack) {
			return ClientPackSource.DEFAULT_PACK_ID;
		} else if (pack instanceof ZippedTexturePackAccess) {
			return DirectoryPackSource.packId(((ZippedTexturePackAccess) pack).accessFile().toPath());
		} else if (DIRECTORY_TEXTURE_PACKS_SUPPORTED && pack instanceof DirectoryTexturePackAccess) {
			return DirectoryPackSource.packId(((DirectoryTexturePackAccess) pack).accessFile().toPath());
		} else if (!DIRECTORY_TEXTURE_PACKS_SUPPORTED && pack instanceof DirectoryTexturePack) {
			return DirectoryPackSource.packId(((DirectoryTexturePack) pack).file.toPath());
		} else {
			return "texturepack/" + pack.name;
		}
	}
}
