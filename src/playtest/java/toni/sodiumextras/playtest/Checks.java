package toni.sodiumextras.playtest;

import toni.sodiumextras.*;

import ol1v3.comparator.api.CheckSet;

/** Sodium Extras's playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        ExtrasChecks.register();
    }
}
