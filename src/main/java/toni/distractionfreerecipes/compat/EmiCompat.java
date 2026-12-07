package toni.distractionfreerecipes.compat;

/** EMI, for the playtests (the hooks themselves are in mixin/emi). Only loaded with EMI installed. */
public final class EmiCompat {
    private EmiCompat() {
    }

    public static void setSearch(String text) {
        //? if <26.1 {
        /*dev.emi.emi.screen.EmiScreenManager.search.setValue(text);
        *///?}
    }

    public static boolean listShown() {
        //? if <26.1 {
        /*var search = dev.emi.emi.screen.EmiScreenManager.search;
        return !toni.distractionfreerecipes.RecipePanel.hides(search == null || search.getValue().isEmpty());
        *///?} else {
        return false;
        //?}
    }
}
