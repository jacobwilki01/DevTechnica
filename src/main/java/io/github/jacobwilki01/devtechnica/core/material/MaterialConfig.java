package io.github.jacobwilki01.devtechnica.core.material;

import io.github.jacobwilki01.devtechnica.core.ModConstants;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class MaterialConfig {
    public static final String BUILT_IN = "built-in";
    public static final String DEFAULT_SOURCE = ModConstants.MOD_ID;

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SOURCES;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        SOURCES = builder
                .comment("Places to load materials and forms from: folders, or .zip/.jar files.",
                        "Each one can have a materials folder and a forms folder.")
                .gameRestart()
                .defineListAllowEmpty("material_sources", List.of(BUILT_IN, DEFAULT_SOURCE), () -> "",
                        value -> value instanceof String path && !path.isBlank());
        SPEC = builder.build();
    }

    private MaterialConfig() {}
}
