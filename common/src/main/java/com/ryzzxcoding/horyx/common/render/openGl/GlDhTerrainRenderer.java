package com.ryzzxcoding.horyx.common.render.openGl;

import com.ryzzxcoding.horyx.api.enums.rendering.EDhApiTerrainRenderPass;
import com.ryzzxcoding.horyx.api.interfaces.render.renderDef.objects.IDhApiTerrainBufferContainer;
import com.ryzzxcoding.horyx.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.ryzzxcoding.horyx.api.objects.util.IDhApiReadOnlyList;
import com.ryzzxcoding.horyx.common.render.openGl.terrain.GlDhTerrainShaderProgram;
import com.ryzzxcoding.horyx.core.render.RenderParam;
import com.ryzzxcoding.horyx.api.interfaces.render.renderDef.IDhApiTerrainRenderer;

import java.util.List;

public class GlDhTerrainRenderer implements IDhApiTerrainRenderer
{
	public static final GlDhTerrainRenderer INSTANCE = new GlDhTerrainRenderer();
	
	private GlDhTerrainShaderProgram terrainShaderProgram = null;
	
	
	
	//=============//
	// constructor //
	//=============//
	//region
	
	private GlDhTerrainRenderer() {}
	
	//endregion
	
	
	
	//=========//
	// getters //
	//=========//
	//region
	
	/** must be called on the render thread the first time so GL can run it's setup */
	public GlDhTerrainShaderProgram getTerrainShaderProgram()
	{
		if (this.terrainShaderProgram == null)
		{
			this.terrainShaderProgram = new GlDhTerrainShaderProgram();
		}
		
		return this.terrainShaderProgram;
	}
	
	//endregion
	
	
	
	//========//
	// render //
	//========//
	//region
	
	@Override 
	public void render(
		DhApiRenderParam apiRenderEventParam, EDhApiTerrainRenderPass renderPass,
		IDhApiReadOnlyList<? extends IDhApiTerrainBufferContainer> bufferContainers)
	{
		RenderParam renderEventParam = (RenderParam) apiRenderEventParam;
		
		this.getTerrainShaderProgram();
		
		this.terrainShaderProgram.tryInit();
		this.terrainShaderProgram.render(renderEventParam, renderPass, bufferContainers);
	}
	
	//endregion
	
	
	
}
