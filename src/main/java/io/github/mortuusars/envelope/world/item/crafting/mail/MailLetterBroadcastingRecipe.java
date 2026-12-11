package io.github.mortuusars.envelope.world.item.crafting.mail;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.init.ModRecipeSerializers;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.component.LetterContent;
import io.github.mortuusars.envelope.world.item.component.PackageContents;
import io.github.mortuusars.envelope.world.item.component.ServiceLetterMeaning;
import io.github.mortuusars.envelope.world.item.crafting.CodecRecipeSerializer;
import io.github.mortuusars.envelope.world.item.mail.Mail;
import io.github.mortuusars.envelope.world.mail.MailService;
import io.github.mortuusars.envelope.world.mail.address.Address;
import io.github.mortuusars.envelope.world.mail.address.type.BlockAddress;
import io.github.mortuusars.envelope.world.mail.address.type.PlayerAddress;
import io.github.mortuusars.envelope.world.mail.address.type.ServiceAddress;
import io.github.mortuusars.envelope.world.mail.delivery.Delivery;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.Map;
import java.util.Optional;

public class MailLetterBroadcastingRecipe extends CustomMailRecipe {
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final ServiceLetterMeaning LETTER_MEANING_BROADCAST_REPORT =
          new ServiceLetterMeaning(Envelope.resource("mail_service/broadcast_report"));

    private final NonNullList<Ingredient> ingredients;
    private final ItemStack result = Mail.of(ModItems.SERVICE_LETTER)
          .name(Component.translatable("letter.envelope.broadcast_report.name"))
          .serviceLetterMeaning(LETTER_MEANING_BROADCAST_REPORT)
          .itemStack();
    private final Optional<Component> info = Optional.of(Component.translatable("recipe.envelope.mailing.mail_service.letter_broadcasting.info"));

    public MailLetterBroadcastingRecipe(ServiceAddress address, NonNullList<Ingredient> ingredients) {
        super(address);
        this.ingredients = ingredients;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.MAIL_LETTER_BROADCASTING.get();
    }

    @Override
    public boolean isOneCraftPerDelivery() {
        return true; // Prevent spamming and spawning tons of couriers
    }

    @Override
    public Optional<Component> getInfo() {
        return info;
    }

    @Override
    public @NotNull ItemStack getResultItem(RegistryAccess registries) {
        return result;
    }

    @Override
    public @NotNull ItemStack assemble(MailRecipeInput input, RegistryAccess registries) {
        return getResultItem(registries).copy();
    }

    @Override
    public @NotNull ItemStack assembleWithSideEffects(MailRecipeInput input, RegistryAccess registries) {
        ItemStack inputLetter = ItemStack.EMPTY;
        LetterContent content = LetterContent.EMPTY;
        for (ItemStack stack : input.items()) {
            if (stack.is(Envelope.Tags.Items.LETTERS) && ItemData.LETTER_CONTENT.has(stack)) {
                content = ItemData.LETTER_CONTENT.getOrDefault(stack, LetterContent.EMPTY);
                inputLetter = stack;
                break;
            }
        }

        MailService service = input.service();
        Map<PlayerAddress, BlockAddress> defaultAddresses = service.getKnownPlayers().getDefaultAddresses();

        if (content.isEmpty()) {
            LOGGER.error("Cannot broadcast a letter: no suitable letter was provided or the letter is missing a content. {}", input);

            Component reportText = Component.empty()
                  .append(Component.translatable("letter.envelope.broadcast_report.title").withStyle(ChatFormatting.ITALIC))
                  .append("\n\n")
                  .append(Component.translatable("letter.envelope.broadcast_report.error_no_message"))
                  .append("\n\n")
                  .append(Component.translatable("letter.envelope.broadcast_report.total",
                        Component.literal(Integer.toString(0)).withStyle(ChatFormatting.UNDERLINE)))
                  .append("\n\n")
                  .append(getAddress().getComponent());

            return Mail.of(assemble(input, registries))
                  .set(ItemData.LETTER_CONTENT, new LetterContent(reportText))
                  .itemStack();
        } else if (defaultAddresses.isEmpty()
              || (defaultAddresses.size() == 1 && defaultAddresses.values().stream().findFirst().get().equals(input.sender()))) {
            Component reportText = Component.empty()
                  .append(Component.translatable("letter.envelope.broadcast_report.title").withStyle(ChatFormatting.ITALIC))
                  .append("\n\n")
                  .append(Component.translatable("letter.envelope.broadcast_report.error_no_recipients"))
                  .append("\n\n")
                  .append(Component.translatable("letter.envelope.broadcast_report.total",
                        Component.literal(Integer.toString(0)).withStyle(ChatFormatting.UNDERLINE)))
                  .append("\n\n")
                  .append(getAddress().getComponent());

            return Mail.of(assemble(input, registries))
                  .set(ItemData.LETTER_CONTENT, new LetterContent(reportText))
                  .itemStack();
        } else {
            ItemStack broadcastedLetter = Mail.of(ModItems.LETTER)
                  .letterContent(content)
                  .name( (inputLetter.hasCustomHoverName() ? inputLetter.getHoverName() : null))
                  .sender(input.sender())
                  .itemStack();

            int count = 0;

            for (Address recipient : defaultAddresses.keySet()) {
                Address resolvedRecipient = recipient.resolve(service);
                if (resolvedRecipient.isUnknown() || resolvedRecipient.equals(input.sender())) {
                    continue;
                }

                service.getDeliveryManager().startService(Delivery.draft()
                      .deliver(broadcastedLetter.copy())
                      .from(service.getAddress())
                      .to(recipient));

                count++;
            }

            Component reportText = Component.empty()
                  .append(Component.translatable("letter.envelope.broadcast_report.title").withStyle(ChatFormatting.ITALIC))
                  .append("\n\n")
                  .append(Component.translatable("letter.envelope.broadcast_report.success"))
                  .append("\n\n")
                  .append(Component.translatable("letter.envelope.broadcast_report.total",
                        Component.literal(Integer.toString(count)).withStyle(ChatFormatting.UNDERLINE)))
                  .append("\n\n")
                  .append(getAddress().getComponent());

            return Mail.of(assemble(input, registries))
                  .set(ItemData.LETTER_CONTENT, new LetterContent(reportText))
                  .itemStack();
        }
    }

    public static class Serializer extends CodecRecipeSerializer<MailLetterBroadcastingRecipe> {
        public Serializer() {
            super(RecordCodecBuilder.create(instance -> instance.group(
                    ServiceAddress.DEFINITION_CODEC.fieldOf("address").forGetter(MailLetterBroadcastingRecipe::getAddress),
                    ingredients(PackageContents.SLOTS).fieldOf("ingredients").forGetter(MailLetterBroadcastingRecipe::getIngredients)
            ).apply(instance, MailLetterBroadcastingRecipe::new)), MailRecipe::withId);
        }
    }
}
