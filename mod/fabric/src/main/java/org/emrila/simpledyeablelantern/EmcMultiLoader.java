package org.emrila.simpledyeablelantern;

import net.fabricmc.api.ModInitializer;

public class EmcMultiLoader implements ModInitializer {

    @Override
    public void onInitialize() {
        ModBlocks.initialize();
    }
}
