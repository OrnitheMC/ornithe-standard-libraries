package net.ornithemc.osl.resource.loader.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import net.ornithemc.osl.lifecycle.api.world.WorldData;
import net.ornithemc.osl.lifecycle.api.world.WorldSave;
import net.ornithemc.osl.resource.loader.api.resource.repository.ResourcePackSummary;
import net.ornithemc.osl.resource.loader.api.world.WorldDataExtension;
import net.ornithemc.osl.resource.loader.impl.resource.manager.SimpleReloadableResourceManager;
import net.ornithemc.osl.resource.loader.impl.resource.repository.BundledModResourcePacks;
import net.ornithemc.osl.resource.loader.impl.resource.repository.DirectoryPackSource;
import net.ornithemc.osl.resource.loader.impl.resource.repository.SimpleResourcePackRepository;

public final class ServerResourceManager {

	private final SimpleResourcePackRepository packRepository = SimpleResourcePackRepository.server();
	private final SimpleReloadableResourceManager resourceManager = SimpleReloadableResourceManager.server();

	private final DataPackServer server;

	public ServerResourceManager(DataPackServer server) {
		this.server = server;

		this.server.addCrashListener((report, section) -> {
			section.addDetail("Data Packs", () -> {
				return this.packRepository.getSelectedPacks().stream()
					.map(summary -> {
						String s = summary.getId();
						if (!summary.getCompatibility().isCompatible()) {
							s += " (incompatible)";
						}

						return s;
					})
					.collect(Collectors.joining(", "));
			});
		});
	}

	public void loadDataPacks(WorldSave world) {
		this.packRepository.reset();
		this.packRepository.setCallbacks(null, null);

		this.packRepository.addSource(new ServerResourcePacks());
		this.packRepository.addSource(BundledModResourcePacks.server());
		this.packRepository.addSource(new DirectoryPackSource(world.directory().resolve("datapacks")));

		this.packRepository.init();
		this.packRepository.reload();

		List<String> packsToSelect = new ArrayList<>();

		for (String id : ((WorldDataExtension) world.data()).getEnabledDataPacks()) {
			ResourcePackSummary pack = this.packRepository.getPack(id);

			if (pack == null) {
				ResourceLoader.LOGGER.warn("Missing data pack {}", id);
			} else {
				packsToSelect.add(id);
			}
		}

		this.packRepository.setSelectedPacks(packsToSelect);

		this.resourceManager.reset();
		this.resourceManager.addAll(this.packRepository.openSelectedPacks());

		this.server.registerDataReloaders(this.resourceManager);

		this.resourceManager.init();
//		this.resourceManager.partialReload(); // unnecessary since full reload follows

		this.reloadDataPacks(world.data());
	}

	public void reloadDataPacks(WorldData data) {
		List<ResourcePackSummary> packsToSelect = new ArrayList<>(this.packRepository.getSelectedPacks());

		for (ResourcePackSummary pack : this.packRepository.getUnselectedPacks()) {
			if (!((WorldDataExtension) data).getDisabledDataPacks().contains(pack.getId())) {
				ResourceLoader.LOGGER.info("Found new data pack {}, loading it automatically", pack.getId());

				pack.getDefaultPosition().insert(packsToSelect, pack, false);
			}
		}

		this.packRepository.setSelectedPacks(packsToSelect.stream().map(ResourcePackSummary::getId).collect(Collectors.toList()));		

		try {
			this.resourceManager.reload(this.packRepository.openSelectedPacks());
		} catch (Throwable t) {
			ResourceLoader.LOGGER.error("Failed to reload data packs", t);
		}

		((WorldDataExtension) data).getEnabledDataPacks().clear();
		((WorldDataExtension) data).getDisabledDataPacks().clear();

		for (ResourcePackSummary pack : this.packRepository.getUnselectedPacks()) {
			((WorldDataExtension) data).getDisabledDataPacks().add(pack.getId());
		}
		for (ResourcePackSummary pack : this.packRepository.getSelectedPacks()) {
			((WorldDataExtension) data).getEnabledDataPacks().add(pack.getId());
		}
	}
}
