package io.github.mortuusars.envelope.advancements.critereon;

import com.google.gson.JsonObject;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.advancements.predicate.DeliveryPredicate;
import io.github.mortuusars.envelope.world.mail.delivery.Delivery;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class MailDeliveredTrigger extends SimpleCriterionTrigger<MailDeliveredTrigger.TriggerInstance> {
    private static final ResourceLocation ID = Envelope.resource("mail_delivered");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected TriggerInstance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new TriggerInstance(player, DeliveryPredicate.fromJson(json.get("delivery")));
    }

    public void trigger(ServerPlayer player, Delivery delivery) {
        trigger(player, instance -> instance.delivery.matches(player.serverLevel(), delivery));
    }

    public static final class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final DeliveryPredicate delivery;

        public TriggerInstance(ContextAwarePredicate player, DeliveryPredicate delivery) {
            super(ID, player);
            this.delivery = delivery;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            json.add("delivery", delivery.serialize());
            return json;
        }
    }
}
