package io.github.mortuusars.envelope.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class GameTimeText {
    private GameTimeText() {
    }

    public static MutableComponent format(long ticks, boolean largestOnly) {
        long seconds = Math.max(0, ticks) / 20;
        long[] unitLengths = {86400, 3600, 60, 1};
        String[] units = {"d", "h", "m", "s"};
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < unitLengths.length; i++) {
            long amount = seconds / unitLengths[i];
            seconds %= unitLengths[i];
            if (amount > 0) {
                if (!text.isEmpty()) text.append(' ');
                text.append(amount).append(units[i]);
                if (largestOnly) break;
            }
        }
        return Component.literal(text.isEmpty() ? "0s" : text.toString());
    }
}
