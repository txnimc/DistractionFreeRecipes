package toni.distractionfreerecipes.compat.jei;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.overlay.ingredients.IIngredientGridView;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import toni.distractionfreerecipes.DistractionFreeRecipes;
import toni.distractionfreerecipes.RecipePanel;

/**
 * JEI: its own "hide ingredients when not searching" switch does the hiding (mixin/jei forces it on), this draws the
 * hint in the list's area. Only loaded from the JEI plugin and the JEI mixins, so only with JEI installed. Whatever
 * reaches into JEI's internals is caught: after a JEI update that moves them the hint goes away, the game goes on.
 */
public final class JeiCompat {
    static volatile IJeiRuntime runtime;
    private static Field contents;
    private static Method searchDisplayed;
    private static boolean broken;

    private JeiCompat() {
    }

    public static IJeiRuntime runtime() {
        return runtime;
    }

    public static boolean searchEmpty() {
        IJeiRuntime jei = runtime;
        return jei == null || jei.getIngredientFilter().getFilterText().isBlank();
    }

    /** For JEI's "is the list hidden while not searching?": true while this mod hides it. */
    public static boolean hidden() {
        try {
            return runtime != null && RecipePanel.hides(searchEmpty());
        } catch (RuntimeException | LinkageError e) {
            fail(e);
            return false;
        }
    }

    /** After JEI drew its ingredient list overlay. */
    public static void draw(Object overlay, GuiGraphicsExtractor graphics) {
        if (broken || runtime == null) return;
        try {
            if (contents == null) {
                contents = overlay.getClass().getDeclaredField("contents");
                contents.setAccessible(true);
                searchDisplayed = overlay.getClass().getDeclaredMethod("isSearchDisplayed");
                searchDisplayed.setAccessible(true);
            }
            if (!(Boolean) searchDisplayed.invoke(overlay)) return;
            ImmutableRect2i area = ((IIngredientGridView) contents.get(overlay)).getBackgroundArea();
            RecipePanel.draw("jei", graphics, area.getX(), area.getY(), area.getWidth(), area.getHeight(), searchEmpty(), null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            fail(e);
        }
    }

    public static void setSearch(String text) {
        runtime.getIngredientFilter().setFilterText(text);
    }

    public static boolean listShown() {
        return runtime != null && runtime.getIngredientListOverlay().isListDisplayed();
    }

    private static void fail(Throwable e) {
        if (broken) return;
        broken = true;
        DistractionFreeRecipes.LOG.warn("This JEI version changed what Distraction Free Recipes hooks into; its hint and button are off", e);
    }
}
