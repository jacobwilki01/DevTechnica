package io.github.jacobwilki01.devtechnica.core.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;

import java.util.List;

public record MaterialComposition(List<Entry> components) {
    public record Entry(ResourceKey<Material> material, int count) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceKey.codec(MaterialFactory.KEY).fieldOf("material").forGetter(Entry::material),
                ExtraCodecs.POSITIVE_INT.fieldOf("count").forGetter(Entry::count)
        ).apply(instance, Entry::new));
    }

    public static final Codec<MaterialComposition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.nonEmptyList(Entry.CODEC.listOf()).fieldOf("components").forGetter(MaterialComposition::components)
    ).apply(instance, MaterialComposition::new));
}
