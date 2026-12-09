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

package com.ryzzxcoding.horyx.forge.mixins.client;


import com.mojang.blaze3d.platform.NativeImage;

import com.ryzzxcoding.horyx.common.wrappers.minecraft.MinecraftRenderWrapper;
import com.ryzzxcoding.horyx.core.dependencyInjection.SingletonInjector;
import com.ryzzxcoding.horyx.core.wrapperInterfaces.minecraft.IMinecraftClientWrapper;
import com.ryzzxcoding.horyx.core.wrapperInterfaces.world.IClientLevelWrapper;
import net.minecraft.client.renderer.LightTexture;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightTexture.class)
public class MixinLightTexture
{
	@Shadow //# if MC_VER >= MC_1_20_4 (remap = false) # endif
	@Final 
	private NativeImage lightPixels;
	
	
	@Inject(method = "updateLightTexture(F)V", at = @At("RETURN"))
	public void updateLightTexture(float partialTicks, CallbackInfo ci)
	{
		MinecraftRenderWrapper.INSTANCE.updateLightmap(this.lightPixels);
	}
	
}
