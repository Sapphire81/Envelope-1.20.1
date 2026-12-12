package io.github.mortuusars.envelope.world.mail.address;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.world.mail.address.type.BlockAddress;
import io.github.mortuusars.envelope.world.mail.address.type.PlayerAddress;
import io.github.mortuusars.envelope.world.mail.address.type.ServiceAddress;

import java.util.*;
import java.util.stream.Stream;

public class AllAddresses {
    public static final Codec<AllAddresses> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockAddress.CODEC.codec().listOf().xmap(Set::copyOf, List::copyOf).fieldOf("blocks").forGetter(AllAddresses::blocks),
            PlayerAddress.CODEC.codec().listOf().xmap(Set::copyOf, List::copyOf).fieldOf("players").forGetter(AllAddresses::players),
            ServiceAddress.DEFINITION_CODEC.listOf().xmap(Set::copyOf, List::copyOf).fieldOf("services").forGetter(AllAddresses::services)
    ).apply(instance, AllAddresses::new));

    public static final AllAddresses EMPTY = new AllAddresses(Collections.emptySet(), Collections.emptySet(), Collections.emptySet());

    private final Set<BlockAddress> blocks;
    private final Set<PlayerAddress> players;
    private final Set<ServiceAddress> services;

    public AllAddresses(Set<BlockAddress> blocks, Set<PlayerAddress> players, Set<ServiceAddress> services) {
        this.blocks = blocks;
        this.players = players;
        this.services = services;
    }

    public static AllAddresses blocks(Set<BlockAddress> addresses) {
        return new AllAddresses(addresses, Collections.emptySet(), Collections.emptySet());
    }

    public static AllAddresses players(Set<PlayerAddress> addresses) {
        return new AllAddresses(Collections.emptySet(), addresses, Collections.emptySet());
    }

    public static AllAddresses services(Set<ServiceAddress> addresses) {
        return new AllAddresses(Collections.emptySet(), Collections.emptySet(), addresses);
    }

    // --

    public Stream<Address> stream() {
        return Stream.of(blocks, players, services).flatMap(Set::stream);
    }

    public Set<BlockAddress> blocks() {
        return blocks;
    }

    public Set<PlayerAddress> players() {
        return players;
    }

    public Set<ServiceAddress> services() {
        return services;
    }

    // --

    public Optional<Address> byName(String name) {
        return stream()
              .filter(address -> address.matches(name))
              .findFirst();
    }

    public boolean isKnown(String name) {
        return byName(name).isPresent();
    }

    public boolean isKnown(Address address) {
        return stream().anyMatch(a -> a.equals(address));
    }

    public boolean isKnownOfType(Address address, Address.Type type) {
        if (type == Address.Type.CUSTOM || type == Address.Type.UNKNOWN) {
            return false;
        }
        return stream()
              .filter(a -> a.getType() == type)
              .anyMatch(a -> a.equals(address));
    }

    // --

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (AllAddresses) obj;
        return Objects.equals(this.blocks, that.blocks) &&
              Objects.equals(this.players, that.players) &&
              Objects.equals(this.services, that.services);
    }

    @Override
    public int hashCode() {
        return Objects.hash(blocks, players, services);
    }

    @Override
    public String toString() {
        return "AllAddresses[" +
              "blocks=" + blocks + ", " +
              "players=" + players + ", " +
              "entities=" + services + ']';
    }
}
