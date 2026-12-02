package delight.nashornsandbox.internal;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.Assert;
import org.junit.Test;

/**
 * JUnit test for ThreadMonitor.
 */
public class ThreadMonitorTest {

	/**
	 * This is a simple test that verifies that if the thread to monitor is already set, the ThreadMonitor does not
	 * wait unnecessarily when it is run.
	 */
	@Test
	public void when_run_and_threadToMonitor_set_then_do_not_wait() {
		final ThreadMonitor threadMonitor = new ThreadMonitor(1000, 0);
		Thread threadToMonitor = new Thread();
		threadMonitor.registerThreadToMonitor(threadToMonitor);
		threadMonitor.stopMonitor();

		long startTime = System.currentTimeMillis();
		threadMonitor.run();
		Assert.assertTrue(System.currentTimeMillis() - startTime < 500);
	}

	/**
	 * A script which has already finished must not be marked as killed, even if the CPU limit is detected as exceeded.
	 * This is a regression test for PR #194.
	 */
	@Test
	public void when_script_finished_then_not_marked_as_killed() throws InterruptedException {
		final ThreadMonitor threadMonitor = new ThreadMonitor(1, 0);
		final AtomicBoolean keepRunning = new AtomicBoolean(true);
		final Thread threadToMonitor = new Thread(() -> {
			while (keepRunning.get()) {
				// consume CPU until the test is done
			}
		});
		threadMonitor.registerThreadToMonitor(threadToMonitor);
		threadToMonitor.start();
		try {
			threadMonitor.scriptFinished();
			threadMonitor.run();
			Assert.assertFalse(threadMonitor.isScriptKilled());
		} finally {
			keepRunning.set(false);
			threadToMonitor.interrupt();
			threadMonitor.stopMonitor();
			threadToMonitor.join(1000);
		}
	}
}
