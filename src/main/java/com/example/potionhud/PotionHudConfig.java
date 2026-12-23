package com.example.potionhud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class PotionHudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("potionhud.json");
    private static PotionHudConfig instance;

    public boolean enabled = true;
    public boolean hideVanilla = true;
    public boolean showIcons = true;
    public boolean shadow = true;
    public int x = 4;
    public int y = 80;
    public float scale = 1.0f;
    public int iconGap = 4;
    public int lineGap = 4;
    public String font = "minecraft:default";
    public int nameColor = 0xFFFFFF;
    public int timerColor = 0xAAAAAA;

    public static PotionHudConfig get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) instance = GSON.fromJson(Files.readString(FILE), PotionHudConfig.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (instance == null) instance = new PotionHudConfig();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(get()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
