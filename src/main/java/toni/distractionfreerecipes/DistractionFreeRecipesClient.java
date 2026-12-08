package toni.distractionfreerecipes;

import toni.distractionfreerecipes.platform.Platform;

/** Client-only setup, called by each loader's client entry after {@link DistractionFreeRecipes#init}. Never runs on a dedicated server. */
public final class DistractionFreeRecipesClient {
    private DistractionFreeRecipesClient() {
    }

    public static void init() {
        DfrConfig.load();
        DistractionFreeRecipes.LOG.info("{} client ready", DistractionFreeRecipes.NAME);
    }
}
