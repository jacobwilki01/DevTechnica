package io.github.jacobwilki01.test.client;

import io.github.jacobwilki01.test.ModConstants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = ModConstants.MOD_ID, value = Dist.CLIENT)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        event.addProvider(MaterialModelProvider::new);
        event.addProvider(MaterialNameProvider::new);
        event.addProvider(MaterialTagProvider::new);
    }
}
