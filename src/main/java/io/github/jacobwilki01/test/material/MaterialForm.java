package io.github.jacobwilki01.test.material;

import com.mojang.serialization.Codec;
import io.github.jacobwilki01.test.ModConstants;
import lombok.Getter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public enum MaterialForm implements StringRepresentable {
    DUST("%s Dust", "dusts"),
    GEAR("%s Gear", "gears"),
    INGOT("%s Ingot", "ingots"),
    NUGGET("%s Nugget", "nuggets"),
    PLATE("%s Plate", "plates"),
    ROD("%s Rod", "rods");

    public static final Codec<MaterialForm> CODEC = StringRepresentable.fromEnum(MaterialForm::values);

    @Getter
    private final String namePattern;

    @Getter
    private final String tag;

    MaterialForm(String namePattern, String tag) {
        this.namePattern = namePattern;
        this.tag = tag;
    }

    @Override
    public @NotNull String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Identifier model() {
        return Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "item/material/" + getSerializedName());
    }

    public TagKey<Item> tag() {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", tag));
    }

    public TagKey<Item> tag(String materialId) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", tag + "/" + materialId));
    }
}
