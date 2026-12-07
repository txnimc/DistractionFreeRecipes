package toni.distractionfreerecipes;

import toni.distractionfreerecipes.platform.Platform;
import toni.distractionfreerecipes.playtest.PlaytestChecks;

/** Client-only setup, called by each loader's client entry after {@link DistractionFreeRecipes#init}. Never runs on a dedicated server. */
public final class DistractionFreeRecipesClient {
    private DistractionFreeRecipesClient() {
    }

    public static void init() {
        // Checks a playtest script can run with `java <name>` (dev/playtest/README.md). Registering is free; they only
        // run during a playtest. Add one for each feature you want checked from inside the game.
        PlaytestChecks.register("mod_loaded", () -> PlaytestChecks.result(Platform.get() != null,
            "platform " + (Platform.get() == null ? "missing" : Platform.get().loader())));
        DfrConfig.load();
        toni.distractionfreerecipes.selftest.DfrChecks.register();
        DistractionFreeRecipes.LOG.info("{} client ready", DistractionFreeRecipes.NAME);
    }
}
