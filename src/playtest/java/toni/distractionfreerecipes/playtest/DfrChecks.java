package toni.distractionfreerecipes.playtest;

import java.util.Locale;
import toni.distractionfreerecipes.DfrConfig;
import toni.distractionfreerecipes.RecipePanel;
import toni.distractionfreerecipes.mixin.DfrMixinPlugin;

/**
 * Checks for the playtest scripts (dev/playtest/client/viewer.txt): which viewer is hooked, what the panel shows, the
 * viewer's own idea of whether its list is shown, typing into its search field and clicking the toggle button.
 */
public final class DfrChecks {
    private DfrChecks() {
    }

    private static Class<?> compat(String viewer) throws ClassNotFoundException {
        String name = switch (viewer) {
            case "jei" -> "toni.distractionfreerecipes.compat.jei.JeiCompat";
            case "rei" -> "toni.distractionfreerecipes.compat.rei.ReiCompat";
            default -> "toni.distractionfreerecipes.compat.EmiCompat";
        };
        return Class.forName(name);
    }

    public static void register() {
        // java dfr_viewer <jei|rei|emi|any|none>: the viewer whose overlay reported in last (none: no hook ran)
        ol1v3.comparator.api.Checks.registerWithArgument("dfr_viewer", arg -> ol1v3.comparator.api.Checks.result(
            RecipePanel.fresh() ? arg.trim().equals("any") || arg.trim().equals(RecipePanel.viewer()) : arg.trim().equals("none"),
            "drawing for " + (RecipePanel.fresh() ? RecipePanel.viewer() : "none") + ", hooked: [" + DfrMixinPlugin.viewers + "]"));
        // java dfr_state <none|hint|hide_button>: what is drawn in place of the list right now
        ol1v3.comparator.api.Checks.registerWithArgument("dfr_state", arg -> ol1v3.comparator.api.Checks.result(
            RecipePanel.state().name().equalsIgnoreCase(arg.trim()), "state " + RecipePanel.state().name().toLowerCase(Locale.ROOT)));
        // java dfr_list <shown|hidden>: asks the viewer itself
        ol1v3.comparator.api.Checks.registerWithArgument("dfr_list", arg -> {
            try {
                boolean shown = (Boolean) compat(RecipePanel.viewer()).getMethod("listShown").invoke(null);
                return ol1v3.comparator.api.Checks.result(shown == arg.trim().equals("shown"), RecipePanel.viewer() + " list " + (shown ? "shown" : "hidden"));
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                return ol1v3.comparator.api.Checks.result(false, "could not ask " + RecipePanel.viewer() + ": " + e);
            }
        });
        // java dfr_search <text|->: types into the viewer's search field (- clears it)
        ol1v3.comparator.api.Checks.registerWithArgument("dfr_search", arg -> {
            String text = arg.trim().equals("-") ? "" : arg.trim();
            try {
                compat(RecipePanel.viewer()).getMethod("setSearch", String.class).invoke(null, text);
                return ol1v3.comparator.api.Checks.result(true, RecipePanel.viewer() + " search '" + text + "'");
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                return ol1v3.comparator.api.Checks.result(false, "could not search in " + RecipePanel.viewer() + ": " + e);
            }
        });
        // java dfr_click: clicks the middle of the toggle button that is on screen
        ol1v3.comparator.api.Checks.register("dfr_click", () -> {
            int[] b = RecipePanel.buttonBounds();
            boolean before = DfrConfig.enabled;
            boolean hit = b != null && RecipePanel.clickAt(b[0] + b[2] / 2, b[1] + b[3] / 2);
            return ol1v3.comparator.api.Checks.result(hit && DfrConfig.enabled != before, hit ? "enabled is now " + DfrConfig.enabled : "no button on screen");
        });
        // java dfr_reset: back to the default (hiding on), whatever an earlier run left in the config file
        ol1v3.comparator.api.Checks.register("dfr_reset", () -> {
            DfrConfig.enabled = true;
            DfrConfig.showText = true;
            DfrConfig.showToggleButton = true;
            DfrConfig.save();
            return ol1v3.comparator.api.Checks.result(true, "enabled");
        });
        // java dfr_enabled <yes|no>
        ol1v3.comparator.api.Checks.registerWithArgument("dfr_enabled", arg -> ol1v3.comparator.api.Checks.result(
            DfrConfig.enabled == arg.trim().equals("yes"), "enabled " + DfrConfig.enabled));
    }
}
