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

package com.ryzzxcoding.horyx.common.render.openGl.postProcessing.fog;

import com.ryzzxcoding.horyx.api.enums.config.EDhApiDepthDirection;
import com.ryzzxcoding.horyx.common.render.openGl.GlDhMetaRenderer;
import com.ryzzxcoding.horyx.common.render.openGl.glObject.shader.GlShaderProgram;
import com.ryzzxcoding.horyx.common.render.openGl.postProcessing.GlScreenQuad;
import com.ryzzxcoding.horyx.common.wrappers.minecraft.MinecraftGLWrapper;
import com.ryzzxcoding.horyx.common.render.openGl.util.GlAbstractShaderRenderer;
import com.ryzzxcoding.horyx.core.render.RenderParam;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

import static com.ryzzxcoding.horyx.lwjgl.LWJGLServiceProvider.LWJGL;

/**
 * Draws the Fog texture onto DH's FrameBuffer. <br><br>
 * 
 * See Also: <br>
 * {@link GlDhFogRenderer} - Parent to this shader. <br>
 * {@link GlDhFogShader} - draws the Fog texture. <br>
 */
public class GlDhFogApplyShader extends GlAbstractShaderRenderer
{
	public static GlDhFogApplyShader INSTANCE = new GlDhFogApplyShader();
	
	private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
	
	
	public int fogTexture;
	
	// uniforms
	public int colorTextureUniform;
	public int depthTextureUniform;
	public int uIsReverseZDepth;
	
	
	
	//=============//
	// constructor //
	//=============//
	
	@Override
	public void onInit()
	{
		this.shader = new GlShaderProgram(
			"assets/horyx/shaders/shared/gl/quad_apply.vert",
			"assets/horyx/shaders/fog/gl/apply.frag",
			"vPosition"
		);
		
		// uniform setup
		this.colorTextureUniform = this.shader.getUniformLocation("uColorTexture");
		this.depthTextureUniform = this.shader.getUniformLocation("uDepthTexture");
		this.uIsReverseZDepth = this.shader.getUniformLocation("uIsReverseZDepth");
		
	}
	
	
	
	//=============//
	// render prep //
	//=============//
	
	@Override
	protected void onApplyUniforms(RenderParam renderParams)
	{
		GLMC.glActiveTexture(GL13.GL_TEXTURE0);
		GLMC.glBindTexture(this.fogTexture);
		LWJGL.glUniform1i(this.colorTextureUniform, 0);
		
		GLMC.glActiveTexture(GL13.GL_TEXTURE1);
		GLMC.glBindTexture(GlDhMetaRenderer.INSTANCE.getActiveDepthTextureId());
		LWJGL.glUniform1i(this.depthTextureUniform, 1);
		
		LWJGL.glUniform1i(this.uIsReverseZDepth, (renderParams.renderDefinition.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z) ? 1 : 0);
	}
	
	
	
	//========//
	// render //
	//========//
	
	@Override
	protected void onRender(RenderParam renderParams)
	{
		GLMC.enableBlend();
		LWJGL.glBlendEquation(GL14.GL_FUNC_ADD);
		GLMC.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
		
		// Depth testing must be disabled otherwise this application shader won't apply anything.
		// setting this isn't necessary in vanilla, but some mods may change this, requiring it to be set manually, 
		// it should be automatically restored after rendering is complete.
		GLMC.disableDepthTest();
		
		
		// apply the rendered Fog to DH's framebuffer
		GLMC.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, GlDhFogShader.INSTANCE.frameBuffer);
		GLMC.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, GlDhMetaRenderer.INSTANCE.getActiveFramebufferId());
		
		GlScreenQuad.INSTANCE.render();
		
		GLMC.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, 0);
	}
	
}
