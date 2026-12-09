package com.ryzzxcoding.horyx.neoforge.mixins.client;

import com.ryzzxcoding.horyx.common.commonMixins.MixinImmersivePortalsRenderStatesCommon;
import com.ryzzxcoding.horyx.core.wrapperInterfaces.modAccessor.IImmersivePortalsAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = IImmersivePortalsAccessor.INJECTION_CLASS)
public class MixinImmersivePortalsRenderStates
{
	
	@Inject(method = "updatePreRenderInfo", at = @At("HEAD"))
	private static void preRender(CallbackInfo ci)
	{ MixinImmersivePortalsRenderStatesCommon.saveVolatileOriginals(); }
	
}
