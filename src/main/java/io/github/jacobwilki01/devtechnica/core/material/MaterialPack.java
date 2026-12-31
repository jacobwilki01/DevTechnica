package io.github.jacobwilki01.devtechnica.core.material;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.jacobwilki01.devtechnica.core.ModConstants;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.InclusiveRange;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.resource.EmptyPackResources;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MaterialPack extends EmptyPackResources {
    /* ===================================
     * Pack Metadata
     * ===================================
     */
    private final PackType type;
    private final Map<Identifier, JsonElement> files;

    public MaterialPack(PackLocationInfo packId, PackMetadataSection packMeta, PackType type,
                        Map<Identifier, JsonElement> files) {
        super(packId, packMeta);
        this.type = type;
        this.files = files;
    }

    /* ===================================
     * Pack Builder Methods
     * ===================================
     */
    public static void addPack(AddPackFindersEvent event) {
        Pack pack = create(event.getPackType());
        event.addRepositorySource(consumer -> consumer.accept(pack));
    }

    private static Pack create(PackType type) {
        Map<Identifier, JsonElement> files = type == PackType.CLIENT_RESOURCES
                ? assets() : data();

        Component title = Component.literal("DevTechnica: Generated Materials");
        PackLocationInfo location = new PackLocationInfo(ModConstants.MOD_ID + "_materials", title,
                PackSource.BUILT_IN, Optional.empty());
        PackMetadataSection metadata = new PackMetadataSection(title,
                new InclusiveRange<>(SharedConstants.getCurrentVersion().packVersion(type)));

        Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
            @Override
            public @NotNull PackMetadataResources openMetadata(@NotNull PackLocationInfo info) {
                return new MaterialPack(info, metadata, type, files);
            }

            @Override
            public @NotNull Stream<PackResources> openResources(@NotNull PackLocationInfo info, @NotNull Pack.Metadata meta) {
                return Stream.of(new MaterialPack(info, metadata, type, files));
            }
        };

        return Pack.readMetaAndCreate(location, supplier, type,
                new PackSelectionConfig(true, Pack.Position.BOTTOM, false));
    }

    /* ===================================
     * Client Pack Builder Methods
     * ===================================
     */
    private static Map<Identifier, JsonElement> assets() {
        Map<Identifier, JsonElement> files = new TreeMap<>();
        JsonObject names = new JsonObject();

        // Add form models
        for (MaterialForm form : MaterialFactory.FORMS.values()) {
            files.put(form.model().withPath(path -> "models/" + path + ".json"), formModel(form));
        }

        // Add item definitions and names
        for (MaterialFactory.Part part : MaterialFactory.PARTS) {
            if (!part.generated()) {
                continue;
            }

            Identifier item = part.item().getId();
            files.put(item.withPath(path -> "items/" + path + ".json"), itemDefinition(part));
            names.addProperty(item.toLanguageKey("item"), part.form().displayName(part.material()));
        }

        files.put(Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "lang/en_us.json"), names);
        return files;
    }

    private static JsonObject formModel(MaterialForm form) {
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", form.texture().toString());

        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:item/generated");
        root.add("textures", textures);

        return root;
    }

    private static JsonObject itemDefinition(MaterialFactory.Part part) {
        JsonObject tint = new JsonObject();
        tint.addProperty("type", "minecraft:constant");
        tint.addProperty("value", part.material().color());

        JsonArray tints = new JsonArray();
        tints.add(tint);

        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", part.form().model().toString());
        model.add("tints", tints);

        JsonObject root = new JsonObject();
        root.add("model", model);

        return root;
    }

    /* ===================================
     * Server Pack Builder Methods
     * ===================================
     */
    private static Map<Identifier, JsonElement> data() {
        Map<Identifier, JsonElement> files = new TreeMap<>();

        for (MaterialFactory.Part part : MaterialFactory.PARTS) {
            Identifier materialTag = part.form().tag(part.id()).location();

            addToTag(files, materialTag, part.item().getId().toString());
            addToTag(files, part.form().tag().location(), "#" + materialTag);
        }

        return files;
    }

    private static void addToTag(Map<Identifier, JsonElement> files, Identifier tag, String entry) {
        JsonElement file = files.computeIfAbsent(tag.withPath(path -> "tags/item/" + path + ".json"), _ -> {
            JsonObject root = new JsonObject();
            root.add("values", new JsonArray());
            return root;
        });

        file.getAsJsonObject().getAsJsonArray("values").add(entry);
    }

    /* ===================================
     * Overrides
     * ===================================
     */
    @Override
    public IoSupplier<InputStream> getResource(@NotNull PackType type, @NotNull Identifier location) {
        JsonElement file = type == this.type ? files.get(location) : null;
        return file == null ? null : open(file);
    }

    @Override
    public void listResources(@NotNull PackType type, @NotNull String namespace, @NotNull String directory,
                              PackResources.@NotNull ResourceOutput output) {
        if (type != this.type)
            return;

        files.forEach((location, file) -> {
            if (location.getNamespace().equals(namespace) && location.getPath().startsWith(directory + "/"))
                output.accept(location, open(file));
        });
    }

    @Override
    public @NotNull Set<String> getNamespaces(@NotNull PackType type) {
        return type != this.type ? Set.of()
                : files.keySet().stream().map(Identifier::getNamespace).collect(Collectors.toSet());
    }

    private static IoSupplier<InputStream> open(JsonElement file) {
        return () -> new ByteArrayInputStream(file.toString().getBytes(StandardCharsets.UTF_8));
    }
}
