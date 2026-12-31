package io.github.jacobwilki01.test.material;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.jarcontents.JarContents;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class MaterialLoader {
    private static final String FOLDER = "materials";
    private static final String EXTENSION = ".json";
    private static final Logger LOGGER = LoggerFactory.getLogger(MaterialLoader.class);

    private MaterialLoader() {}

    public static Map<String, Material> loadAll(ModContainer container, List<? extends String> sources) {
        Map<String, Material> materials = new TreeMap<>();

        for (String source : sources) {
            if (source.equals(MaterialConfig.BUILT_IN)) {
                read(MaterialConfig.BUILT_IN, container.getModInfo().getOwningFile().getFile().getContents(), FOLDER,
                        materials);
            } else {
                readExternal(FMLPaths.CONFIGDIR.get(), source, materials);
            }
        }

        LOGGER.info("Loaded {} materials", materials.size());
        return materials;
    }

    private static void readExternal(Path configDir, String source, Map<String, Material> materials) {
        Path path = configDir.resolve(source);

        try {
            if (source.equals(MaterialConfig.DEFAULT_SOURCE))
                Files.createDirectories(path);

            if (!Files.exists(path))
                throw new IllegalStateException("Material source does not exist: " + path);

            try (JarContents contents = JarContents.ofPath(path)) {
                read(path.toString(), contents, "", materials);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read material source " + path, e);
        }
    }

    private static void read(String source, JarContents contents, String folder, Map<String, Material> materials) {
        int prefix = folder.isEmpty() ? 0 : folder.length() + 1;

        contents.visitContent(folder, (path, resource) -> {
            if (!path.endsWith(EXTENSION))
                return;

            String id = path.substring(prefix, path.length() - EXTENSION.length());
            if (materials.put(id, Material.parse(source + ": " + path, resource)) != null)
                LOGGER.info("Material {} is replaced by {}", id, source);
        });
    }
}

