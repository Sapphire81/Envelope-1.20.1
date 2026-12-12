package io.github.mortuusars.envelope;

import io.github.mortuusars.envelope.client.gui.tooltip.*;
import io.github.mortuusars.envelope.client.renderer.SealRenderer;
import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.world.item.component.*;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class EnvelopeClient {
    private static final SealRenderer sealRenderer = new SealRenderer();

    public static void init() {
        ItemModelOverrides.register();
    }

    public static SealRenderer getSealRenderer() {
        return sealRenderer;
    }

    // --

    public static class ItemModelOverrides {
        public static final ResourceLocation OPEN = Envelope.resource("open");
        public static final ResourceLocation HAS_CONTENT = Envelope.resource("has_content");

        public static final ResourceLocation PAYBACK_TAG_DURATION = Envelope.resource("payback_tag_duration");

        public static void register() {
            ItemProperties.register(ModItems.LETTER_AND_QUILL.get(), HAS_CONTENT, ItemModelOverrides::hasLetterContent);

            ItemProperties.register(ModItems.LETTER.get(), OPEN, ItemModelOverrides::isOpen);
            ItemProperties.register(ModItems.LETTER.get(), HAS_CONTENT, ItemModelOverrides::hasLetterContent);
            ItemProperties.register(ModItems.TATTERED_LETTER.get(), OPEN, ItemModelOverrides::isOpen);
            ItemProperties.register(ModItems.TATTERED_LETTER.get(), HAS_CONTENT, ItemModelOverrides::hasLetterContent);
            ItemProperties.register(ModItems.SERVICE_LETTER.get(), OPEN, ItemModelOverrides::isOpen);
            ItemProperties.register(ModItems.SERVICE_LETTER.get(), HAS_CONTENT, ItemModelOverrides::hasLetterContent);

            ItemProperties.register(ModItems.PAPER_BOX.get(), OPEN, ItemModelOverrides::isOpen);
            ItemProperties.register(ModItems.PACKAGE.get(), OPEN, ItemModelOverrides::isOpen);
            ItemProperties.register(ModItems.PAYBACK_BOX.get(), OPEN, ItemModelOverrides::isOpen);
            ItemProperties.register(ModItems.PAYBACK_PACKAGE.get(), OPEN, ItemModelOverrides::isOpen);

            ItemProperties.register(ModItems.PAYBACK_TAG.get(), PAYBACK_TAG_DURATION, ItemModelOverrides::getPaybackDuration);
        }

        public static float isOpen(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            return ItemData.OPEN.has(stack) ? 1 : 0;
        }

        public static float hasLetterContent(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            if (!ItemData.LETTER_AND_QUILL_CONTENT.getOrDefault(stack, LetterAndQuillContent.EMPTY).isEmpty()) {
                return 1;
            }
            if (!ItemData.LETTER_CONTENT.getOrDefault(stack, LetterContent.EMPTY).isEmpty()) {
                return 1;
            }
            return 0;
        }

        public static float getPaybackDuration(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            PaybackRequest request = ItemData.PAYBACK_TAG_CONTENTS.get(stack);
            PaybackDuration duration = request == null ? PaybackDuration.MEDIUM : request.duration();
            return duration.ordinal() / 10f; // 0.0, 0.1, 0.2, etc.
        }
    }
}
