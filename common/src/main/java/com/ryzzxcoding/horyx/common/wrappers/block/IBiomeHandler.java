package com.ryzzxcoding.horyx.common.wrappers.block;

#if MC_VER <= MC_1_7_10
import com.ryzzxcoding.horyx.coreapi.interfaces.dependencyInjection.IBindable;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Expected to only be used in MC 1.7.10
 */
public interface IBiomeHandler extends IBindable
{
	BiomeGenBase getBiomeByName(String name);
}
#endif
