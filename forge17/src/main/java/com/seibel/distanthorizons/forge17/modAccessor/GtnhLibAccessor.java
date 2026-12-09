package com.ryzzxcoding.horyx.forge17.modAccessor;

import com.ryzzxcoding.horyx.common.wrappers.modAccessor.IGtnhLibCommonAccessor;
import com.ryzzxcoding.horyx.core.enums.MinecraftTextFormat;

import com.gtnewhorizon.gtnhlib.util.AboveHotbarHUD;

public class GtnhLibAccessor implements IGtnhLibCommonAccessor
{
	@Override
	public String getModName() { return "gtnhlib"; }
	
	@Override
	public void renderTextAboveHotbar(String text)
	{ AboveHotbarHUD.renderTextAboveHotbar(MinecraftTextFormat.WHITE + text, 60, true, true); }
	
}
