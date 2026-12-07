package toni.distractionfreerecipes.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;

/** JEI's own plugin API hands over its runtime (the search text). Found by JEI: annotation, or the Fabric entrypoint. */
@JeiPlugin
public final class DfrJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        //? if >=1.21 {
        return Identifier.fromNamespaceAndPath("distraction_free_recipes", "jei");
        //?} else {
        /*return new Identifier("distraction_free_recipes", "jei");
        *///?}
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        JeiCompat.runtime = jeiRuntime;
    }

    @Override
    public void onRuntimeUnavailable() {
        JeiCompat.runtime = null;
    }
}
