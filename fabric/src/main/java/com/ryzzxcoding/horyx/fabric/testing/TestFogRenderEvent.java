package com.ryzzxcoding.horyx.fabric.testing;

import com.ryzzxcoding.horyx.api.methods.events.abstractEvents.DhApiBeforeFogRenderEvent;
import com.ryzzxcoding.horyx.api.methods.events.sharedParameterObjects.DhApiCancelableEventParam;
import com.ryzzxcoding.horyx.api.methods.events.sharedParameterObjects.DhApiFogRenderParam;
import com.ryzzxcoding.horyx.api.methods.events.sharedParameterObjects.DhApiMutableFogRenderParam;
import com.ryzzxcoding.horyx.core.logging.DhLogger;
import com.ryzzxcoding.horyx.core.logging.DhLoggerBuilder;

public class TestFogRenderEvent extends DhApiBeforeFogRenderEvent
{
	private static final DhLogger LOGGER = new DhLoggerBuilder().build();
	
	private static final float INCREMENT_PER_SECOND = 0.25f;
	
	
	private float lastFar = 1;
	private long lastUpdateTime = System.nanoTime();
	
	
	
	@Override
	public void beforeRender(DhApiCancelableEventParam<EventParam> event)
	{
		EventParam eventParam = event.value;
		DhApiFogRenderParam originalParms = eventParam.getOriginalFogRenderParam();
		DhApiMutableFogRenderParam mutableParms = eventParam.getFogRenderParam();
		
		long currentTime = System.nanoTime();
		float deltaSeconds = (currentTime - this.lastUpdateTime) / 1_000_000_000f;
		this.lastUpdateTime = currentTime;
		
		this.lastFar += INCREMENT_PER_SECOND * deltaSeconds;
		if (this.lastFar >= originalParms.getFarFogEndPercent())
		{
			this.lastFar = 0.0f;
		}
		
		mutableParms.setFarFogStartPercent(this.lastFar);
		mutableParms.setFarFogEndPercent(this.lastFar + 0.5f);
	}
	
	
	
}
