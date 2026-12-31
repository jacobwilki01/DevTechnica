package io.github.jacobwilki01.test.client;

import io.github.jacobwilki01.test.material.MaterialFactory;
import io.github.jacobwilki01.test.tab.CreativeTabFactory;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class MaterialNameProvider extends LanguageProvider {
    public MaterialNameProvider(PackOutput output) {
        super(output, "en_us");
    }

    @Override
    protected void addTranslations() {
        add(CreativeTabFactory.titleKey(MaterialFactory.MATERIALS_TAB), "Test Mod: Materials");
    }
}
