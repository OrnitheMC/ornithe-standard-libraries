package net.ornithemc.osl.resource.loader.impl.adapter;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceReload;
import net.minecraft.resource.pack.Pack;
import net.minecraft.util.Unit;
import net.minecraft.util.profiler.DummyProfiler;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.resource.loader.api.resource.Resource;
import net.ornithemc.osl.resource.loader.api.resource.pack.ResourcePack;
import net.ornithemc.osl.resource.loader.api.resource.reload.ReloadStep;
import net.ornithemc.osl.resource.loader.api.resource.reload.ResourceReloader;
import net.ornithemc.osl.resource.loader.impl.resource.manager.SimpleReloadableResourceManager;

public class ResourceManagerAdapter implements net.minecraft.resource.manager.ReloadableResourceManager {

	private final SimpleReloadableResourceManager resourceManager;
	private final ResourceReloaderIdentifier reloaderIdentifier;

	public ResourceManagerAdapter(SimpleReloadableResourceManager resourceManager, ResourceReloaderIdentifier reloaderIdentifier) {
		this.resourceManager = resourceManager;
		this.reloaderIdentifier = reloaderIdentifier;
	}

	@Override
	public void add(Pack pack) {
		this.resourceManager.add(this.wrapPack(pack));
	}

	@Override
	public Set<String> getNamespaces() {
		return this.resourceManager.getNamespaces();
	}

	@Override
	public net.minecraft.resource.Resource getResource(Identifier location) throws IOException {
		return this.wrapResource(location, this.resourceManager.getResource(location));
	}

	@Override
	public List<net.minecraft.resource.Resource> getResources(Identifier location) throws IOException {
		return this.wrapResources(this.resourceManager.getResourceStack(location));
	}

	@Override
	public Collection<Identifier> listResources(String directory, Predicate<String> filter) {
		return this.resourceManager.findResources(directory, location -> filter.test(location.identifier())).keySet().stream().map(Adapters::identifier).collect(Collectors.toList());
	}

	@Override
	public boolean hasResource(Identifier location) {
		return this.resourceManager.hasResource(location);
	}

	@Override
	public void addListener(net.minecraft.resource.manager.ResourceReloadListener listener) {
		NamespacedIdentifier identifier = this.reloaderIdentifier.identify(listener);
		ResourceReloader reloader = new WrappedResourceReloadListener(listener);

		if (identifier == null) {
			this.resourceManager.addReloader(reloader);
		} else {
			this.resourceManager.registerReloader(identifier, reloader);
		}
	}

	@Override
	public ResourceReload createQueuedReload(Executor backgroundExecutor, Executor mainThreadExecutor, CompletableFuture<Unit> initialTask) {
		return new ResourceReloadAdapter(this.resourceManager.startPartialReload(backgroundExecutor, mainThreadExecutor, initialTask));
	}

	@Override
	public ResourceReload createFullReload(Executor backgroundExecutor, Executor mainThreadExecutor, CompletableFuture<Unit> initialTask, List<Pack> selectedPacks) {
		return new ResourceReloadAdapter(this.resourceManager.startReload(this.wrapPacks(selectedPacks), backgroundExecutor, mainThreadExecutor, initialTask));
	}

	@Override
	public CompletableFuture<Unit> reload(Executor backgroundExecutor, Executor mainThreadExecutor, List<Pack> selectedPacks, CompletableFuture<Unit> initialTask) {
		return this.resourceManager.startReload(this.wrapPacks(selectedPacks), backgroundExecutor, mainThreadExecutor, initialTask).result().thenApply(u -> Unit.INSTANCE);
	}

	private net.minecraft.resource.Resource wrapResource(NamespacedIdentifier location, Optional<Resource> resource) throws IOException {
		if (resource.isPresent()) {
			return new ResourceAdapter(resource.get());
		}

		throw new FileNotFoundException(location.toString());
	}

	private List<net.minecraft.resource.Resource> wrapResources(List<Resource> resources) throws IOException {
		List<net.minecraft.resource.Resource> wrappedResources = new ArrayList<>();

		for (Resource resource : resources) {
			wrappedResources.add(new ResourceAdapter(resource));
		}

		return Collections.unmodifiableList(wrappedResources);
	}

	private ResourcePack wrapPack(Pack pack) {
		if (pack instanceof ResourcePackAdapter) {
			return ((ResourcePackAdapter) pack).pack;
		} else {
			return new WrappedPack(pack);
		}
	}

	private List<ResourcePack> wrapPacks(List<Pack> packs) {
		return packs.stream().map(this::wrapPack).collect(Collectors.toList());
	}

	private class WrappedResourceReloadListener implements ResourceReloader {

		private final net.minecraft.resource.manager.ResourceReloadListener listener;

		private WrappedResourceReloadListener(net.minecraft.resource.manager.ResourceReloadListener listener) {
			this.listener = listener;
		}

		@Override
		public String getName() {
			return this.listener.getClass().getSimpleName();
		}

		@Override
		public void prepareSharedState(SharedState state) {
		}

		@Override
		public CompletableFuture<Void> reloadResources(SharedState state, ReloadStep previousStep, Executor reloadExecutor, Executor applyExecutor) {
			if (state.resourceManager() == ResourceManagerAdapter.this.resourceManager) {
				return this.listener.reload(previousStep::await, ResourceManagerAdapter.this, DummyProfiler.INSTANCE, DummyProfiler.INSTANCE, reloadExecutor, applyExecutor);
			} else {
				throw new IllegalStateException("Woah there, who hijacked the resource manager?");
			}
		}
	}
}
