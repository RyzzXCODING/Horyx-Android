package com.ryzzxcoding.horyx.fabric.testing;

import com.ryzzxcoding.horyx.api.DhApi;
import com.ryzzxcoding.horyx.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.ryzzxcoding.horyx.api.enums.worldGeneration.EDhApiWorldGeneratorReturnType;
import com.ryzzxcoding.horyx.api.interfaces.block.IDhApiBiomeWrapper;
import com.ryzzxcoding.horyx.api.interfaces.block.IDhApiBlockStateWrapper;
import com.ryzzxcoding.horyx.api.interfaces.override.worldGenerator.AbstractDhApiChunkWorldGenerator;
import com.ryzzxcoding.horyx.api.interfaces.world.IDhApiLevelWrapper;
import com.ryzzxcoding.horyx.api.objects.data.DhApiChunk;
import com.ryzzxcoding.horyx.api.objects.data.DhApiTerrainDataPoint;
import com.ryzzxcoding.horyx.common.wrappers.chunk.ChunkWrapper;
import com.ryzzxcoding.horyx.common.wrappers.world.ServerLevelWrapper;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;

#if MC_VER >= MC_1_18_2
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
#endif


import java.util.ArrayList;

public class TestChunkWorldGenerator extends AbstractDhApiChunkWorldGenerator
{
	private final ServerLevel level;
	private final IDhApiLevelWrapper levelWrapper;
	
	
	
	//=============//
	// constructor //
	//=============//
	
	public TestChunkWorldGenerator(ServerLevel level)
	{
		this.level = level;
		this.levelWrapper = ServerLevelWrapper.getWrapper(level);
	}
	
	
	
	//============//
	// properties //
	//============//
	
	@Override
	public EDhApiWorldGeneratorReturnType getReturnType() { return EDhApiWorldGeneratorReturnType.API_CHUNKS; }
	
	@Override 
	public boolean runApiValidation() { return true; }
	
	
	
	//==================//
	// chunk generation //
	//==================//
	
	@Override
	public Object[] generateChunk(int chunkX, int chunkZ, EDhApiDistantGeneratorMode eDhApiDistantGeneratorMode)
	{
		ChunkAccess chunk = this.level.getChunk(chunkX, chunkZ);
		return new Object[] { chunk, this.level };
	}
	
	@Override
	public DhApiChunk generateApiChunk(int chunkPosX, int chunkPosZ, EDhApiDistantGeneratorMode generatorMode)
	{
		#if MC_VER <= MC_1_17_1
		// this test is only validated for 1.18.2 and up 
		// (and it is only needed when testing world gen overrides/API chunks, so it isn't normally needed)
		return null;
		#elif MC_VER <= MC_26_3_0
		ChunkAccess chunk = this.level.getChunk(chunkPosX, chunkPosZ);
		
		
		int minBuildHeight = this.levelWrapper.getMinHeight();
		int maxBuildHeight = this.levelWrapper.getMaxHeight();
		
		DhApiChunk apiChunk = DhApiChunk.create(chunkPosX, chunkPosZ, minBuildHeight, maxBuildHeight);
		for (int x = 0; x < 16; x++)
		{
			for (int z = 0; z < 16; z++)
			{
				ArrayList<DhApiTerrainDataPoint> dataPoints = new ArrayList<>();
				
				IDhApiBlockStateWrapper block = null;
				IDhApiBiomeWrapper biome = null;
				
				for (int y = minBuildHeight; y < maxBuildHeight; y++)
				{
					block = DhApi.Delayed.wrapperFactory.getBlockStateWrapper(new Object[]{chunk.getBlockState(new BlockPos(x, y, z))}, this.levelWrapper);
					biome = DhApi.Delayed.wrapperFactory.getBiomeWrapper(new Object[]{chunk.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z))}, this.levelWrapper);
					dataPoints.add(DhApiTerrainDataPoint.create((byte) 0, 0, 15, y, y + 1, block, biome));
				}
				
				apiChunk.setDataPoints(x, z, dataPoints);
			}
		}
		return apiChunk;
		#else
		return null;
		#endif
	}
	
	@Override
	public void preGeneratorTaskStart() { /* do nothing */ }
	
	
	
	//=========//
	// cleanup //
	//=========//
	
	@Override
	public void close() { /* do nothing */ }
	
}
