package toni.distractionfreerecipes.platform.fabric;

//? fabric {
import toni.distractionfreerecipes.DistractionFreeRecipesClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DistractionFreeRecipesClient.init();
    }
}
//?}
