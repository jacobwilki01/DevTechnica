package io.github.jacobwilki01.test.material;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class MaterialConfig {
    public static final String BUILT_IN = "built-in";
    public static final String DEFAULT_SOURCE = "cjwilktest/materials";

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SOURCES;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        SOURCES = builder
                .comment("Additional places to load JSON materials from: folders, or .zip/.jr files.")
                .gameRestart()
                .defineListAllowEmpty("material_sources", List.of(BUILT_IN, DEFAULT_SOURCE), () -> "",
                        value -> value instanceof String path && !path.isBlank());
        SPEC = builder.build();
    }

    private MaterialConfig() {}
}
