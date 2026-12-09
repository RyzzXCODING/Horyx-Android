package com.ryzzxcoding.horyx.common.wrappers.gui;

import com.ryzzxcoding.horyx.common.wrappers.gui.classicConfig.ClassicConfigGUI;
import com.ryzzxcoding.horyx.core.config.ConfigHandler;
import com.ryzzxcoding.horyx.core.logging.DhLoggerBuilder;
import com.ryzzxcoding.horyx.coreapi.ModInfo;
#if MC_VER <= MC_1_12_2
import net.minecraft.client.gui.GuiScreen;
#else
import net.minecraft.client.gui.screens.Screen;
#endif
import com.ryzzxcoding.horyx.core.logging.DhLogger;

public class GetConfigScreen
{
	protected static final DhLogger LOGGER = new DhLoggerBuilder().build();
	
	#if MC_VER <= MC_1_12_2
	public static GuiScreen getScreen(GuiScreen parent)
	#else 
	public static Screen getScreen(Screen parent)
	#endif
	{
		if (ModInfo.IS_DEV_BUILD)
		{
			// it'd be nice to have this run automatically on startup
			// but this will only work once MC has added our lang file,
			// which won't be for sure added until we request a GUI
			String missingLangEntries = ConfigHandler.INSTANCE.generateLang(true, true);
			
			// trim to remove any newlines/spaces
			// that may be present when no lang entries need changing
			// then we can check length != 0 if any items are missing and need adding 
			String trimmedMissingEntries = missingLangEntries.trim();
			if (!trimmedMissingEntries.isEmpty())
			{
				LOGGER.warn("One or more language entries is missing:");
				LOGGER.warn(missingLangEntries);
			}
		}
		
		return ClassicConfigGUI.getScreen(parent, "client");
	}
	
}