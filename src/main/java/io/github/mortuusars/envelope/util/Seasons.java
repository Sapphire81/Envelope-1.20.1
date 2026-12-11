package io.github.mortuusars.envelope.util;

import java.time.LocalDate;
import java.time.Month;

public final class Seasons {
    private Seasons() {
    }

    public static boolean isHalloween() {
        LocalDate today = LocalDate.now();
        return today.getMonth() == Month.OCTOBER && today.getDayOfMonth() == 31;
    }
}
