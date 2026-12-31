package io.github.jacobwilki01.test;

import io.github.jacobwilki01.test.material.MaterialFactory;
import io.github.jacobwilki01.test.tab.CreativeTabFactory;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(ModConstants.MOD_ID)
public class TestMod {
    public static final Logger LOGGER = LogUtils.getLogger();

    public TestMod(IEventBus modEventBus, ModContainer modContainer) {
        // Build materials first.
        MaterialFactory.init(modEventBus, modContainer);

        // Register Creative Tabs last, after everything else is generated.
        CreativeTabFactory.init(modEventBus);
    }
}
