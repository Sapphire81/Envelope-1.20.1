package io.github.mortuusars.envelope.world.mail.service;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.util.EnvelopeSymbols;
import io.github.mortuusars.envelope.world.mail.address.AddressLocation;
import io.github.mortuusars.envelope.world.mail.address.type.ServiceAddress;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.ExtraCodecs;

public record ServiceAddressDefinition(Component name, String icon, AddressLocation location) {
    public static final Codec<ServiceAddressDefinition> DIRECT_CODEC = RecordCodecBuilder.create(i -> i.group(
          ExtraCodecs.COMPONENT.fieldOf("name").forGetter(ServiceAddressDefinition::name),
          Codec.STRING.optionalFieldOf("icon", EnvelopeSymbols.ADDRESS_SERVICE).forGetter(ServiceAddressDefinition::icon),
          AddressLocation.CODEC.fieldOf("location").forGetter(ServiceAddressDefinition::location)
    ).apply(i, ServiceAddressDefinition::new));

    public static final Codec<Holder<ServiceAddressDefinition>> CODEC =
          RegistryFileCodec.create(Envelope.Registries.SERVICE_ADDRESS_DEFINITION, DIRECT_CODEC);

    // --

    public static void bootstrap(BootstapContext<ServiceAddressDefinition> context) {
        context.register(ServiceAddress.MAIL_SERVICE, new ServiceAddressDefinition(
              Component.translatable("address.envelope.mail_service"),
              EnvelopeSymbols.ADDRESS_MAIL_SERVICE,
              new AddressLocation.Relative(0)));
        context.register(ServiceAddress.AUTOMATED_SUPPLY_SERVICE, new ServiceAddressDefinition(
              Component.translatable("address.envelope.automated_supply_service"),
              EnvelopeSymbols.ADDRESS_SERVICE,
              new AddressLocation.Relative(1000)));
        context.register(ServiceAddress.CLOUD_DEPOSITORY, new ServiceAddressDefinition(
              Component.translatable("address.envelope.cloud_depository"),
              EnvelopeSymbols.ADDRESS_CLOUD_DEPOSITORY,
              new AddressLocation.Relative(0)));
        context.register(ServiceAddress.EQUINE_ASSURANCE_BUREAU, new ServiceAddressDefinition(
              Component.translatable("address.envelope.equine_assurance_bureau"),
              EnvelopeSymbols.ADDRESS_SERVICE,
              new AddressLocation.Relative(2000)));
    }
}
