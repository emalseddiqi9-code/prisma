package de.prisma;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PrismaConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static PrismaConfig instance = new PrismaConfig();

    public int theme = 0;
    public boolean totem = true;
    public boolean potion = true;
    public boolean coords = false;
    public boolean effects = true;

    public static PrismaConfig get() {
        return instance;
    }

    public static Theme theme() {
        Theme[] all = Theme.values();
        return all[Math.floorMod(instance.theme, all.length)];
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("prisma.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                PrismaConfig loaded = GSON.fromJson(Files.readString(f), PrismaConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            }
        } catch (Exception ignored) {
            // kaputte Datei: Standardwerte behalten
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(instance));
        } catch (IOException ignored) {
            // nicht kritisch
        }
    }
}
