package io.github.jacobwilki01.test.client;

import io.github.jacobwilki01.test.material.MaterialFactory;
import io.github.jacobwilki01.test.material.MaterialForm;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.data.PackOutput;
import org.jetbrains.annotations.NotNull;

public class MaterialModelProvider extends ModelProvider {
    public MaterialModelProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void registerModels(@NotNull BlockModelGenerators blockModels, @NotNull ItemModelGenerators itemModels) {
        for (MaterialForm form : MaterialForm.values()) {
            ModelTemplates.FLAT_ITEM.create(form.model(), TextureMapping.layer0(new Material(form.model())),
                    itemModels.modelOutput);
        }
        for (MaterialFactory.Part part : MaterialFactory.PARTS.stream().filter(MaterialFactory.Part::generated).toList()) {
            itemModels.itemModelOutput.accept(part.item().get(), ItemModelUtils.tintedModel(
                    part.form().model(), ItemModelUtils.constantTint(part.material().color())));
        }
    }
}
