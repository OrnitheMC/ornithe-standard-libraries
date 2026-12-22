package net.ornithemc.osl.executors.impl.mixin.common;

import java.util.ArrayDeque;
import java.util.Queue;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.profiler.Profiler;

import net.ornithemc.osl.executors.api.MainThreadExecutor;
import net.ornithemc.osl.executors.impl.Executors;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin implements MainThreadExecutor {

	@Shadow @Final
	private Profiler profiler;

	@Unique
	private final Queue<Runnable> pendingTasks = new ArrayDeque<>();

	@Unique
	private Thread thread;

	@Inject(
		method = "run",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$executors$setThread(CallbackInfo ci) {
		this.thread = Thread.currentThread();
	}

	@Override
	public void execute(Runnable task) {
		if (this.isRunningOnSameThread()) {
			task.run();
		} else {
			this.schedule(task);
		}
	}

	@Override
	public void schedule(Runnable task) {
		synchronized (this.pendingTasks) {
			this.pendingTasks.add(task);
		}
	}

	@Override
	public boolean isRunningOnSameThread() {
		return Thread.currentThread() == this.thread;
	}

	@Inject(
		method = "tickWorlds",
		at  = @At(
			value = "HEAD"
		)
	)
	private void osl$executors$runPendingTasks(CallbackInfo ci) {
		this.profiler.push("scheduledExecutables");
		this.runPendingTasks();
		this.profiler.pop();
	}

	@Unique
	private void runPendingTasks() {
		synchronized (this.pendingTasks) {
			while (!this.pendingTasks.isEmpty()) {
				this.runTask(this.pendingTasks.poll());
			}
		}
	}

	@Unique
	private void runTask(Runnable task) {
		try {
			task.run();
		} catch (Throwable t) {
			Executors.LOGGER.fatal("Error running task", t);
		}
	}
}
