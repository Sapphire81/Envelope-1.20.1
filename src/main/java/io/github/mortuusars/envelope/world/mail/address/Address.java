package io.github.mortuusars.envelope.world.mail.address;

import com.mojang.serialization.*;
import io.github.mortuusars.envelope.world.mail.MailService;
import io.github.mortuusars.envelope.world.mail.address.type.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.function.IntFunction;
import java.util.function.Supplier;

public interface Address {
    Codec<Address> CODEC = Type.CODEC.dispatch(Address::getType, type -> type.getCodec().codec());

    UnknownAddress UNKNOWN = UnknownAddress.INSTANCE;

    Type getType();

    String getString();

    MutableComponent getComponent();

    default boolean matches(String name) {
        return getString().equalsIgnoreCase(name);
    }

    default AddressFormatter format() {
        return AddressFormatter.of(this);
    }

    default boolean isMailService() {
        return this instanceof ServiceAddress serviceAddress && serviceAddress.getDefinitionHolder().is(ServiceAddress.MAIL_SERVICE);
    }

    default boolean isUnknown() {
        return this instanceof UnknownAddress;
    }

    // --

    /**
     * Returns an endpoint from a given address. Registered block address, default address of a player, etc. Or unknown if missing.
     * @return Endpoint address or Unknown address.
     */
    default Address resolve(MailService service) {
        if (this instanceof BlockAddress address) {
            return service.getKnownAddresses().isKnown(address) ? address : UNKNOWN;
        }
        if (this instanceof PlayerAddress address) {
            return service.getPlayerDefaultAddress(address).map(Address.class::cast).orElse(UNKNOWN);
        }
        return this;
    }

    // --

    enum Type implements StringRepresentable {
        BLOCK("block", () -> BlockAddress.CODEC),
        PLAYER("player", () -> PlayerAddress.CODEC),
        SERVICE("service", () -> ServiceAddress.CODEC),
        CUSTOM("custom", () -> CustomAddress.CODEC),
        UNKNOWN("unknown", () -> MapCodec.unit(() -> UnknownAddress.INSTANCE));

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);
        public static final IntFunction<Type> BY_ID = ByIdMap.continuous(Type::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

        private final String name;
        private final Supplier<MapCodec<? extends Address>> codec;

        Type(String name, Supplier<MapCodec<? extends Address>> codec) {
            this.name = name;
            this.codec = codec;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }

        public MapCodec<? extends Address> getCodec() {
            return codec.get();
        }

        public MutableComponent translate() {
            return Component.translatable("address_type.envelope." + getSerializedName());
        }
    }
}
