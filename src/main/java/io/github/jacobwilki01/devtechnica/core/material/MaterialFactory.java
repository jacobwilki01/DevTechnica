package io.github.jacobwilki01.devtechnica.core.material;

import io.github.jacobwilki01.devtechnica.core.ModConstants;
import io.github.jacobwilki01.devtechnica.core.tab.CreativeTabFactory;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.data.loading.DatagenModLoader;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class MaterialFactory {
    /* ===================================
     * Records
     * ===================================
     */
    public record Part(String id, Material material, MaterialForm form, DeferredItem<@NotNull Item> item,
                       boolean generated) {}

    /* ===================================
     * Constants
     * ===================================
     */
    public static final String MATERIALS_TAB = "materials";
    public static final String MATERIALS_FOLDER = "materials";
    public static final String FORMS_FOLDER = "forms";
    public static final String EXTENSION = ".json";

    /* ===================================
     * Material Registries
     * ===================================
     */
    public static final ResourceKey<Registry<Material>> KEY =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "material"));
    public static final Registry<Material> REGISTRY = new RegistryBuilder<>(KEY).sync(true).create();
    public static final Map<String, MaterialForm> FORMS = new TreeMap<>();
    public static final List<Part> PARTS = new ArrayList<>();
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ModConstants.MOD_ID);
    private static final DeferredRegister<Material> MATERIALS = DeferredRegister.create(KEY, ModConstants.MOD_ID);

    private MaterialFactory() {}

    public static void init(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.STARTUP, MaterialConfig.SPEC);

        List<? extends String> sources = DatagenModLoader.isRunningDataGen() ? List.of() : MaterialConfig.SOURCES.get();

        // Load forms first, since materials refer to them
        FORMS.putAll(MaterialLoader.loadAll(container, sources, FORMS_FOLDER, MaterialForm::fileCodec));
        MaterialLoader.loadAll(container, sources, MATERIALS_FOLDER, _ -> Material.CODEC)
                .forEach(MaterialFactory::register);

        ITEMS.register(bus);
        MATERIALS.register(bus);

        CreativeTabFactory.registerTab(MATERIALS_TAB,
                () -> !PARTS.isEmpty() ? new ItemStack(PARTS.getFirst().item().get()) : new ItemStack(Items.STICK),
                ITEMS.getEntries());

        bus.addListener(AddPackFindersEvent.class, MaterialPack::addPack);
        bus.addListener(NewRegistryEvent.class, event -> event.register(REGISTRY));
        bus.addListener(FMLCommonSetupEvent.class, _ -> validate());
    }

    private static void register(String id, Material material) {
        // Register material
        MATERIALS.register(id, () -> material);

        // Register item parts
        for (MaterialForm form : material.forms()) {
            var item = ITEMS.registerItem(id + "_" + form.id(), Item::new);
            PARTS.add(new Part(id, material, form, item, true));
        }

        // Register existing parts
        material.existing().forEach((form, key) -> {
            if (material.forms().contains(form)) {
                throw new IllegalStateException(id + " lists " + form.id() + " in both forms and existing");
            }

            PARTS.add(new Part(id, material, form, DeferredItem.createItem(key), false));
        });
    }

    private static void validate() {
        for (Part part : PARTS) {
            if (!part.item().isBound()) {
                throw new IllegalStateException(part.id() + " refers to a missing item: " + part.item().getId());
            }
        }

        for (Material material : REGISTRY) {
            material.composition().ifPresent(composition ->
                    composition.components().forEach(entry -> REGISTRY.getOrThrow(entry.material())));
        }
    }
}
