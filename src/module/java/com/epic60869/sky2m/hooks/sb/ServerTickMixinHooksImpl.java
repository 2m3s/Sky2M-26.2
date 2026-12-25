// Moved out of the sb mixins (ported from Skyblocker, LGPL-3.0) so the feature module can be reloaded.
package com.epic60869.sky2m.hooks.sb;

import com.epic60869.sky2m.core.hook.sb.ServerTickMixinHooks;
import com.epic60869.sky2m.sb.events.ServerTickCallback;

public class ServerTickMixinHooksImpl implements ServerTickMixinHooks {
	@Override
	public void onServerTick() {
		ServerTickCallback.EVENT.invoker().onTick();
	}
}
