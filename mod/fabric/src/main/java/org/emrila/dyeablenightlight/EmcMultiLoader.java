package org.emrila.dyeablenightlight;

import net.fabricmc.api.ModInitializer;

public class EmcMultiLoader implements ModInitializer {

    @Override
    public void onInitialize() {
        ModBlocks.initialize();
    }
}
