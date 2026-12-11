package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.inventory.*;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenuTypes {
    private static final DeferredRegister<MenuType<?>> REGISTER =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Envelope.ID);

    public static final RegistryObject<MenuType<MailboxMenu>> MAILBOX =
          REGISTER.register("mailbox", () -> IForgeMenuType.create(MailboxMenu::fromNetwork));

    public static final RegistryObject<MenuType<PackingMenu>> PACKING =
          REGISTER.register("packing", () -> IForgeMenuType.create(PackingMenu::fromNetwork));
    public static final RegistryObject<MenuType<PackageMenu>> PACKAGE =
          REGISTER.register("package", () -> IForgeMenuType.create(PackageMenu::fromNetwork));

    public static final RegistryObject<MenuType<PaybackPackingMenu>> PAYBACK_PACKING =
          REGISTER.register("payback_packing", () -> IForgeMenuType.create(PaybackPackingMenu::fromNetwork));
    public static final RegistryObject<MenuType<PaybackPackageMenu>> PAYBACK_PACKAGE =
          REGISTER.register("payback_package", () -> IForgeMenuType.create(PaybackPackageMenu::fromNetwork));

    public static final RegistryObject<MenuType<PaybackTagMenu>> PAYBACK_TAG =
          REGISTER.register("payback_tag", () -> IForgeMenuType.create(PaybackTagMenu::fromNetwork));

    private ModMenuTypes() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
