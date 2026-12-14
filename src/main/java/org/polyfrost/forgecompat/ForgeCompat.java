package org.polyfrost.forgecompat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * ForgeCompat for Minecraft 1.20.4 (Fabric).
 * <p>
 * The actual Forge-to-Fabric bridging for 1.20.4 mods is done by
 * <a href="https://modrinth.com/mod/connector">Sinytra Connector</a>, which this
 * mod depends on. ForgeCompat itself only checks that Connector is present and
 * reports the setup in the log; see PORTING.md for details.
 */
public final class ForgeCompat implements ClientModInitializer {
    private static final Logger LOGGER = LogManager.getLogger("ForgeCompat");
    private static final String CONNECTOR_ID = "connector";
    private static final String CONFIG_FILE = "forgecompat.properties";

    @Override
    public void onInitializeClient() {
        boolean enabled = isEnabled();
        FabricLoader.getInstance().getModContainer(CONNECTOR_ID).ifPresentOrElse(
                container -> LOGGER.info(
                        "Sinytra Connector {} detected: Forge mods for Minecraft 1.20.4 "
                                + "will load through it (ForgeCompat enabled={}).",
                        container.getMetadata().getVersion().getFriendlyString(), enabled),
                () -> LOGGER.warn(
                        "Sinytra Connector is not installed, so Forge mods cannot load on Fabric yet. "
                                + "Install Connector for Minecraft 1.20.4."));
    }

    private static boolean isEnabled() {
        Path configDir = FabricLoader.getInstance().getConfigDir();
        Path configFile = configDir.resolve(CONFIG_FILE);
        Properties properties = new Properties();
        try {
            if (Files.exists(configFile)) {
                try (InputStream in = Files.newInputStream(configFile)) {
                    properties.load(in);
                }
            } else {
                properties.setProperty("enabled", "true");
                try (OutputStream out = Files.newOutputStream(configFile)) {
                    properties.store(out, "ForgeCompat — set enabled=false to silence the startup report");
                }
            }
        } catch (IOException e) {
            LOGGER.warn("Could not read or write {}", configFile, e);
        }
        return !Boolean.FALSE.toString().equalsIgnoreCase(properties.getProperty("enabled", "true").trim());
    }
}
