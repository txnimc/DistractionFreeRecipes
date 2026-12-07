package toni.distractionfreerecipes;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import toni.distractionfreerecipes.platform.Platform;

/** The settings, in config/distraction_free_recipes.json. The in-game toggle button writes "enabled". */
public final class DfrConfig {
    public static final String FILE_NAME = "distraction_free_recipes.json";

    /** Hide the recipe viewer's item list while its search field is empty. */
    public static volatile boolean enabled = true;
    /** EMI only: draw the search field's background fainter. */
    public static volatile boolean lowerOpacity = false;
    /** Show "Search to View Recipes" where the list would be. */
    public static volatile boolean showText = true;
    /** Show the "Show Recipes" / "Hide Recipes" button. */
    public static volatile boolean showToggleButton = true;

    private DfrConfig() {
    }

    private static Path file() {
        return Platform.get().configDir().resolve(FILE_NAME);
    }

    private static boolean bool(JsonObject json, String key, boolean fallback) {
        return json.has(key) && json.get(key).isJsonPrimitive() ? json.get(key).getAsBoolean() : fallback;
    }

    public static void load() {
        Path file = file();
        if (!Files.exists(file)) {
            save();
            return;
        }
        try {
            JsonObject json = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            enabled = bool(json, "enabled", true);
            lowerOpacity = bool(json, "lowerOpacity", false);
            showText = bool(json, "showText", true);
            showToggleButton = bool(json, "showToggleButton", true);
        } catch (IOException | RuntimeException e) {
            DistractionFreeRecipes.LOG.warn("Could not read config/{}, using the defaults", FILE_NAME, e);
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("_enabled", "Hide the recipe viewer's item list until you type in its search field");
        json.addProperty("enabled", enabled);
        json.addProperty("_lowerOpacity", "EMI only: make the search field's background fainter");
        json.addProperty("lowerOpacity", lowerOpacity);
        json.addProperty("_showText", "Show the 'Search to View Recipes' hint where the list would be");
        json.addProperty("showText", showText);
        json.addProperty("_showToggleButton", "Show the 'Show Recipes' / 'Hide Recipes' button");
        json.addProperty("showToggleButton", showToggleButton);
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(json) + "\n", StandardCharsets.UTF_8);
        } catch (IOException e) {
            DistractionFreeRecipes.LOG.warn("Could not write config/{}", FILE_NAME, e);
        }
    }
}
