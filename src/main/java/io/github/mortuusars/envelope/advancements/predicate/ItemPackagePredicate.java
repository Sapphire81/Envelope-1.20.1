package io.github.mortuusars.envelope.advancements.predicate;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

public record ItemPackagePredicate(List<ItemPredicate> contains, List<Count> count, MinMaxBounds.Ints size)
        implements Predicate<ItemStack> {
    public record Count(ItemPredicate test, MinMaxBounds.Ints count) {
        private static Count fromJson(JsonElement json) {
            JsonObject object = GsonHelper.convertToJsonObject(json, "count");
            return new Count(ItemPredicate.fromJson(object.get("test")), MinMaxBounds.Ints.fromJson(object.get("count")));
        }

        private JsonObject serialize() {
            JsonObject json = new JsonObject();
            json.add("test", test.serializeToJson());
            json.add("count", count.serializeToJson());
            return json;
        }
    }

    public static @Nullable ItemPackagePredicate fromJson(@Nullable JsonElement json) {
        if (json == null || json.isJsonNull()) return null;
        JsonObject container = GsonHelper.convertToJsonObject(json, "package_contents");
        JsonObject items = GsonHelper.getAsJsonObject(container, "items", new JsonObject());
        List<ItemPredicate> contains = Arrays.asList(ItemPredicate.fromJsonArray(items.get("contains")));
        JsonArray count = GsonHelper.getAsJsonArray(items, "count", new JsonArray());
        var counts = java.util.stream.StreamSupport.stream(count.spliterator(), false).map(Count::fromJson).toList();
        return new ItemPackagePredicate(contains, counts, MinMaxBounds.Ints.fromJson(items.get("size")));
    }

    public JsonObject serialize() {
        JsonObject json = new JsonObject();
        JsonObject items = new JsonObject();
        JsonArray required = new JsonArray();
        contains.forEach(item -> required.add(item.serializeToJson()));
        if (!required.isEmpty()) items.add("contains", required);
        JsonArray amounts = new JsonArray();
        count.forEach(amount -> amounts.add(amount.serialize()));
        if (!amounts.isEmpty()) items.add("count", amounts);
        items.add("size", size.serializeToJson());
        json.add("items", items);
        return json;
    }

    @Override
    public boolean test(ItemStack stack) {
        var contents = ItemData.PACKAGE_CONTENTS.get(stack);
        if (contents == null) return false;
        List<ItemStack> items = contents.getItems().stream().filter(item -> !item.isEmpty()).toList();
        if (!size.matches(items.size())) return false;
        if (!contains.stream().allMatch(test -> items.stream().anyMatch(test::matches))) return false;
        return count.stream().allMatch(check ->
                check.count.matches((int) items.stream().filter(check.test::matches).count()));
    }
}
