package io.github.mortuusars.envelope.world.mail.address.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.world.mail.address.Address;
import io.github.mortuusars.envelope.world.mail.address.BlockAddressValidation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public final class BlockAddress implements Address {
    public static final Codec<String> ID_CODEC = Codec.STRING.comapFlatMap(id -> BlockAddressValidation.validateId(id.trim()), String::trim);

    public static final Codec<BlockAddress> STRING_CODEC = ID_CODEC.xmap(BlockAddress::new, BlockAddress::getString);

    public static final MapCodec<BlockAddress> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
          ID_CODEC.fieldOf("id").forGetter(BlockAddress::getString)
    ).apply(i, BlockAddress::new));

    public static final int MAX_LENGTH = 40;

    private final String id;

    public BlockAddress(String id) {
        this.id = BlockAddressValidation.throwIfInvalid(id);
    }

    @Override
    public Type getType() {
        return Type.BLOCK;
    }

    public String getString() {
        return id;
    }

    public MutableComponent getComponent() {
        return Component.literal(id);
    }

    // --

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        BlockAddress that = (BlockAddress) o;
        return matches(that.getString());
    }

    @Override
    public int hashCode() {
        return ("b" + id.toLowerCase(Locale.ROOT)).hashCode();
    }

    @Override
    public @NotNull String toString() {
        return "Block[" + id + "]";
    }
}
