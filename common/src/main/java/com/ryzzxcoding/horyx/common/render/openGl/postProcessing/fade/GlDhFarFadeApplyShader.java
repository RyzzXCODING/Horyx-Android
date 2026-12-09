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

package com.ryzzxcoding.horyx.common.render.openGl.postProcessing.fade;

import com.ryzzxcoding.horyx.common.render.openGl.glObject.shader.GlShaderProgram;
import com.ryzzxcoding.horyx.common.render.openGl.postProcessing.GlScreenQuad;
import com.ryzzxcoding.horyx.common.wrappers.minecraft.MinecraftGLWrapper;
import com.ryzzxcoding.horyx.common.render.openGl.util.GlAbstractShaderRenderer;
import com.ryzzxcoding.horyx.core.render.RenderParam;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;

import static com.ryzzxcoding.horyx.lwjgl.LWJGLServiceProvider.LWJGL;

/**
 * Draws the Fade texture onto Minecraft's FrameBuffer. <br><br>
 * 
 * See Also: <br>
 * {@link GlVanillaFadeRenderer} - Parent to this shader. <br>
 * {@link GlDhVanillaFadeShader} - draws the Fade texture. <br>
 */
public class GlDhFarFadeApplyShader extends GlAbstractShaderRenderer
{
	public static GlDhFarFadeApplyShader INSTANCE = new GlDhFarFadeApplyShader();
	
	private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
	
	
	
	public int fadeTexture;
	
	public int readFramebuffer;
	public int drawFramebuffer;
	
	// uniforms
	public int uFadeColorTextureUniform = -1;
	
	
	
	//=============//
	// constructor //
	//=============//
	
	@Override
	public void onInit()
	{
		this.shader = new GlShaderProgram(
			"assets/horyx/shaders/shared/gl/quad_apply.vert",
			"assets/horyx/shaders/fade/gl/apply.frag",
			"vPosition"
		);
		
		// uniform setup
		this.uFadeColorTextureUniform = this.shader.getUniformLocation("uFadeColorTextureUniform");
		
	}
	
	
	
	//=============//
	// render prep //
	//=============//
	
	@Override
	protected void onApplyUniforms(RenderParam renderParams)
	{
		GLMC.glActiveTexture(GL13.GL_TEXTURE0);
		GLMC.glBindTexture(this.fadeTexture);
		LWJGL.glUniform1i(this.uFadeColorTextureUniform, 0);
		
	}
	
	
	
	//========//
	// render //
	//========//
	
	@Override
	protected void onRender(RenderParam renderParams)
	{
		GLMC.disableBlend();
		
		// Depth testing must be disabled otherwise this application shader won't apply anything.
		// setting this isn't necessary in vanilla, but some mods may change this, requiring it to be set manually, 
		// it should be automatically restored after rendering is complete.
		GLMC.disableDepthTest();
		
		
		// apply the rendered Fade to Minecraft's framebuffer
		GLMC.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, this.readFramebuffer);
		GLMC.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, this.drawFramebuffer);
		
		GlScreenQuad.INSTANCE.render();
		
		GLMC.enableDepthTest();
		
	}
	
	
	
}
