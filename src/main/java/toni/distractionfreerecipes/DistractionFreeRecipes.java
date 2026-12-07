package toni.distractionfreerecipes;

import toni.distractionfreerecipes.platform.Platform;
import toni.distractionfreerecipes.playtest.PlaytestBoot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entry point. Every loader's entry class (platform/<loader>) calls {@link #init} first, on the client and on
 * a dedicated server. Keep loader-specific code out of here: ask {@link Platform#get()} for what differs.
 */
public final class DistractionFreeRecipes {
    public static final String MOD_ID = "distraction_free_recipes";
    public static final String NAME = "Distraction Free Recipes";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    private DistractionFreeRecipes() {
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        PlaytestBoot.init();
        LOG.info("{} loaded on {}", NAME, platform.loader());
    }
}
