package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.common.util.ForgeSoundType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSoundEvents {
    private static final DeferredRegister<SoundEvent> REGISTER =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Envelope.ID);

    public static final RegistryObject<SoundEvent> PIGEONHOLE_ENTER = sound("block", "pigeonhole.enter");
    public static final RegistryObject<SoundEvent> PIGEONHOLE_EXIT = sound("block", "pigeonhole.exit");
    public static final RegistryObject<SoundEvent> PIGEONHOLE_WORK = sound("block", "pigeonhole.work");
    public static final RegistryObject<SoundEvent> PIGEONHOLE_WORK_MULTIPLE = sound("block", "pigeonhole.work_multiple");
    public static final RegistryObject<SoundEvent> PIGEONHOLE_SCOOP = sound("block", "pigeonhole.scoop");

    public static final RegistryObject<SoundEvent> MAILBOX_CONNECT = sound("block", "mailbox.connect");
    public static final RegistryObject<SoundEvent> MAILBOX_OPEN = sound("block", "mailbox.open");
    public static final RegistryObject<SoundEvent> MAILBOX_HATCH_OPEN = sound("block", "mailbox.hatch_open");
    public static final RegistryObject<SoundEvent> MAILBOX_HATCH_CLOSE = sound("block", "mailbox.hatch_close");
    public static final RegistryObject<SoundEvent> MAILBOX_MAIL_RECEIVE = sound("block", "mailbox.mail_receive");
    public static final RegistryObject<SoundEvent> MAILBOX_UI_MAIL_RECEIVE = sound("block", "mailbox.ui.mail_receive");

    public static final RegistryObject<SoundEvent> PAPER_PLACE = sound("block", "paper.place");
    public static final RegistryObject<SoundEvent> PAPER_BREAK = sound("block", "paper.break");
    public static final RegistryObject<SoundEvent> PAPER_HIT = sound("block", "paper.hit");
    public static final RegistryObject<SoundEvent> PAPER_FALL = sound("block", "paper.fall");
    public static final RegistryObject<SoundEvent> PAPER_STEP = sound("block", "paper.step");
    public static final RegistryObject<SoundEvent> PAPER_USE = sound("block", "paper.use");

    public static final RegistryObject<SoundEvent> PAPER_TEAR = sound("item", "paper.tear");
    public static final RegistryObject<SoundEvent> PAPER_CRACKLE = sound("item", "paper.crackle");

    public static final RegistryObject<SoundEvent> PACKAGE_PACK = sound("item", "package.pack");
    public static final RegistryObject<SoundEvent> TAG_APPLY = sound("item", "tag.apply");
    public static final RegistryObject<SoundEvent> SEAL_STAMP_APPLY = sound("item", "seal_stamp.apply");
    public static final RegistryObject<SoundEvent> SOULBOUND_SEAL_STAMP_LOCK = sound("item", "soulbound_seal_stamp.lock");
    public static final RegistryObject<SoundEvent> SOULBOUND_SEAL_STAMP_UNLOCK = sound("item", "soulbound_seal_stamp.unlock");

    public static final RegistryObject<SoundEvent> COURIER_MAIL_PICKUP = sound("entity", "courier.mail_pickup");
    public static final RegistryObject<SoundEvent> COURIER_APPEARED = sound("entity", "courier.appeared");
    public static final RegistryObject<SoundEvent> COURIER_DISAPPEARED = sound("entity", "courier.disappeared");
    public static final RegistryObject<SoundEvent> COURIER_EVADE = sound("entity", "courier.evade");

    public static final RegistryObject<SoundEvent> PIGEON_AMBIENT = sound("entity", "pigeon.ambient");
    public static final RegistryObject<SoundEvent> PIGEON_DEATH = sound("entity", "pigeon.death");
    public static final RegistryObject<SoundEvent> PIGEON_EAT = sound("entity", "pigeon.eat");
    public static final RegistryObject<SoundEvent> PIGEON_FLY = sound("entity", "pigeon.fly");
    public static final RegistryObject<SoundEvent> PIGEON_HURT = sound("entity", "pigeon.hurt");
    public static final RegistryObject<SoundEvent> PIGEON_STEP = sound("entity", "pigeon.step");

    public static final RegistryObject<SoundEvent> CHARRED_PIGEON_AMBIENT = sound("entity", "charred_pigeon.ambient");
    public static final RegistryObject<SoundEvent> CHARRED_PIGEON_DEATH = sound("entity", "charred_pigeon.death");
    public static final RegistryObject<SoundEvent> CHARRED_PIGEON_FLY = sound("entity", "charred_pigeon.fly");
    public static final RegistryObject<SoundEvent> CHARRED_PIGEON_HURT = sound("entity", "charred_pigeon.hurt");
    public static final RegistryObject<SoundEvent> CHARRED_PIGEON_STEP = sound("entity", "charred_pigeon.step");

    public static final RegistryObject<SoundEvent> VILLAGER_THROW_PIGEON_FOOD = sound("entity", "villager.throw_pigeon_food");

    public static final RegistryObject<SoundEvent> IGNITE = sound("generic", "ignite");

    public static final RegistryObject<SoundEvent> UI_WRITE = sound("ui", "write");
    public static final RegistryObject<SoundEvent> UI_ACTION_BLOCKED = sound("ui", "action_blocked");
    public static final RegistryObject<SoundEvent> UI_ERROR = sound("ui", "error");

    public static final SoundType PAPER = new ForgeSoundType(1, 1,
            PAPER_BREAK, PAPER_STEP, PAPER_PLACE, PAPER_HIT, PAPER_FALL);

    private static RegistryObject<SoundEvent> sound(String category, String key) {
        String path = category + "." + key;
        return REGISTER.register(path, () -> SoundEvent.createVariableRangeEvent(Envelope.resource(path)));
    }

    private ModSoundEvents() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
