package io.github.jacobwilki01.devtechnica.core.material;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.jarcontents.JarContents;
import net.neoforged.fml.jarcontents.JarResource;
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
import java.util.function.Function;

public class MaterialLoader {
    private static final String EXTENSION = ".json";
    private static final Logger LOGGER = LoggerFactory.getLogger(MaterialLoader.class);

    private MaterialLoader() {}

    public static <T> Map<String, T> loadAll(ModContainer container, List<? extends String> sources, String folder,
                                             Function<String, Codec<T>> codec) {
        Map<String, T> entries = new TreeMap<>();

        for (String source : sources) {
            if (source.equals(MaterialConfig.BUILT_IN)) {
                read(MaterialConfig.BUILT_IN, container.getModInfo().getOwningFile().getFile().getContents(), folder,
                        codec, entries);
            } else {
                readExternal(FMLPaths.CONFIGDIR.get(), source, folder, codec, entries);
            }
        }

        LOGGER.info("Loaded {} {}: {}", entries.size(), folder, entries.keySet());
        return entries;
    }

    private static <T> void readExternal(Path configDir, String source, String folder, Function<String, Codec<T>> codec,
                                         Map<String, T> entries) {
        Path path = configDir.resolve(source);

        try {
            if (source.equals(MaterialConfig.DEFAULT_SOURCE))
                Files.createDirectories(path.resolve(folder));

            if (!Files.exists(path))
                throw new IllegalStateException("Material source does not exist: " + path);

            try (JarContents contents = JarContents.ofPath(path)) {
                read(path.toString(), contents, folder, codec, entries);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read material source " + path, e);
        }
    }

    private static <T> void read(String source, JarContents contents, String folder, Function<String, Codec<T>> codec,
                                 Map<String, T> entries) {
        contents.visitContent(folder, (path, resource) -> {
            if (!path.endsWith(EXTENSION))
                return;

            String id = path.substring(folder.length() + 1, path.length() - EXTENSION.length());
            if (entries.put(id, parse(source + ": " + path, resource, codec.apply(id))) != null)
                LOGGER.info("{} in {} is replaced by {}", id, folder, source);
        });
    }

    private static <T> T parse(String path, JarResource resource, Codec<T> codec) {
        try (var reader = resource.bufferedReader()) {
            return codec.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                    .getOrThrow(msg -> new IllegalStateException("Invalid file " + path + ": " + msg));
        } catch (IOException | JsonParseException e) {
            throw new IllegalStateException("Could not read " + path, e);
        }
    }
}
