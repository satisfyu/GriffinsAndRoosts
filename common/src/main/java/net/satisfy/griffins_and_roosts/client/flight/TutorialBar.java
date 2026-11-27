package net.satisfy.griffins_and_roosts.client.flight;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.satisfy.griffins_and_roosts.GriffinRoosts;

import java.util.Optional;
import java.util.function.Supplier;

public final class TutorialBar implements ComponentContents {
    private static final ResourceLocation FONT = GriffinRoosts.identifier("bar");
    private static final String PIXEL = "";
    private static final int WIDTH = 100;
    private static final int FILLED = 0xE3C078;
    private static final int EMPTY = 0x5C4830;
    private final Supplier<Float> progress;
    private final Type<TutorialBar> type = new Type<>(MapCodec.unit(this), "griffins_and_roosts_bar");

    public TutorialBar(Supplier<Float> progress) {
        this.progress = progress;
    }

    @Override
    public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> consumer, Style style) {
        int filled = Mth.clamp(Math.round(progress.get() * WIDTH), 0, WIDTH);
        Style bar = style.withFont(FONT);
        Optional<T> result = consumer.accept(bar.withColor(FILLED), PIXEL.repeat(filled));
        return result.isPresent() ? result : consumer.accept(bar.withColor(EMPTY), PIXEL.repeat(WIDTH - filled));
    }

    @Override
    public Type<?> type() {
        return type;
    }
}
