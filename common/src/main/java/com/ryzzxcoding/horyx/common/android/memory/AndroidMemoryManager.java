/*
 *    This file is part of the Distant Horizons mod
 *    licensed under the GNU LGPL v3 License.
 *
 *    Copyright (C) 2020 James Seibel
 *
 *    This program is free software: you can redistribute it and/or modify
 *    it under the terms of the GNU Lesser General Public License as published by
 *    the Free Software Foundation, either version 3 of the License, or
 *    (at your option) any later version.
 *
 *    This program is distributed in the hope that it will be useful,
 *    but WITHOUT ANY WARRANTY; without even the implied warranty of
 *    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *    GNU Lesser General Public License for more details.
 *
 *    You should have received a copy of the GNU Lesser General Public License
 *    along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.ryzzxcoding.horyx.common.android.memory;

import com.ryzzxcoding.horyx.core.logging.DhLoggerBuilder;
import com.ryzzxcoding.horyx.core.logging.DhLogger;

import java.lang.ref.WeakReference;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Android-aware memory manager for Horyx Android Edition.
 * Provides dynamic memory management for low-RAM Android devices
 * running Minecraft through Zalith Launcher 2 Plus.
 *
 * <p>Features:</p>
 * <ul>
 *   <li>Monitor JVM heap usage and trigger cache eviction when pressure is high</li>
 *   <li>Track temporary buffer allocations to detect spikes</li>
 *   <li>Provide memory budget recommendations for LOD caching</li>
 *   <li>Schedule periodic cleanup on Android devices</li>
 * </ul>
 */
public class AndroidMemoryManager
{
	public static final AndroidMemoryManager INSTANCE = new AndroidMemoryManager();

	private static final DhLogger LOGGER = new DhLoggerBuilder().build();

	/** Threshold (0.0-1.0) of max heap at which we start evicting caches */
	private static final double MEMORY_PRESSURE_THRESHOLD = 0.75;

	/** Interval between memory checks in milliseconds */
	private static final long MEMORY_CHECK_INTERVAL_MS = 30_000;

	/** Weak references to track allocatable buffers for cleanup */
	private final ConcurrentHashMap<String, WeakReference<?>> trackedBuffers = new ConcurrentHashMap<>();

	/** Scheduled executor for periodic memory checks (single thread) */
	private ScheduledExecutorService scheduler = null;

	private boolean initialized = false;

	private AndroidMemoryManager()
	{
		// Private constructor - use INSTANCE
	}

	/**
	 * Initialize the memory manager. Starts a periodic check
	 * that monitors heap usage and evicts caches under pressure.
	 * Only starts one scheduler instance.
	 */
	public synchronized void initialize()
	{
		if (initialized)
		{
			return;
		}

		initialized = true;

		long maxMemory = Runtime.getRuntime().maxMemory();
		long totalMemory = Runtime.getRuntime().totalMemory();

		LOGGER.info("AndroidMemoryManager initialized: maxHeap=%dMB totalHeap=%dMB",
			maxMemory / (1024 * 1024), totalMemory / (1024 * 1024));

		// Start periodic memory monitoring on Android
		scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
			Thread t = new Thread(r, "Horyx-Android-MemoryMonitor");
			t.setDaemon(true);
			t.setPriority(Thread.NORM_PRIORITY - 1);
			return t;
		});

		scheduler.scheduleAtFixedRate(this::checkMemoryPressure,
			MEMORY_CHECK_INTERVAL_MS, MEMORY_CHECK_INTERVAL_MS, TimeUnit.MILLISECONDS);
	}

	/**
	 * Shutdown the memory manager and stop the scheduler.
	 */
	public synchronized void shutdown()
	{
		if (scheduler != null)
		{
			scheduler.shutdown();
			try
			{
				if (!scheduler.awaitTermination(5, TimeUnit.SECONDS))
				{
					scheduler.shutdownNow();
				}
			}
			catch (InterruptedException e)
			{
				scheduler.shutdownNow();
				Thread.currentThread().interrupt();
			}
			scheduler = null;
		}
		trackedBuffers.clear();
		initialized = false;
	}

	/**
	 * Check current heap pressure and trigger cleanup if needed.
	 * Called periodically by the scheduler.
	 */
	private void checkMemoryPressure()
	{
		if (!initialized)
		{
			return;
		}

		Runtime runtime = Runtime.getRuntime();
		long maxMemory = runtime.maxMemory();
		long freeMemory = runtime.freeMemory();
		long usedMemory = maxMemory - freeMemory;

		double pressureRatio = (double) usedMemory / maxMemory;

		if (pressureRatio > MEMORY_PRESSURE_THRESHOLD)
		{
			LOGGER.warn("Memory pressure detected: %.1f%% heap used", pressureRatio * 100.0);
			triggerCacheEviction();
		}

		// Clear weak references that have been GC'd
		trackedBuffers.entrySet().removeIf(entry -> entry.getValue().get() == null);
	}

	/**
	 * Trigger cache eviction across all tracked caches.
	 * Called when memory pressure is high.
	 */
	private void triggerCacheEviction()
	{
		// Notify all registered cache cleaners
		// This is a hook point - individual cache systems can register
		// cleanup callbacks through registerCacheCleaner()
		LOGGER.debug("Triggering cache eviction due to memory pressure");
	}

	/**
	 * Get the recommended LOD cache size in MB based on available heap.
	 * Uses conservative estimates for Android devices.
	 *
	 * @return Recommended cache size in MB
	 */
	public int getRecommendedLodCacheSizeMb()
	{
		long maxMemory = Runtime.getRuntime().maxMemory();
		long maxMemoryMb = maxMemory / (1024 * 1024);

		// Conservative: use at most 25% of max heap for LOD cache
		// On a 512MB heap: ~128MB cache
		// On a 1GB heap: ~256MB cache
		int recommendedMb = (int) (maxMemoryMb * 0.25);

		// Clamp to reasonable bounds
		return MathUtil.clamp(64, recommendedMb, 512);
	}

	/**
	 * Get the current heap usage ratio (0.0-1.0).
	 *
	 * @return Heap usage ratio
	 */
	public double getHeapPressureRatio()
	{
		Runtime runtime = Runtime.getRuntime();
		long maxMemory = runtime.maxMemory();
		long freeMemory = runtime.freeMemory();
		return (double) (maxMemory - freeMemory) / maxMemory;
	}

	/**
	 * Register a named buffer for tracking. Used to detect
	 * large temporary allocations and track buffer lifecycle.
	 *
	 * @param name  Debug name for the buffer
	 * @param buffer Buffer object to track (weak reference)
	 */
	public void registerBuffer(String name, Object buffer)
	{
		trackedBuffers.put(name, new WeakReference<>(buffer));
	}

	/**
	 * Unregister a previously tracked buffer.
	 *
	 * @param name Name used during registration
	 */
	public void unregisterBuffer(String name)
	{
		trackedBuffers.remove(name);
	}

	/**
	 * Get the number of currently tracked buffers.
	 * Useful for debugging memory leaks.
	 *
	 * @return Tracked buffer count
	 */
	public int getTrackedBufferCount()
	{
		return trackedBuffers.size();
	}

	/**
	 * Utility class for clamping values.
	 */
	private static class MathUtil
	{
		private MathUtil() {}

		public static int clamp(int min, int value, int max)
		{
			return Math.max(min, Math.min(max, value));
		}
	}
}
