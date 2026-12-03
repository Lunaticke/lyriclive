package com.lyriclive;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Config simple stockee dans config/lyriclive.json */
public final class Config {
	public static Config I = new Config();
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("lyriclive.json"); }

	public static final int[] COLORS = {0xFFFFFF, 0x55FFFF, 0xFF55FF, 0xFFFF55, 0x55FF55, 0xFF5555, 0xFFAA00};
	public static final String[] COLOR_NAMES = {"Blanc", "Cyan", "Rose", "Jaune", "Vert", "Rouge", "Orange"};

	public boolean enabled = true;
	public boolean autoDetect = true;
	public boolean glow = true;
	public float scale = 1.6f;
	public int yPercent = 22;      // position verticale (% de la hauteur)
	public int colorIndex = 1;
	public int neighbors = 2;      // lignes affichees avant/apres
	public int offsetMs = 0;       // decalage de synchro
	public int port = 8765;        // port du pont local

	public int color() { return COLORS[Math.floorMod(colorIndex, COLORS.length)]; }

	public static void load() {
		try {
			Path p = file();
			if (Files.exists(p)) {
				Config c = GSON.fromJson(Files.readString(p), Config.class);
				if (c != null) I = c;
			}
		} catch (Exception e) {
			LyricLiveClient.LOG.warn("Config illisible, valeurs par defaut", e);
		}
		save();
	}

	public static void save() {
		try {
			Files.writeString(file(), GSON.toJson(I));
		} catch (Exception e) {
			LyricLiveClient.LOG.warn("Impossible d'ecrire la config", e);
		}
	}
}
