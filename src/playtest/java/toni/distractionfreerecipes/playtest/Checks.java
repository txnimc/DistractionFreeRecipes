package toni.distractionfreerecipes.playtest;

import toni.distractionfreerecipes.*;

import ol1v3.comparator.api.CheckSet;

/** Distraction Free Recipes's playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        DfrChecks.register();
    }
}
