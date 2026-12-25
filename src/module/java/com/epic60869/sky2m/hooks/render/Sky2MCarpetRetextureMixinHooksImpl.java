package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.core.hook.render.Sky2MCarpetRetextureMixinHooks;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.mining.dwarven.DwarvenMining;

public final class Sky2MCarpetRetextureMixinHooksImpl implements Sky2MCarpetRetextureMixinHooks {
    @Override
    public boolean redCarpets() {
        return DwarvenMining.redCarpets() && Sky2MLocation.inDwarvenMines();
    }
}
