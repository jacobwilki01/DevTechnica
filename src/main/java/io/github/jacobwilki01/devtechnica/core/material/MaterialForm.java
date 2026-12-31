package io.github.jacobwilki01.devtechnica.core.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.jacobwilki01.devtechnica.core.ModConstants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;

public record MaterialForm(String id, String namePattern, String tagFolder, Identifier texture) {
    /* ===================================
     * Codecs
     * ===================================
     */
    // Looks up a loaded form by ID
    public static final Codec<MaterialForm> CODEC = Codec.STRING.comapFlatMap(MaterialForm::find, MaterialForm::id);

    private static final Codec<String> NAME_PATTERN = Codec.STRING.validate(pattern -> pattern.contains("%s")
            ? DataResult.success(pattern)
            : DataResult.error(() -> "Name must contain %s: " + pattern));

    // Reads a whole form file
    public static Codec<MaterialForm> fileCodec(String id) {
        return RecordCodecBuilder.create(instance -> instance.group(
                NAME_PATTERN.fieldOf("name").forGetter(MaterialForm::namePattern),
                ExtraCodecs.NON_EMPTY_STRING.fieldOf("tag").forGetter(MaterialForm::tagFolder),
                Identifier.CODEC.optionalFieldOf("texture", modelId(id)).forGetter(MaterialForm::texture)
        ).apply(instance, (name, tag, texture) -> new MaterialForm(id, name, tag, texture)));
    }

    private static DataResult<MaterialForm> find(String id) {
        MaterialForm form = MaterialFactory.FORMS.get(id);
        return form != null ? DataResult.success(form)
                : DataResult.error(() -> "Unknown form " + id + ", expected one of " + MaterialFactory.FORMS.keySet());
    }

    private static Identifier modelId(String id) {
        return Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "item/material/" + id);
    }

    public Identifier model() {
        return modelId(id);
    }

    public String displayName(Material material) {
        return namePattern.replace("%s", material.name());
    }

    public TagKey<Item> tag() {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", tagFolder));
    }

    public TagKey<Item> tag(String materialId) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", tagFolder + "/" + materialId));
    }
}
