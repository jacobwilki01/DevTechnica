package io.github.jacobwilki01.test.material;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.neoforged.fml.jarcontents.JarResource;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record Material(String name, int color, List<MaterialForm> forms, Map<MaterialForm, ResourceKey<Item>> existing,
                       Optional<MaterialComposition> composition) {
    public static final Codec<Material> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.NON_EMPTY_STRING.fieldOf("name").forGetter(Material::name),
            ExtraCodecs.STRING_RGB_COLOR.fieldOf("color").forGetter(Material::color),
            MaterialForm.CODEC.listOf().fieldOf("forms").forGetter(Material::forms),
            Codec.unboundedMap(MaterialForm.CODEC, ResourceKey.codec(Registries.ITEM))
                    .optionalFieldOf("existing", Map.of()).forGetter(Material::existing),
            MaterialComposition.CODEC.optionalFieldOf("composition").forGetter(Material::composition)
    ).apply(instance, Material::new));

    public static Material parse(String path, JarResource resource) {
        try (var reader = resource.bufferedReader()) {
            return CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                    .getOrThrow(msg -> new IllegalStateException("Invalid material " + path + ": " + msg));
        } catch (IOException | JsonParseException e) {
            throw new IllegalStateException("Could not read material from " + path, e);
        }
    }
}
