package net.ornithemc.osl.resource.loader.impl.adapter;

import java.util.concurrent.CompletableFuture;

import net.minecraft.util.Unit;

import net.ornithemc.osl.resource.loader.api.resource.reload.ResourceReload;

class ResourceReloadAdapter implements net.minecraft.resource.manager.ResourceReload {

	private final ResourceReload resourceReload;

	ResourceReloadAdapter(ResourceReload resourceReload) {
		this.resourceReload = resourceReload;
	}

	@Override
	public boolean isApplying() {
		return this.resourceReload.isApplying();
	}

	@Override
	public void checkExceptions() {
		this.resourceReload.checkExceptions();
	}

	@Override
	public CompletableFuture<Unit> getResult() {
		return this.resourceReload.result().thenApply(u -> Unit.INSTANCE);
	}

	@Override
	public boolean isDone() {
		return this.resourceReload.isDone();
	}

	@Override
	public float getProgress() {
		return this.resourceReload.getProgress();
	}
}
