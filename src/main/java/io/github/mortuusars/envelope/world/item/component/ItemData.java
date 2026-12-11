package io.github.mortuusars.envelope.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.item.component.mail.DeliveryInfo;
import io.github.mortuusars.envelope.world.item.component.seal.Seal;
import io.github.mortuusars.envelope.world.item.component.seal.SealMaterial;
import io.github.mortuusars.envelope.world.item.component.seal.SealSymbol;
import io.github.mortuusars.envelope.world.mail.address.Address;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

public final class ItemData {
    public static final Key<Address> ADDRESS_TAG_ADDRESS = new Key<>("address_tag_address", Address.CODEC);
    public static final Key<Address> MAIL_ADDRESS_TAG = new Key<>("mail_address_tag", Address.CODEC);
    public static final Key<PaybackRequest> MAIL_PAYBACK_TAG = new Key<>("mail_payback_tag", PaybackRequest.CODEC);
    public static final Key<DeliveryInfo> MAIL_DELIVERY_INFO = new Key<>("mail_delivery_info", DeliveryInfo.CODEC);
    public static final Key<LetterAndQuillContent> LETTER_AND_QUILL_CONTENT = new Key<>("letter_and_quill_content", LetterAndQuillContent.CODEC);
    public static final Key<LetterContent> LETTER_CONTENT = new Key<>("letter_content", LetterContent.CODEC);
    public static final Key<ServiceLetterMeaning> SERVICE_LETTER_MEANING = new Key<>("service_letter_meaning", ServiceLetterMeaning.CODEC);
    public static final Key<PackageContents> PACKAGE_CONTENTS = new Key<>("package_contents", PackageContents.CODEC);
    public static final Key<Integer> PACKAGE_EXPERIENCE = new Key<>("package_experience", Codec.INT);
    public static final Key<PackageLoot> CONTAINER_LOOT = new Key<>("container_loot", PackageLoot.CODEC);
    public static final Key<Seal> SEAL = new Key<>("seal", Seal.CODEC);
    public static final Key<EitherHolder<SealMaterial>> SEAL_STAMP_MATERIAL = new Key<>("seal_stamp_material",
            EitherHolder.codec(Envelope.Registries.SEAL_MATERIAL, SealMaterial.DIRECT_CODEC));
    public static final Key<EitherHolder<SealSymbol>> SEAL_STAMP_DIE = new Key<>("seal_stamp_die",
            EitherHolder.codec(Envelope.Registries.SEAL_SYMBOL, SealSymbol.DIRECT_CODEC));
    public static final Key<PaybackRequest> PAYBACK_TAG_CONTENTS = new Key<>("payback_tag_contents", PaybackRequest.CODEC);
    public static final Key<PaybackSubject> PAYBACK_SUBJECT = new Key<>("payback_subject", PaybackSubject.CODEC);
    public static final Key<Unit> OPEN = new Key<>("open", Codec.unit(Unit.INSTANCE));

    private ItemData() {
    }

    public static DynamicOps<Tag> ops() {
        return RegistryOps.create(NbtOps.INSTANCE, registryAccess());
    }

    public static RegistryAccess registryAccess() {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.registryAccess();
        }
        return FMLEnvironment.dist == Dist.CLIENT ? Client.registryAccess() : RegistryAccess.EMPTY;
    }

    private static class Client {
        private static RegistryAccess registryAccess() {
            var connection = net.minecraft.client.Minecraft.getInstance().getConnection();
            return connection == null ? RegistryAccess.EMPTY : connection.registryAccess();
        }
    }

    public static ItemStack copyAs(ItemStack source, net.minecraft.world.level.ItemLike item) {
        ItemStack result = new ItemStack(item, source.getCount());
        if (source.hasTag()) {
            result.setTag(source.getTag().copy());
        }
        return result;
    }

    public record Key<T>(String name, Codec<T> codec) {
        public boolean has(ItemStack stack) {
            CompoundTag tag = stack.getTag();
            return tag != null && tag.contains(name);
        }

        public @Nullable T get(ItemStack stack) {
            return has(stack) ? codec.parse(ops(), stack.getTag().get(name)).result().orElse(null) : null;
        }

        public T getOrDefault(ItemStack stack, T defaultValue) {
            T value = get(stack);
            return value != null ? value : defaultValue;
        }

        public void set(ItemStack stack, @Nullable T value) {
            if (value == null) {
                remove(stack);
                return;
            }
            Tag encoded = codec.encodeStart(ops(), value).getOrThrow(false, error -> {
                throw new IllegalArgumentException(name + ": " + error);
            });
            stack.getOrCreateTag().put(name, encoded);
        }

        public @Nullable T remove(ItemStack stack) {
            T value = get(stack);
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(name);
                if (tag.isEmpty()) {
                    stack.setTag(null);
                }
            }
            return value;
        }
    }
}
