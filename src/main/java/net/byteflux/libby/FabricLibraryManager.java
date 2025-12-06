package net.byteflux.libby;

import net.byteflux.libby.logging.adapters.FabricLogAdapter;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import static java.util.Objects.requireNonNull;

/**
 * A runtime dependency manager for Fabric mods.
 */
public class FabricLibraryManager extends LibraryManager {
    private final ModContainer modContainer;

    /**
     * Creates a new Fabric library manager.
     *
     * @param logger        the mod logger
     * @param modId         the id of the mod
     */
    public FabricLibraryManager(Logger logger,
                                String modId) {
        this(logger, FabricLoader.getInstance().getConfigDir().resolve(modId), modId, "lib");
    }

    /**
     * Creates a new Fabric library manager.
     *
     * @param logger        the mod logger
     * @param dataDirectory mod's data directory
     * @param modId         the id of the mod
     */
    public FabricLibraryManager(Logger logger,
                                Path dataDirectory,
                                String modId) {
        this(logger, dataDirectory, modId, "lib");
    }

    /**
     * Creates a new Fabric library manager.
     *
     * @param logger        the mod logger
     * @param dataDirectory mod's data directory
     * @param modId         the id of the mod
     * @param directoryName download directory name
     */
    public FabricLibraryManager(Logger logger,
                                Path dataDirectory,
                                String modId,
                                String directoryName) {
        super(new FabricLogAdapter(logger), dataDirectory, directoryName);
        this.modContainer = FabricLoader.getInstance().getModContainer(requireNonNull(modId, "modId")).orElseThrow(() -> new NullPointerException("modContainer"));
    }

    /**
     * Adds a file to the Fabric mod's classpath.
     *
     * @param file the file to add
     */
    @Override
    protected void addToClasspath(Path file) {
        FabricLauncherBase.getLauncher().addToClassPath(file);
    }

    @Override
    protected InputStream getPluginResourceAsInputStream(String path) {
        try {
            return Files.newInputStream(Objects.requireNonNull(modContainer.findPath(path).orElse(null)));
        } catch (IOException e) {
            return null;
        }
    }
}