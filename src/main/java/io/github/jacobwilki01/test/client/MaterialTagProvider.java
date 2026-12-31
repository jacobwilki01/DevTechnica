package io.github.jacobwilki01.test.client;

import io.github.jacobwilki01.test.material.MaterialFactory;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

import java.util.concurrent.CompletableFuture;

public class MaterialTagProvider extends ItemTagsProvider {
    public MaterialTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (MaterialFactory.Part part : MaterialFactory.PARTS) {
            TagKey<Item> materialTag = part.form().tag(part.id());

            tag(materialTag).add(part.item().key());
            tag(part.form().tag()).addTag(materialTag);
        }
    }
}
