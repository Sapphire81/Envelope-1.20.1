package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModArgumentTypes {
    private static final DeferredRegister<ArgumentTypeInfo<?, ?>> REGISTER =
            DeferredRegister.create(ForgeRegistries.COMMAND_ARGUMENT_TYPES, Envelope.ID);

    // TODO: uncomment after copying
    // public static final RegistryObject<ArgumentTypeInfo<AddressArgument, SingletonArgumentInfo<AddressArgument>.Template>> ADDRESS =
    //       REGISTER.register("address", () -> ArgumentTypeInfos.registerByClass(AddressArgument.class, SingletonArgumentInfo.contextFree(AddressArgument::all)));
    // public static final RegistryObject<ArgumentTypeInfo<SealLockArgument, SingletonArgumentInfo<SealLockArgument>.Template>> SEAL_LOCK =
    //       REGISTER.register("seal_lock", () -> ArgumentTypeInfos.registerByClass(SealLockArgument.class, SingletonArgumentInfo.contextFree(SealLockArgument::new)));

    private ModArgumentTypes() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
