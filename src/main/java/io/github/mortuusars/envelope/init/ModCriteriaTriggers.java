package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.advancements.critereon.BreakPaperBoxWhenFallingTrigger;
import io.github.mortuusars.envelope.advancements.critereon.MailDeliveredTrigger;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.PlayerTrigger;

public final class ModCriteriaTriggers {
    public static final MailDeliveredTrigger MAIL_DELIVERED = new MailDeliveredTrigger();
    public static final BreakPaperBoxWhenFallingTrigger BREAK_PAPER_BOX_WHEN_FALLING_TRIGGER = new BreakPaperBoxWhenFallingTrigger();
    public static final PlayerTrigger DELIVER_WITH_PIGEON_AND_BAT = new PlayerTrigger(Envelope.resource("deliver_with_pigeon_and_bat"));
    public static final PlayerTrigger SMOKE_PIGEONHOLE = new PlayerTrigger(Envelope.resource("smoke_pigeonhole"));
    public static final PlayerTrigger SCOOP_DIAMOND = new PlayerTrigger(Envelope.resource("scoop_diamond"));
    public static final PlayerTrigger SPAWN_ARCHIMEDES = new PlayerTrigger(Envelope.resource("spawn_archimedes"));

    private ModCriteriaTriggers() {
    }

    public static void register() {
        CriteriaTriggers.register(MAIL_DELIVERED);
        CriteriaTriggers.register(BREAK_PAPER_BOX_WHEN_FALLING_TRIGGER);
        CriteriaTriggers.register(DELIVER_WITH_PIGEON_AND_BAT);
        CriteriaTriggers.register(SMOKE_PIGEONHOLE);
        CriteriaTriggers.register(SCOOP_DIAMOND);
        CriteriaTriggers.register(SPAWN_ARCHIMEDES);
    }
}
