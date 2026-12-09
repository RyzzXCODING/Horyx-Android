/*
 *    This file is part of the Distant Horizons mod
 *    licensed under the GNU LGPL v3 License.
 *
 *    Copyright (C) 2020 James Seibel
 *
 *    This program is free software: you can redistribute it and/or modify
 *    it under the terms of the GNU Lesser General Public License as published by
 *    the Free Software Foundation, version 3.
 *
 *    This program is distributed in the hope that it will be useful,
 *    but WITHOUT ANY WARRANTY; without even the implied warranty of
 *    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *    GNU Lesser General Public License for more details.
 *
 *    You should have received a copy of the GNU Lesser General Public License
 *    along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.ryzzxcoding.horyx.common.wrappers.worldGeneration;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import com.ryzzxcoding.horyx.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.ryzzxcoding.horyx.api.enums.worldGeneration.EDhApiWorldGenerationStep;
#if MC_VER > MC_1_12_2
import com.ryzzxcoding.horyx.common.wrappers.worldGeneration.params.ThreadWorldGenParams;
#endif
import com.ryzzxcoding.horyx.core.util.ExceptionUtil;
import com.ryzzxcoding.horyx.core.logging.DhLoggerBuilder;
import com.ryzzxcoding.horyx.core.pos.DhChunkPos;
import com.ryzzxcoding.horyx.core.wrapperInterfaces.chunk.IChunkWrapper;

import com.ryzzxcoding.horyx.core.logging.DhLogger;

public final class ChunkGenEvent
{
	private static final DhLogger LOGGER = new DhLoggerBuilder().build();;
	
	private static final AtomicInteger DEBUG_ID_REF = new AtomicInteger(0);
	
	
	/** can be used for troubleshooting */
	public final int id;
	
	#if MC_VER > MC_1_12_2
	public final ThreadWorldGenParams threadedParam;
	#endif
	
	public final DhChunkPos minChunkPos;
	public final int widthInChunks;
	public final EDhApiWorldGenerationStep targetGenerationStep;
	public final EDhApiDistantGeneratorMode generatorMode;
	public final boolean loadChunksFromDisk;
	public final CompletableFuture<Void> future;
	public final Consumer<IChunkWrapper> resultConsumer;
	
	
	
	//=============//
	// constructor //
	//=============//
	
	public ChunkGenEvent(
		DhChunkPos minChunkPos, int widthInChunks, DhChunkGenerator generationGroup,
		EDhApiDistantGeneratorMode generatorMode, EDhApiWorldGenerationStep targetGenerationStep, boolean loadChunksFromDisk,
		Consumer<IChunkWrapper> resultConsumer)
	{
		this.id = DEBUG_ID_REF.getAndIncrement();
		
		this.minChunkPos = minChunkPos;
		this.widthInChunks = widthInChunks;
		this.targetGenerationStep = targetGenerationStep;
		this.generatorMode = generatorMode;
		this.loadChunksFromDisk = loadChunksFromDisk;
		
		#if MC_VER > MC_1_12_2
		this.threadedParam = ThreadWorldGenParams.getOrMake(generationGroup.globalParams);
		#endif
		
		this.future = new CompletableFuture<>();
		this.resultConsumer = resultConsumer;
	}
	
	
	
	//=======//
	// start //
	//=======//
	
	public static ChunkGenEvent start(
		DhChunkPos minPos, int widthInChunks,
		DhChunkGenerator genEnvironment,
		EDhApiDistantGeneratorMode generatorMode, EDhApiWorldGenerationStep target, Consumer<IChunkWrapper> resultConsumer,
		ExecutorService worldGeneratorThreadPool)
	{
		ChunkGenEvent genEvent = new ChunkGenEvent(minPos, widthInChunks, 
			genEnvironment, generatorMode, target, /*loadChunksFromDisk*/true,
			resultConsumer);
		
		try
		{
			worldGeneratorThreadPool.execute(() ->
			{
				try
				{
					if (genEvent.generatorMode == EDhApiDistantGeneratorMode.INTERNAL_SERVER)
					{
						genEnvironment.internalServerGenerator.generateChunksViaInternalServer(genEvent);
						genEvent.future.complete(null);
					}
					else
					{
						try
						{
							genEnvironment.generateChunks(genEvent);
						}
						catch (Throwable throwable)
						{
							handleWorldGenThrowable(genEvent, throwable);
						}
						finally
						{
							genEvent.future.complete(null);
						}
					}
				}
				catch (Throwable initialThrowable)
				{
					handleWorldGenThrowable(genEvent, initialThrowable);
				}
			});
		}
		catch (RejectedExecutionException e)
		{
			genEvent.future.completeExceptionally(e);
		}
		
		return genEvent;
	}
	/** There's probably a better way to handle this, but it'll work for now */
	private static void handleWorldGenThrowable(ChunkGenEvent generationEvent, Throwable initialThrowable)
	{
		Throwable throwable = initialThrowable;
		while (throwable instanceof CompletionException)
		{
			throwable = throwable.getCause();
		}
		
		boolean isShutdownException = ExceptionUtil.isShutdownException(throwable);
		if (isShutdownException)
		{
			// these exceptions generally just mean the thread is busy or shutting down,
			// cancel so the world gen task is re-queued without being logged as an error
			generationEvent.future.cancel(false);
		}
		else
		{
			generationEvent.future.completeExceptionally(throwable);
		}
	}
	
	
	
	//================//
	// base overrides //
	//================//
	
	@Override
	public String toString() { return this.id + ":" + this.widthInChunks + "@" + this.minChunkPos + "(" + this.targetGenerationStep + ")"; }
	
	
	
}
