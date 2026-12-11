package io.github.mortuusars.envelope.advancements.critereon;

import com.google.gson.JsonObject;
import io.github.mortuusars.envelope.Envelope;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class BreakPaperBoxWhenFallingTrigger extends SimpleCriterionTrigger<BreakPaperBoxWhenFallingTrigger.TriggerInstance> {
    private static final ResourceLocation ID = Envelope.resource("break_paper_box_when_falling");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected TriggerInstance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new TriggerInstance(player, MinMaxBounds.Doubles.fromJson(json.get("distance")));
    }

    public void trigger(ServerPlayer player, double distance) {
        trigger(player, instance -> instance.distance.matches(distance));
    }

    public static final class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MinMaxBounds.Doubles distance;

        public TriggerInstance(ContextAwarePredicate player, MinMaxBounds.Doubles distance) {
            super(ID, player);
            this.distance = distance;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            json.add("distance", distance.serializeToJson());
            return json;
        }
    }
}
