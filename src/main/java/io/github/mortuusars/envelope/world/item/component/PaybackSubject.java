package io.github.mortuusars.envelope.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.world.mail.address.Address;
import net.minecraft.world.item.ItemStack;

public record PaybackSubject(Id id, ItemStack mail, Address returnAddress, long expiresAt) {
    public static final Codec<PaybackSubject> CODEC = RecordCodecBuilder.create(i -> i.group(
          Id.CODEC.fieldOf("id").forGetter(PaybackSubject::id),
          ItemStack.CODEC.fieldOf("mail").forGetter(PaybackSubject::mail),
          Address.CODEC.fieldOf("return_address").forGetter(PaybackSubject::returnAddress),
          Codec.LONG.fieldOf("expires_at").forGetter(PaybackSubject::expiresAt)
    ).apply(i, PaybackSubject::new));

    public PaybackRequest getRequest() {
        return ItemData.MAIL_PAYBACK_TAG.getOrDefault(mail, PaybackRequest.createDefault());
    }
}
