package io.github.jacobwilki01.devtechnica.core.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;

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
}
