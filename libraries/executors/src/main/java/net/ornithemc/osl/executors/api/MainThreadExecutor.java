package net.ornithemc.osl.executors.api;

import java.util.concurrent.Executor;

public interface MainThreadExecutor extends Executor {

	@Override
	void execute(Runnable task);

	/**
	 * @return whether this executor is running on the same thread as the caller.
	 */
	default boolean isRunningOnSameThread() {
		throw new UnsupportedOperationException();
	}
}
