package io.github.jacobwilki01.test.tab;

import io.github.jacobwilki01.test.ModConstants;
import io.github.jacobwilki01.test.material.MaterialFactory;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.function.Supplier;

public class CreativeTabFactory {
    /* ===================================
     * Constants
     * ===================================
     */
    private static final String TAB_PREFIX = "itemGroup." + ModConstants.MOD_ID + ".tab.";

    /* ===================================
     * Registries
     * ===================================
     */
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ModConstants.MOD_ID);

    private CreativeTabFactory() {}

    public static void init(IEventBus bus) {
        TABS.register(bus);
    }

    public static void registerTab(String name, Supplier<ItemStack> icon, Collection<DeferredHolder<Item, ? extends Item>> items) {
        TABS.register(name, () -> CreativeModeTab.builder()
                .title(Component.translatable(TAB_PREFIX + name))
                .icon(icon)
                .displayItems(items)
                .build());
    }

    public static String titleKey(String name) {
        return TAB_PREFIX + name;
    }
}
