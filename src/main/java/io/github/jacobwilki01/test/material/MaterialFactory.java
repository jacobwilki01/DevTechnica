package io.github.jacobwilki01.test.material;

import io.github.jacobwilki01.test.ModConstants;
import io.github.jacobwilki01.test.tab.CreativeTabFactory;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.data.loading.DatagenModLoader;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
    public static final String EXTENSION = ".json";

    /* ===================================
     * Material Registries
     * ===================================
     */
    public static final ResourceKey<Registry<Material>> KEY =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "material"));
    public static final Registry<Material> REGISTRY = new RegistryBuilder<>(KEY).sync(true).create();
    public static final List<Part> PARTS = new ArrayList<>();
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ModConstants.MOD_ID);
    private static final DeferredRegister<Material> MATERIALS = DeferredRegister.create(KEY, ModConstants.MOD_ID);

    /* ===================================
     * Utilities
     * ===================================
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(MaterialFactory.class);

    private MaterialFactory() {}

    public static void init(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.STARTUP, MaterialConfig.SPEC);

        List<? extends String> sources = DatagenModLoader.isRunningDataGen() ? List.of() : MaterialConfig.SOURCES.get();
        MaterialLoader.loadAll(container, sources).forEach(MaterialFactory::register);

        ITEMS.register(bus);
        MATERIALS.register(bus);

        CreativeTabFactory.registerTab(MATERIALS_TAB, () -> new ItemStack(PARTS.getFirst().item().get()), ITEMS.getEntries());

        bus.addListener(NewRegistryEvent.class, event -> event.register(REGISTRY));
        bus.addListener(FMLCommonSetupEvent.class, _ -> validate());
    }

    private static void register(String id, Material material) {
        // Register material
        MATERIALS.register(id, () -> material);

        // Register item parts
        for (MaterialForm form : material.forms()) {
            var item = ITEMS.registerItem(id + "_" + form.getSerializedName(), Item::new);
            PARTS.add(new Part(id, material, form, item, true));
        }

        // Register existing parts
        material.existing().forEach((form, key) -> {
            if (material.forms().contains(form)) {
                throw new IllegalStateException(id + " lists " + form.getSerializedName() + " in both forms and existing");
            }

            PARTS.add(new Part(id, material, form, DeferredItem.createItem(key), false));
        });
    }

    private static Map<String, Material> load(ModContainer container) {
        Map<String, Material> materials = new TreeMap<>();

        container.getModInfo().getOwningFile().getFile().getContents()
                .visitContent(MATERIALS_FOLDER, (path, resource) -> {
                    if (!path.endsWith(EXTENSION))
                        return;

                    String id = path.substring(MATERIALS_FOLDER.length() + 1, path.length() - EXTENSION.length());
                    materials.put(id, Material.parse(path, resource));
                });
        LOGGER.info("Loaded {} materials: {}", materials.size(), materials.keySet());

        return materials;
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
