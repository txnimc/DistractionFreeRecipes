package toni.distractionfreerecipes.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Adds the mixins for the recipe viewers that are installed (they are not listed in the mixin json): EMI, else JEI
 * (EMI hides JEI's overlay), and REI. Runs before the game's classes may be loaded: nothing here may touch a
 * Minecraft class or one of ours that does.
 */
public final class DfrMixinPlugin implements IMixinConfigPlugin {
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("Distraction Free Recipes");
    /** The viewers hooked, for the log and the playtests. */
    public static volatile String viewers = "";

    private static boolean present(String className) {
        return DfrMixinPlugin.class.getClassLoader().getResource(className.replace('.', '/') + ".class") != null;
    }

    @Override
    public List<String> getMixins() {
        List<String> mixins = new ArrayList<>();
        List<String> found = new ArrayList<>();
        // EMI only has releases up to 1.21.1; its search box mixin differs between 1.20.1 and 1.21.1
        //? if >=26.1 {
        String emiSearchBox = null;
        //?} elif >=1.21 {
        /*String emiSearchBox = "emi.EmiSearchBoxMixin";
        *///?} else {
        /*String emiSearchBox = "emi.EmiSearchBoxLegacyMixin";
        *///?}
        boolean emi = emiSearchBox != null && present("dev.emi.emi.screen.EmiScreenManager");
        if (emi) {
            mixins.add("emi.EmiSidebarMixin");
            mixins.add(emiSearchBox);
            found.add("emi");
        }
        if (!emi && present("mezz.jei.gui.overlay.IngredientListOverlay")) {
            mixins.add("jei.JeiControllerMixin");
            mixins.add("jei.JeiOverlayMixin");
            found.add("jei");
        }
        if (present("me.shedaniel.rei.impl.client.gui.ScreenOverlayImpl")) {
            mixins.add("rei.ReiConfigMixin");
            mixins.add("rei.ReiOverlayMixin");
            found.add("rei");
        }
        viewers = String.join(",", found);
        LOG.info(found.isEmpty() ? "No recipe viewer (JEI, REI, EMI) found: Distraction Free Recipes does nothing"
            : "Distraction Free Recipes hooks into: " + viewers);
        return mixins;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
