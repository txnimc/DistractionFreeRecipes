package toni.distractionfreerecipes.compat.rei;

import java.util.Optional;
import me.shedaniel.rei.api.client.REIRuntime;
import me.shedaniel.rei.api.client.gui.widgets.TextField;
import me.shedaniel.rei.api.client.overlay.ScreenOverlay;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import toni.distractionfreerecipes.DistractionFreeRecipes;
import toni.distractionfreerecipes.RecipePanel;

/**
 * REI: its own "hide entry panel if idle" switch does the hiding (mixin/rei forces it on), this draws the hint in the
 * entry list's area. Only loaded from the REI mixins. Failures are caught, as for JEI.
 */
public final class ReiCompat {
    private static boolean broken;

    private ReiCompat() {
    }

    public static boolean searchEmpty() {
        TextField field = REIRuntime.getInstance().getSearchTextField();
        return field == null || field.getText().isEmpty();
    }

    /** After REI drew its overlay's widgets. */
    public static void draw(GuiGraphicsExtractor graphics) {
        if (broken) return;
        try {
            Optional<ScreenOverlay> overlay = REIRuntime.getInstance().getOverlay();
            if (overlay.isEmpty()) return;
            // the list's bounds are a cloth-math Rectangle (public int fields), a library this mod does not compile against
            Object list = overlay.get().getEntryList();
            Object bounds = list.getClass().getMethod("getBounds").invoke(list);
            Class<?> rect = bounds.getClass();
            RecipePanel.draw("rei", graphics, rect.getField("x").getInt(bounds), rect.getField("y").getInt(bounds),
                rect.getField("width").getInt(bounds), rect.getField("height").getInt(bounds), searchEmpty(), ReiCompat::reload);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            broken = true;
            DistractionFreeRecipes.LOG.warn("This REI version changed what Distraction Free Recipes hooks into; its hint and button are off", e);
        }
    }

    public static void setSearch(String text) {
        REIRuntime.getInstance().getSearchTextField().setText(text);
    }

    /** For the playtests: REI's entry list holds entries (it is empty while REI hides the panel). */
    public static boolean listShown() {
        return REIRuntime.getInstance().getOverlay().map(overlay -> {
            Object list = overlay.getEntryList();
            try {
                // EntryListWidget.isEmpty(): not in REI's API
                return !(boolean) list.getClass().getMethod("isEmpty").invoke(list);
            } catch (ReflectiveOperationException e) {
                return overlay.getEntryList().getEntries().findAny().isPresent();
            }
        }).orElse(false);
    }

    private static void reload() {
        REIRuntime.getInstance().getOverlay().ifPresent(overlay -> {
            overlay.queueReloadOverlay();
            overlay.queueReloadSearch();
        });
    }
}
