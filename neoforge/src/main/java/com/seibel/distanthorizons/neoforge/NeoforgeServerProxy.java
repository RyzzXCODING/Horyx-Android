package com.ryzzxcoding.horyx.neoforge;

import com.ryzzxcoding.horyx.common.AbstractModInitializer;
import com.ryzzxcoding.horyx.common.util.ProxyUtil;
import com.ryzzxcoding.horyx.common.wrappers.chunk.ChunkWrapper;
import com.ryzzxcoding.horyx.common.wrappers.misc.ServerPlayerWrapper;
import com.ryzzxcoding.horyx.common.wrappers.world.ServerLevelWrapper;
import com.ryzzxcoding.horyx.common.wrappers.worldGeneration.DhChunkGenerator;
import com.ryzzxcoding.horyx.core.api.internal.ServerApi;
import com.ryzzxcoding.horyx.core.logging.DhLoggerBuilder;
import com.ryzzxcoding.horyx.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.ryzzxcoding.horyx.core.wrapperInterfaces.world.ILevelWrapper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.bus.api.SubscribeEvent;

import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import com.ryzzxcoding.horyx.core.logging.DhLogger;

import java.util.function.Supplier;

#if MC_VER < MC_1_20_6
import net.neoforged.neoforge.event.TickEvent;
#else 
#endif


public class NeoforgeServerProxy implements AbstractModInitializer.IEventProxy
{
	private static LevelAccessor GetEventLevel(LevelEvent e) { return e.getLevel(); }
	
	private final ServerApi serverApi = ServerApi.INSTANCE;
	private static final DhLogger LOGGER = new DhLoggerBuilder().build();
	private final boolean isDedicated;
	
	
	//=============//
	// constructor //
	//=============//
	
	public NeoforgeServerProxy(boolean isDedicated)
	{
		this.isDedicated = isDedicated;
	}
	
	@Override
	public void registerEvents()
	{
		NeoForge.EVENT_BUS.register(this);
	}
	
	
	
	
	//========//
	// events //
	//========//
	
	// ServerWorldLoadEvent
	@SubscribeEvent
	public void dedicatedWorldLoadEvent(ServerAboutToStartEvent event)
	{
		this.serverApi.serverLoadEvent(this.isDedicated);
	}
	
	// ServerWorldUnloadEvent
	@SubscribeEvent
	public void serverWorldUnloadEvent(ServerStoppingEvent event)
	{
		this.serverApi.serverUnloadEvent();
	}
	
	// ServerLevelLoadEvent
	@SubscribeEvent
	public void serverLevelLoadEvent(LevelEvent.Load event)
	{
		if (GetEventLevel(event) instanceof ServerLevel)
		{
			this.serverApi.serverLevelLoadEvent(this.getServerLevelWrapper((ServerLevel) GetEventLevel(event)));
		}
	}
	
	// ServerLevelUnloadEvent
	@SubscribeEvent
	public void serverLevelUnloadEvent(LevelEvent.Unload event)
	{
		if (GetEventLevel(event) instanceof ServerLevel)
		{
			this.serverApi.serverLevelUnloadEvent(this.getServerLevelWrapper((ServerLevel) GetEventLevel(event)));
		}
	}
	
	@SubscribeEvent
	public void serverChunkLoadEvent(ChunkEvent.Load event)
	{
		ILevelWrapper levelWrapper = ProxyUtil.getLevelWrapper(GetEventLevel(event));
		
		IChunkWrapper chunk = new ChunkWrapper(event.getChunk(), levelWrapper);
		this.serverApi.serverChunkLoadEvent(chunk, levelWrapper);
	}
	
	@SubscribeEvent
	public void playerLoggedInEvent(PlayerEvent.PlayerLoggedInEvent event) { this.serverApi.serverPlayerJoinEvent(getServerPlayerWrapper(event)); }
	@SubscribeEvent
	public void playerLoggedOutEvent(PlayerEvent.PlayerLoggedOutEvent event)
	{ this.serverApi.serverPlayerDisconnectEvent(getServerPlayerWrapper(event)); }
	
	
	
	//================//
	// helper methods //
	//================//
	
	private static ServerLevelWrapper getServerLevelWrapper(ServerLevel level) { return ServerLevelWrapper.getWrapper(level); }
	
	private static ServerPlayerWrapper getServerPlayerWrapper(PlayerEvent event) { return ServerPlayerWrapper.getWrapper((ServerPlayer) event.getEntity()); }
	
}
