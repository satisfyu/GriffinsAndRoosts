package net.satisfy.griffins_and_roosts.client.flight;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.foundation.overlay.Tutorials;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

public final class FlightTutorials {
    private static final int READ_SECONDS = 8;
    private static final int TRY_SECONDS = 40;
    private static final int TICKS_PER_SECOND = 20;
    private static final long RESTART_GAP = 40L;
    private static final int ROLL_GOAL = 3;
    private static final float DIVE_PITCH = 25.0F;
    private static final float DIVE_MOMENTUM = 0.15F;
    private static final float PULL_UP_PITCH = -15.0F;
    private static final float FLAP_STARTED = 0.8F;
    private static final float FILL_RESPONSE = 0.2F;
    private static final Timer ROLLS = new Timer(TRY_SECONDS, ROLL_GOAL, minecraft -> false);

    private FlightTutorials() {
    }

    public static void init() {
        Component forward = Component.keybind("key.forward");
        Component back = Component.keybind("key.back");
        Component left = Component.keybind("key.left");
        Component right = Component.keybind("key.right");
        Component jump = Component.keybind("key.jump");

        attempt("take_off", null, minecraft -> piloted(minecraft) != null, flying(0), jump);
        read("steer", "take_off", rolling(), Component.keybind("key.griffins_and_roosts.toggle_aerobatics"));
        attempt("dive", "take_off", flying(0), minecraft -> flying(0).test(minecraft) && minecraft.player.getXRot() > DIVE_PITCH && piloted(minecraft).speedEffect() > DIVE_MOMENTUM, forward);
        attempt("pull_up", "dive", flying(0), minecraft -> flying(0).test(minecraft) && minecraft.player.getXRot() < PULL_UP_PITCH, forward);
        attempt("quick_stop", "pull_up", flying(0), minecraft -> false, back);
        attempt("wing_flap", "quick_stop", flying(Griffin.TIER_TRUSTED), minecraft -> piloted(minecraft) != null && piloted(minecraft).flapProgress() > FLAP_STARTED, jump);
        attempt("quick_launch", "wing_flap", minecraft -> piloted(minecraft) != null && piloted(minecraft).hasBondTier(Griffin.TIER_TRUSTED), minecraft -> false, jump);
        step("wing_roll", "quick_launch", rollingWith(Griffin.TIER_BONDED), ROLLS, left, right);
        attempt("dispenser", null, gadget(Griffin.GADGET_DISPENSER), minecraft -> false, Component.keybind(GadgetInput.KEY));
        attempt("cauldron_fill", null, gadget(Griffin.GADGET_CAULDRON), minecraft -> piloted(minecraft) != null && piloted(minecraft).getWater() > 0);
        attempt("cauldron", "cauldron_fill", gadget(Griffin.GADGET_CAULDRON), minecraft -> false, Component.keybind(GadgetInput.KEY));
        attempt("turn", "wing_roll", rollingWith(Griffin.TIER_BONDED), minecraft -> false, back, jump);
    }

    public static void usedGadget(Griffin griffin) {
        ResourceLocation id = GriffinRoosts.identifier(switch (griffin.getGadget()) {
            case Griffin.GADGET_DISPENSER -> "dispenser";
            default -> "cauldron";
        });
        if (!Tutorials.isDone(id)) {
            Tutorials.complete(id);
        }
    }

    private static Predicate<Minecraft> gadget(int id) {
        return minecraft -> flying(0).test(minecraft) && piloted(minecraft).getGadget() == id;
    }

    public static void performed(int maneuver) {
        switch (maneuver) {
            case Griffin.LAUNCH -> Tutorials.complete(GriffinRoosts.identifier("quick_launch"));
            case Griffin.STOP -> Tutorials.complete(GriffinRoosts.identifier("quick_stop"));
            case Griffin.ROLL -> ROLLS.count();
            case Griffin.TURN -> Tutorials.complete(GriffinRoosts.identifier("turn"));
            default -> {
            }
        }
    }

    private static void read(String name, @Nullable String after, Predicate<Minecraft> start, Component... keys) {
        step(name, after, start, new Timer(READ_SECONDS, 0, minecraft -> false), keys);
    }

    private static void attempt(String name, @Nullable String after, Predicate<Minecraft> start, Predicate<Minecraft> done, Component... keys) {
        step(name, after, start, new Timer(TRY_SECONDS, 0, done), keys);
    }

    private static void step(String name, @Nullable String after, Predicate<Minecraft> start, Timer timer, Component... keys) {
        String key = "tutorial.griffins_and_roosts." + name;
        Object[] styled = Arrays.stream(keys).map(FlightTutorials::key).toArray();
        Tutorials.Builder builder = Tutorials.step(GriffinRoosts.identifier(name))
                .title(Component.translatable(key))
                .hint(Component.translatable(key + ".hint", styled))
                .hint(MutableComponent.create(new TutorialBar(timer::progress)))
                .startWhen(minecraft -> PlatformHelper.enableFlightTutorial() && start.test(minecraft))
                .track(timer);
        if (after != null) {
            builder.after(GriffinRoosts.identifier(after));
        }
        builder.register();
    }

    private static Component key(Component key) {
        return Component.literal("[").append(key).append("]").withStyle(ChatFormatting.YELLOW);
    }

    private static Predicate<Minecraft> flying(int tier) {
        return minecraft -> {
            Griffin griffin = piloted(minecraft);
            return griffin != null && griffin.canManeuver() && griffin.hasBondTier(tier);
        };
    }

    private static Predicate<Minecraft> rolling() {
        return rollingWith(0);
    }

    private static Predicate<Minecraft> rollingWith(int tier) {
        return minecraft -> flying(tier).test(minecraft) && AerobaticFlight.isActive(minecraft.player);
    }

    @Nullable
    private static Griffin piloted(Minecraft minecraft) {
        return minecraft.player != null && minecraft.player.getVehicle() instanceof Griffin griffin && griffin.getControllingPassenger() == minecraft.player ? griffin : null;
    }

    private static final class Timer implements ToIntFunction<Minecraft> {
        private final int seconds;
        private final int goal;
        private final Predicate<Minecraft> done;
        private long last = Long.MIN_VALUE;
        private long ticks;
        private int count;
        private float shown;

        private Timer(int seconds, int goal, Predicate<Minecraft> done) {
            this.seconds = seconds;
            this.goal = goal;
            this.done = done;
        }

        private void count() {
            count++;
        }

        private float progress() {
            return shown;
        }

        @Override
        public int applyAsInt(Minecraft minecraft) {
            if (done.test(minecraft)) {
                return 1;
            }
            long now = minecraft.level.getGameTime();
            boolean running = last != Long.MIN_VALUE && now >= last && now - last <= RESTART_GAP;
            if (running) {
                ticks += now - last;
            } else {
                ticks = 0L;
                count = 0;
                shown = 0.0F;
            }
            last = now;
            float time = ticks / (float) (seconds * TICKS_PER_SECOND);
            float target = goal > 0 ? count / (float) goal : time;
            shown += (target - shown) * FILL_RESPONSE;
            return time >= 1.0F || goal > 0 && count >= goal ? 1 : 0;
        }
    }
}
