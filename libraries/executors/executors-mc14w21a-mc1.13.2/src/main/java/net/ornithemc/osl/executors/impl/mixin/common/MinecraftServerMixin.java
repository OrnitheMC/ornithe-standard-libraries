package net.ornithemc.osl.executors.impl.mixin.common;

import java.util.Queue;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.google.common.util.concurrent.ListenableFutureTask;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockableEventLoop;

import net.ornithemc.osl.core.api.util.Unit;
import net.ornithemc.osl.executors.api.MainThreadExecutor;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin implements MainThreadExecutor {

	@Shadow
	private Queue<ListenableFutureTask<?>> pendingEvents;

	@Override
	public void execute(Runnable task) {
		((BlockableEventLoop) this).executeTask(task);
	}

	@Override
	public void schedule(Runnable task) {
		ListenableFutureTask<?> future = ListenableFutureTask.create(task, Unit.INSTANCE);

		synchronized (this.pendingEvents) {
			this.pendingEvents.add(future);
		}
	}

	@Override
	public boolean isRunningOnSameThread() {
		return ((BlockableEventLoop) this).isOnSameThread();
	}
}
