package toni.distractionfreerecipes;

import org.apache.logging.log4j.LogManager;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;
import toni.lib.utils.PlatformUtils;

import java.util.List;
import java.util.Set;

public class MixinPlugin implements IMixinConfigPlugin {
    #if AFTER_21_1
    private Boolean modernJei;

    // The 1.21.1 JEI mixins target the overlay layout introduced in JEI 19.40; skip them on older JEI.
    private boolean isModernJei() {
        if (modernJei == null) {
            try {
                MixinService.getService().getBytecodeProvider().getClassNode("mezz.jei.gui.overlay.ingredients.IIngredientListOverlayContents");
                modernJei = true;
            } catch (Exception e) {
                modernJei = false;
                LogManager.getLogger("DistractionFreeRecipes").warn("JEI is older than 19.40; Distraction Free Recipes' JEI support is disabled. Update JEI to use it.");
            }
        }
        return modernJei;
    }
    #endif

    @Override
    public void onLoad(String mixinPackage) {

    }

    @Override
    public String getRefMapperConfig() {
        return "";
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.contains("EMI") && !PlatformUtils.isModLoaded("emi"))
            return false;

        if (mixinClassName.contains("REI") && !PlatformUtils.isModLoaded("roughlyenoughitems"))
            return false;

        if (mixinClassName.contains("JEI") && (!PlatformUtils.isModLoaded("jei") || PlatformUtils.isModLoaded("emi")))
            return false;

        #if AFTER_21_1
        if (mixinClassName.contains("JEI") && !isModernJei())
            return false;
        #endif

        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

    }

    @Override
    public List<String> getMixins() {
        return List.of();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }
}
