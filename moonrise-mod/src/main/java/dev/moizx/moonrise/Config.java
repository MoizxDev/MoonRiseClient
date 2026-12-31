package dev.moizx.moonrise;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public static final String[] CAPES = {"off", "midnight", "nebula", "mars", "aurora", "sunset"};

    public static boolean fps = true;
    public static boolean keys = true;
    public static int cape = 1;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("moonrise.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(FILE)) {
            p.load(in);
            fps = Boolean.parseBoolean(p.getProperty("fps", "true"));
            keys = Boolean.parseBoolean(p.getProperty("keys", "true"));
            cape = Math.floorMod(Integer.parseInt(p.getProperty("cape", "1")), CAPES.length);
        } catch (IOException | NumberFormatException e) {
            System.err.println("MoonRise could not read its settings: " + e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("fps", String.valueOf(fps));
        p.setProperty("keys", String.valueOf(keys));
        p.setProperty("cape", String.valueOf(cape));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            p.store(out, "MoonRise");
        } catch (IOException e) {
            System.err.println("MoonRise could not save its settings: " + e);
        }
    }
}
