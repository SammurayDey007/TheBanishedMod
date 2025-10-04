package com.messiahofdoom.thebanished.config;

import com.messiahofdoom.thebanished.TheBanishedMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import net.fabricmc.loader.api.FabricLoader;

public class ModConfig {
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("thebanished.json").toFile();

    private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();

    private int ritualDurationSeconds = 30;

    private int cancelHoldDurationSeconds = 40;

    private int unbanishRitualDurationSeconds = 30;

    private boolean toggleDropShard = false;

    public static ModConfig load() {
        ModConfig config = new ModConfig();
        if (CONFIG_FILE.exists()) {
            try {
                FileReader reader = new FileReader(CONFIG_FILE);
                try {
                    config = (ModConfig)GSON.fromJson(reader, ModConfig.class);
                    reader.close();
                } catch (Throwable throwable) {
                    try {
                        reader.close();
                    } catch (Throwable throwable1) {
                        throwable.addSuppressed(throwable1);
                    }
                    throw throwable;
                }
            } catch (IOException e) {
                TheBanishedMod.LOGGER.error("Failed to load config file!", e);
            }
        } else {
            config.save();
        }
        return config;
    }

    public void save() {
        try {
            FileWriter writer = new FileWriter(CONFIG_FILE);
            try {
                GSON.toJson(this, writer);
                writer.close();
            } catch (Throwable throwable) {
                try {
                    writer.close();
                } catch (Throwable throwable1) {
                    throwable.addSuppressed(throwable1);
                }
                throw throwable;
            }
        } catch (IOException e) {
            TheBanishedMod.LOGGER.error("Failed to save config file!", e);
        }
    }

    public int getRitualDurationSeconds() {
        return this.ritualDurationSeconds;
    }

    public void setRitualDurationSeconds(int seconds) {
        this.ritualDurationSeconds = Math.max(1, seconds);
    }

    public int getUnbanishRitualDurationSeconds() {
        return this.ritualDurationSeconds;
    }

    public void setUnbanishRitualDurationSeconds(int seconds) {
        this.ritualDurationSeconds = Math.max(1, seconds);
    }

    public int getCancelHoldDurationSeconds() {
        return this.cancelHoldDurationSeconds;
    }

    public void setCancelHoldDurationSeconds(int seconds) {
        this.cancelHoldDurationSeconds = Math.max(1, seconds);
    }

    public boolean getToggleDropShard(){
        return this.toggleDropShard;
    }

    public void setToggleDropShard(boolean toggle) {
        this.toggleDropShard = toggle;
    }
}
