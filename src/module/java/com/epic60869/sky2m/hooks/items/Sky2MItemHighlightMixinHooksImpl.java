package com.epic60869.sky2m.hooks.items;

import com.epic60869.sky2m.core.hook.items.Sky2MItemHighlightMixinHooks;
import com.epic60869.sky2m.features.misc.items.Sky2MStorageSearch;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class Sky2MItemHighlightMixinHooksImpl implements Sky2MItemHighlightMixinHooks {
    @Override
    public void drawHighlight(GuiGraphicsExtractor self, ItemStack stack, int x, int y) {
        if (!Sky2MStorageSearch.shouldHighlight(stack)) return;

        int color = 0xFF55FFFF;
        self.fill(x, y, x + 16, y + 1, color);
        self.fill(x, y + 15, x + 16, y + 16, color);
        self.fill(x, y, x + 1, y + 16, color);
        self.fill(x + 15, y, x + 16, y + 16, color);
        Sky2MStorageSearch.consumeHighlight();
    }
}
