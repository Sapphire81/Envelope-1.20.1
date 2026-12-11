package io.github.mortuusars.envelope.world.item.crafting.mail;

import io.github.mortuusars.envelope.world.mail.address.type.ServiceAddress;
import net.minecraft.resources.ResourceLocation;

public abstract class CustomMailRecipe implements MailRecipe {
    private ResourceLocation id;

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public void setId(ResourceLocation id) {
        this.id = id;
    }

    private final ServiceAddress address;

    public CustomMailRecipe(ServiceAddress address) {
        this.address = address;
    }

    @Override
    public ServiceAddress getAddress() {
        return address;
    }
}
