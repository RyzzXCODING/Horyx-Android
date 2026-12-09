package com.ryzzxcoding.horyx.fabric;

import com.ryzzxcoding.horyx.api.DhApi;
import com.ryzzxcoding.horyx.api.methods.events.abstractEvents.*;
import com.ryzzxcoding.horyx.api.methods.events.DhApiEventRegister;
import com.ryzzxcoding.horyx.common.AbstractModInitializer;
import com.ryzzxcoding.horyx.common.wrappers.chunk.ChunkWrapper;
import com.ryzzxcoding.horyx.common.wrappers.misc.ServerPlayerWrapper;
import com.ryzzxcoding.horyx.common.wrappers.world.ClientLevelWrapper;
import com.ryzzxcoding.horyx.common.wrappers.world.ServerLevelWrapper;
import com.ryzzxcoding.horyx.core.api.internal.ServerApi;
import com.ryzzxcoding.horyx.core.dependencyInjection.SingletonInjector;
import com.ryzzxcoding.horyx.common.AbstractPluginPacketSender;
import com.ryzzxcoding.horyx.core.logging.DhLoggerBuilder;
import com.ryzzxcoding.horyx.core.wrapperInterfaces.misc.IPluginPacketSender;
import com.ryzzxcoding.horyx.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.ryzzxcoding.horyx.core.wrapperInterfaces.world.ILevelWrapper;
import com.ryzzxcoding.horyx.fabric.testing.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.ryzzxcoding.horyx.core.logging.DhLogger;

#if MC_VER >= MC_1_20_6
import com.ryzzxcoding.horyx.common.CommonPacketPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
#else
import com.ryzzxcoding.horyx.core.network.messages.AbstractNetworkMessage;
#endif

#if MC_VER <= MC_1_21_11
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
#else
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
#endif

/**
 * This handles all events sent to the server,
 * and is the starting point for most of the mod.
 *
 * @author Ran
 * @author Tomlee
 * @version 5-11-2022
 */
public class FabricServerProxy implements AbstractModInitializer.IEventProxy
{
	private static final ServerApi SERVER_API = ServerApi.INSTANCE;
	@SuppressWarnings("unused")
	private static final AbstractPluginPacketSender PACKET_SENDER = (AbstractPluginPacketSender) SingletonInjector.INSTANCE.get(IPluginPacketSender.class);
	private static final DhLogger LOGGER = new DhLoggerBuilder().build();
	
	private final boolean isDedicatedServer;
	
	
	
	//=============//
	// constructor //
	//=============//
	
	public FabricServerProxy(boolean isDedicatedServer)
	{
		this.isDedicatedServer = isDedicatedServer;
	}
	
	
	
	private IClientLevelWrapper getClientLevelWrapper(ClientLevel level) { return ClientLevelWrapper.getWrapper(level); }
	private ServerLevelWrapper getServerLevelWrapper(ServerLevel level) { return ServerLevelWrapper.getWrapper(level); }
	private ServerPlayerWrapper getServerPlayerWrapper(ServerPlayer player) { return ServerPlayerWrapper.getWrapper(player); }
	
	/** Registers Fabric Events */
	@Override
	public void registerEvents()
	{
		LOGGER.info("Registering Fabric Server Events");
		
		/* Register the mod needed event callbacks */
		
		// can be enabled to test overrides/events without having to build a separate API project
		{
			// test custom world gen 
			if (false)
			{
				DhApiEventRegister.on(DhApiLevelLoadEvent.class, new TestWorldGenBindingEvent());
				DhApi.events.bind(DhApiChunkProcessingEvent.class, new TestChunkInputReplacerEvent());
			}
			
			// test custom colors/textures
			if (false)
			{
				DhApi.events.bind(DhApiBlockStateWrapperCreatedEvent.class, new TestBlockWrapperCreatedEvent()); // needed for custom colors/textures
				DhApi.events.bind(DhApiBlockColorOverrideEvent.class, new TestCustomColorEvent());
				DhApi.events.bind(DhApiBlockTextureOverrideEvent.class, new TestCustomTextureEvent());
			}
			
			// test fog override
			if (false)
			{
				DhApi.events.bind(DhApiBeforeFogRenderEvent.class, new TestFogRenderEvent());
			}
		}
		
		
		// ServerWorldLoadEvent
		ServerLifecycleEvents.SERVER_STARTING.register((server) ->
		{
			ServerApi.INSTANCE.serverLoadEvent(this.isDedicatedServer);
		});
		// ServerWorldUnloadEvent
		ServerLifecycleEvents.SERVER_STOPPED.register((server) ->
		{
			ServerApi.INSTANCE.serverUnloadEvent();
		});
		
		// ServerLevelLoadEvent
		#if MC_VER <= MC_1_21_11
		ServerWorldEvents.LOAD.register((server, level) ->
		#else
		ServerLevelEvents.LOAD.register((server, level) ->
		#endif
		{
			ServerApi.INSTANCE.serverLevelLoadEvent(this.getServerLevelWrapper(level));
		});
		
		// ServerLevelUnloadEvent
		#if MC_VER <= MC_1_21_11
		ServerWorldEvents.UNLOAD.register((server, level) ->
		#else
		ServerLevelEvents.UNLOAD.register((server, level) ->
		#endif
		{
			ServerApi.INSTANCE.serverLevelUnloadEvent(this.getServerLevelWrapper(level));
		});
		
		// ServerChunkLoadEvent
		#if MC_VER <= MC_1_21_11
		ServerChunkEvents.CHUNK_LOAD.register((server, chunk) ->
		#else
		ServerChunkEvents.CHUNK_LOAD.register((server, chunk, generated) ->
		#endif
		{
			ILevelWrapper level = this.getServerLevelWrapper((ServerLevel) chunk.getLevel());
			ServerApi.INSTANCE.serverChunkLoadEvent(
				new ChunkWrapper(chunk, level),
				level);
		});
		// ServerChunkSaveEvent - Done in MixinChunkMap
		
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
		{
			ServerApi.INSTANCE.serverPlayerJoinEvent(this.getServerPlayerWrapper(handler.player));
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
		{
			ServerApi.INSTANCE.serverPlayerDisconnectEvent(this.getServerPlayerWrapper(handler.player));
		});
		
		#if MC_VER < MC_1_20_6
		ServerPlayNetworking.registerGlobalReceiver(AbstractPluginPacketSender.WRAPPER_PACKET_RESOURCE, (server, serverPlayer, handler, buffer, packetSender) ->
		{
			AbstractNetworkMessage message = PACKET_SENDER.decodeMessage(buffer);
			if (message != null)
			{
				ServerApi.INSTANCE.pluginMessageReceived(ServerPlayerWrapper.getWrapper(serverPlayer), message);
			}
		});
		#elif MC_VER <= MC_1_21_11
		PayloadTypeRegistry.playC2S().register(CommonPacketPayload.TYPE, new CommonPacketPayload.Codec());
		if (this.isDedicatedServer)
		{
			PayloadTypeRegistry.playS2C().register(CommonPacketPayload.TYPE, new CommonPacketPayload.Codec());
		}
		
		ServerPlayNetworking.registerGlobalReceiver(CommonPacketPayload.TYPE, (payload, context) ->
		{
			if (payload.message() == null)
			{
				return;
			}
			ServerApi.INSTANCE.pluginMessageReceived(ServerPlayerWrapper.getWrapper(context.player()), payload.message());
		});
		#else
		PayloadTypeRegistry.serverboundPlay().register(CommonPacketPayload.TYPE, new CommonPacketPayload.Codec());
		if (this.isDedicatedServer)
		{
			PayloadTypeRegistry.clientboundPlay().register(CommonPacketPayload.TYPE, new CommonPacketPayload.Codec());
		}

		ServerPlayNetworking.registerGlobalReceiver(CommonPacketPayload.TYPE, (payload, context) ->
		{
			if (payload.message() == null)
			{
				return;
			}
			ServerApi.INSTANCE.pluginMessageReceived(ServerPlayerWrapper.getWrapper(context.player()), payload.message());
		});
		#endif
	}
	
}
