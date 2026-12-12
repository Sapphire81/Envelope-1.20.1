package io.github.mortuusars.envelope.integration;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.LoadingModList;

public class Mods {
    public static final Mod SABLE = new Mod("sable");
    public static final Mod EVERY_COMPAT = new Mod("everycomp");

    public record Mod(String id) {
        public boolean isLoaded() {
            return ModList.get() != null && ModList.get().isLoaded(id);
        }

        public boolean isLoading() {
            return LoadingModList.get() != null && LoadingModList.get().getModFileById(id) != null;
        }
    }
}