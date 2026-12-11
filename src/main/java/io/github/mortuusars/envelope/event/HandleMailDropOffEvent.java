package io.github.mortuusars.envelope.event;

import io.github.mortuusars.envelope.world.mail.dropoff.MailDropOffContext;
import io.github.mortuusars.envelope.world.mail.dropoff.MailDropOffResult;
import net.minecraftforge.eventbus.api.Event;

import java.util.Objects;

public final class HandleMailDropOffEvent extends Event {
    private final MailDropOffContext context;
    private MailDropOffResult dropOffResult = MailDropOffResult.PASS;

    public HandleMailDropOffEvent(MailDropOffContext context) {
        this.context = Objects.requireNonNull(context);
    }

    public MailDropOffContext getContext() {
        return context;
    }

    public MailDropOffResult getDropOffResult() {
        return dropOffResult;
    }

    public void setDropOffResult(MailDropOffResult result) {
        dropOffResult = Objects.requireNonNull(result);
    }
}
