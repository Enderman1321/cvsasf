package pl.visualsy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Ustawienia zapisywane w config/visualsy.json */
public final class Config {
    public static final class ModuleState {
        public boolean enabled = true;
        public int x;
        public int y;
        public float scale = 1f;
    }

    static final class Data {
        boolean hudEnabled = true;
        float accentHue = 0.75f;
        boolean rainbow = false;
        float bgAlpha = 0.55f;
        int radius = 3;
        Map<String, ModuleState> modules = new LinkedHashMap<>();
    }

    public static boolean hudEnabled = true;
    public static float accentHue = 0.75f;
    public static boolean rainbow = false;
    public static float bgAlpha = 0.55f;
    public static int radius = 3;
    public static Map<String, ModuleState> modules = new LinkedHashMap<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Config() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("visualsy.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (!Files.exists(p)) return;
            try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                Data d = GSON.fromJson(r, Data.class);
                if (d == null) return;
                hudEnabled = d.hudEnabled;
                accentHue = d.accentHue;
                rainbow = d.rainbow;
                bgAlpha = d.bgAlpha;
                radius = d.radius;
                if (d.modules != null) modules = d.modules;
            }
        } catch (Exception e) {
            System.err.println("[Visualsy] Nie udalo sie wczytac configu: " + e);
        }
    }

    public static void save() {
        try {
            Data d = new Data();
            d.hudEnabled = hudEnabled;
            d.accentHue = accentHue;
            d.rainbow = rainbow;
            d.bgAlpha = bgAlpha;
            d.radius = radius;
            d.modules = modules;
            try (Writer w = Files.newBufferedWriter(path(), StandardCharsets.UTF_8)) {
                GSON.toJson(d, w);
            }
        } catch (Exception e) {
            System.err.println("[Visualsy] Nie udalo sie zapisac configu: " + e);
        }
    }

    public static ModuleState state(String id, int defX, int defY) {
        return modules.computeIfAbsent(id, k -> {
            ModuleState s = new ModuleState();
            s.x = defX;
            s.y = defY;
            return s;
        });
    }
}
