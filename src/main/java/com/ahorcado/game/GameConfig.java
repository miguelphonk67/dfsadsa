package com.ahorcado.game;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Se guarda en config/ahorcado.json. También se puede editar a mano y reiniciar. */
public class GameConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public int durationSeconds = 1200;          // 20 minutos
    public int eliminatedCount = 2;              // equipos con menos puntos que se eliminan
    public String eliminationCommand = "";       // ej: gamemode spectator %player%
    public int teamSize = 5;                     // jugadores por equipo (cupo de la soga)
    public Map<String, Integer> letters = new LinkedHashMap<>();   // equipo -> letra (0=A ... 25=Z)
    public int chatPenaltyPoints = 10;           // trampa: escribir en el chat (0 = desactivado)
    public List<String> words = new ArrayList<>(List.of("casa", "perro", "guitarra", "montaña", "elefante", "pirata"));
    public List<String> teams = new ArrayList<>();                 // equipos (scoreboard) que juegan
    public Map<String, String> lecterns = new LinkedHashMap<>();   // "dim|x|y|z" -> equipo

    private static Path path() { return FMLPaths.CONFIGDIR.get().resolve("ahorcado.json"); }

    public static GameConfig load() {
        try {
            if (Files.exists(path())) {
                GameConfig c = GSON.fromJson(Files.readString(path()), GameConfig.class);
                if (c != null) return c;
            }
        } catch (Exception ignored) {}
        GameConfig c = new GameConfig();
        c.save();
        return c;
    }

    public void save() {
        try { Files.writeString(path(), GSON.toJson(this)); } catch (IOException ignored) {}
    }
}
