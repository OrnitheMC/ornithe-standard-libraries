package net.ornithemc.osl.executors.api;

import java.util.concurrent.Executor;

public interface MainThreadExecutor extends Executor {

	/**
	 * Executes the given task on the main thread.
	 * If the caller is already on the main thread, the task is executed immediately.
	 */
	@Override
	void execute(Runnable task);

	/**
	 * Schedules the given task to be executed on the main thread.
	 * Even if the caller is already on the main thread, the task will be added to the end of the queue.
	 */
	default void schedule(Runnable task) {
		throw new UnsupportedOperationException();
	}

	/**
	 * @return whether this executor is running on the same thread as the caller.
	 */
	default boolean isRunningOnSameThread() {
		throw new UnsupportedOperationException();
	}
}
