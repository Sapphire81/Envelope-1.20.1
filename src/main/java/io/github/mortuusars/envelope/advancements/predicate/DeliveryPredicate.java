package io.github.mortuusars.envelope.advancements.predicate;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.mortuusars.envelope.world.mail.delivery.Delivery;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.GsonHelper;

public record DeliveryPredicate(ItemPredicate mail, MinMaxBounds.Ints distance,
                                ItemPackagePredicate packageContents, boolean occludingBlock) {
    public static DeliveryPredicate fromJson(JsonElement json) {
        JsonObject object = json == null || json.isJsonNull() ? new JsonObject() : GsonHelper.convertToJsonObject(json, "delivery");
        JsonElement mail = object.get("mail");
        JsonObject predicates = mail != null && mail.isJsonObject()
                && mail.getAsJsonObject().has("predicates") ? mail.getAsJsonObject().getAsJsonObject("predicates") : new JsonObject();
        return new DeliveryPredicate(ItemPredicate.fromJson(mail), MinMaxBounds.Ints.fromJson(object.get("distance")),
                ItemPackagePredicate.fromJson(predicates.get("envelope:package_contents")),
                predicates.has("envelope:occluding_block"));
    }

    public JsonObject serialize() {
        JsonObject json = new JsonObject();
        JsonElement plainMail = mail.serializeToJson();
        if (packageContents != null || occludingBlock) {
            JsonObject mailJson = plainMail.isJsonObject() ? plainMail.getAsJsonObject() : new JsonObject();
            JsonObject predicates = new JsonObject();
            if (packageContents != null) predicates.add("envelope:package_contents", packageContents.serialize());
            if (occludingBlock) predicates.add("envelope:occluding_block", new JsonObject());
            mailJson.add("predicates", predicates);
            plainMail = mailJson;
        }
        json.add("mail", plainMail);
        json.add("distance", distance.serializeToJson());
        return json;
    }

    public boolean matches(ServerLevel level, Delivery delivery) {
        var stack = delivery.getMail();
        return mail.matches(stack) && distance.matches(delivery.getRoute().getDistance(level))
                && (packageContents == null || packageContents.test(stack))
                && (!occludingBlock || ItemOccludingBlockPredicate.INSTANCE.test(stack));
    }
}
