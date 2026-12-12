package io.github.mortuusars.envelope.client.gui.screen;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import io.github.mortuusars.envelope.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class EnvelopeConfigScreen extends Screen {
    private final Screen parent;
    private ForgeConfigSpec spec = Config.Client.SPEC;
    private int page;
    private final List<Component> labels = new ArrayList<>();
    private int left;
    private int labelWidth;

    public EnvelopeConfigScreen(Screen parent) {
        super(Component.translatable("envelope.configuration.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(380, width - 16);
        left = (width - panelWidth) / 2;
        labelWidth = Math.max(50, panelWidth - 143);
        labels.clear();

        addScopeButton(Config.Client.SPEC, "client", left);
        addScopeButton(Config.Common.SPEC, "common", left + 74);
        if (minecraft.hasSingleplayerServer()) {
            addScopeButton(Config.Server.SPEC, "server", left + 148);
        }

        List<ForgeConfigSpec.ConfigValue<?>> options = new ArrayList<>();
        collectOptions(spec.getValues(), options);
        int pageSize = Math.max(1, (height - 110) / 24);
        int lastPage = Math.max(0, (options.size() - 1) / pageSize);
        page = Math.min(page, lastPage);

        for (int index = page * pageSize; index < Math.min(options.size(), (page + 1) * pageSize); index++) {
            addOption(options.get(index), 56 + labels.size() * 24);
        }

        addRenderableWidget(Button.builder(Component.literal("<"), button -> changePage(-1))
                .bounds(left, height - 31, 24, 20).build()).active = page > 0;
        addRenderableWidget(Button.builder(Component.literal(">"), button -> changePage(1))
                .bounds(left + 28, height - 31, 24, 20).build()).active = page < lastPage;
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(width - left - 72, height - 31, 72, 20).build());
    }

    private void addScopeButton(ForgeConfigSpec target, String name, int x) {
        Button button = addRenderableWidget(Button.builder(Component.translatable("envelope.configuration.scope." + name), pressed -> {
            spec = target;
            page = 0;
            rebuildWidgets();
        }).bounds(x, 28, 70, 20).build());
        button.active = target.isLoaded() && target != spec;
    }

    private void changePage(int change) {
        page += change;
        rebuildWidgets();
    }

    private static void collectOptions(UnmodifiableConfig group, List<ForgeConfigSpec.ConfigValue<?>> options) {
        for (UnmodifiableConfig.Entry entry : group.entrySet()) {
            if (entry.getValue() instanceof UnmodifiableConfig nested) {
                collectOptions(nested, options);
            } else if (entry.getValue() instanceof ForgeConfigSpec.ConfigValue<?> value) {
                options.add(value);
            }
        }
    }

    private void addOption(ForgeConfigSpec.ConfigValue<?> option, int y) {
        List<String> path = option.getPath();
        String key = path.get(path.size() - 1);
        Component label = Component.translatableWithFallback("envelope.configuration." + key, key.replace('_', ' '));
        labels.add(label);

        ForgeConfigSpec.ValueSpec valueSpec = spec.getSpec().get(path);
        String comment = valueSpec.getComment();
        Tooltip tooltip = Tooltip.create(comment == null ? label : label.copy().append("\n").append(comment));
        int x = left + labelWidth + 7;
        if (option instanceof ForgeConfigSpec.BooleanValue value) {
            addRenderableWidget(CycleButton.onOffBuilder(value.get()).displayOnlyValue()
                    .withTooltip(ignored -> tooltip).create(x, y, 128, 20, label,
                            (button, enabled) -> save(value, enabled)));
        } else if (option instanceof ForgeConfigSpec.IntValue value) {
            addNumberField(value, Integer::valueOf, valueSpec, label, tooltip, x, y);
        } else if (option instanceof ForgeConfigSpec.LongValue value) {
            addNumberField(value, Long::valueOf, valueSpec, label, tooltip, x, y);
        } else if (option instanceof ForgeConfigSpec.DoubleValue value) {
            addNumberField(value, Double::valueOf, valueSpec, label, tooltip, x, y);
        }
    }

    private <T extends Number> void addNumberField(ForgeConfigSpec.ConfigValue<T> value, Function<String, T> parse,
                                                   ForgeConfigSpec.ValueSpec valueSpec, Component label, Tooltip tooltip, int x, int y) {
        EditBox field = addRenderableWidget(new EditBox(font, x, y, 73, 20, label));
        field.setTooltip(tooltip);
        field.setValue(value.get().toString());
        Button apply = addRenderableWidget(Button.builder(Component.translatable("envelope.configuration.apply"), button -> {
            save(value, parse.apply(field.getValue()));
            button.active = false;
        }).bounds(x + 78, y, 50, 20).build());
        apply.active = false;
        field.setResponder(text -> {
            try {
                T candidate = parse.apply(text);
                apply.active = valueSpec.test(candidate) && !candidate.equals(value.get());
            } catch (NumberFormatException ignored) {
                apply.active = false;
            }
        });
    }

    private <T> void save(ForgeConfigSpec.ConfigValue<T> option, T value) {
        Runnable update = () -> {
            option.set(value);
            option.save();
        };
        if (spec == Config.Server.SPEC && minecraft.getSingleplayerServer() != null) {
            minecraft.getSingleplayerServer().execute(update);
        } else {
            update.run();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
        for (int index = 0; index < labels.size(); index++) {
            graphics.drawString(font, font.plainSubstrByWidth(labels.get(index).getString(), labelWidth),
                    left, 62 + index * 24, 0xFFFFFF);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
