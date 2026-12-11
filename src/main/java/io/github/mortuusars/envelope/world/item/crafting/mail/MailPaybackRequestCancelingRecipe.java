package io.github.mortuusars.envelope.world.item.crafting.mail;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.init.ModRecipeSerializers;
import io.github.mortuusars.envelope.world.item.component.PackageContents;
import io.github.mortuusars.envelope.world.item.component.PaybackSubject;
import io.github.mortuusars.envelope.world.item.component.ServiceLetterMeaning;
import io.github.mortuusars.envelope.world.item.component.mail.log.DeliveryRecord;
import io.github.mortuusars.envelope.world.item.crafting.CodecRecipeSerializer;
import io.github.mortuusars.envelope.world.item.mail.Mail;
import io.github.mortuusars.envelope.world.mail.address.type.ServiceAddress;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MailPaybackRequestCancelingRecipe extends CustomMailRecipe {
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final ServiceLetterMeaning LETTER_MEANING_CANCEL_REPORT =
          new ServiceLetterMeaning(Envelope.resource("mail_service/payback_request_cancel_report"));

    private final NonNullList<Ingredient> ingredients;
    private final Optional<Component> info = Optional.of(Component.translatable("recipe.envelope.mailing.mail_service.payback_cancelling.info"));

    public MailPaybackRequestCancelingRecipe(ServiceAddress address, NonNullList<Ingredient> ingredients) {
        super(address);
        this.ingredients = ingredients;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.MAIL_PAYBACK_REQUEST_CANCELING.get();
    }

    @Override
    public boolean isOneCraftPerDelivery() {
        return true;
    }

    @Override
    public Optional<Component> getInfo() {
        return info;
    }

    @Override
    public @NotNull ItemStack getResultItem(RegistryAccess registries) {
        return Mail.of(new ItemStack(ModItems.SEALED_PACKAGE.get()))
              .name(Component.translatable("package.envelope.canceled_payback_request.name"))
              .itemStack();
    }

    @Override
    public @NotNull ItemStack assemble(MailRecipeInput input, RegistryAccess registries) {
        return getResultItem(registries).copy();
    }

    @Override
    public @NotNull ItemStack assembleWithSideEffects(MailRecipeInput input, RegistryAccess registries) {
        List<PaybackSubject> subjects = input.service().getPaybackDepartment().getSubjectsOf(input.sender())
              .stream()
              .sorted(Comparator.comparingLong(subject -> subject.id().getTick()))
              .toList();

        PaybackSubject subject = subjects.isEmpty() ? null
                : input.service().getPaybackDepartment().removeSubject(subjects.get(subjects.size() - 1).id());
        if (subject == null) {
            return Mail.of(ModItems.SERVICE_LETTER.get())
                  .name(Component.translatable("letter.envelope.payback_request_cancel_report.name"))
                  .letterContent(Component.translatable("letter.envelope.payback_request_cancel_report.title").withStyle(ChatFormatting.ITALIC)
                        .append("\n\n")
                        .append(Component.translatable("letter.envelope.payback_request_cancel_report.error_no_requests"))
                        .append("\n\n")
                        .append(getAddress().getComponent()))
                  .serviceLetterMeaning(LETTER_MEANING_CANCEL_REPORT)
                  .itemStack();
        }

        LOGGER.info("Payback request [{}] was cancelled.", subject);
        return Mail.returned(subject.mail(), DeliveryRecord.Message.PAYBACK_CANCELED);
    }

    public static class Serializer extends CodecRecipeSerializer<MailPaybackRequestCancelingRecipe> {
        public Serializer() {
            super(RecordCodecBuilder.create(instance -> instance.group(
                    ServiceAddress.DEFINITION_CODEC.fieldOf("address").forGetter(MailPaybackRequestCancelingRecipe::getAddress),
                    ingredients(PackageContents.SLOTS).fieldOf("ingredients").forGetter(MailPaybackRequestCancelingRecipe::getIngredients)
            ).apply(instance, MailPaybackRequestCancelingRecipe::new)), MailRecipe::withId);
        }
    }
}
