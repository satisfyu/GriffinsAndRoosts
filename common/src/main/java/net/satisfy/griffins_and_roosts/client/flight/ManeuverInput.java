package net.satisfy.griffins_and_roosts.client.flight;

import dev.architectury.networking.NetworkManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.satisfy.griffins_and_roosts.client.effect.MomentumBar;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.network.GriffinManeuverPayload;

public final class ManeuverInput {
    private static final int DOUBLE_TAP = 7;
    private static boolean wasLeft;
    private static boolean wasRight;
    private static boolean wasDown;
    private static boolean wasTurn;
    private static int leftTap;
    private static int rightTap;
    private static int downTap;

    private ManeuverInput() {
    }

    public static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (minecraft.isPaused()) {
            return;
        }
        if (player == null || !(player.getVehicle() instanceof Griffin griffin) || griffin.getControllingPassenger() != player) {
            leftTap = 0;
            rightTap = 0;
            downTap = 0;
            return;
        }
        boolean left = player.input.left;
        boolean right = player.input.right;
        boolean down = player.input.down;
        boolean turn = down && player.input.jumping;
        leftTap = Math.max(0, leftTap - 1);
        rightTap = Math.max(0, rightTap - 1);
        downTap = Math.max(0, downTap - 1);
        if (griffin.canManeuver()) {
            boolean rolling = AerobaticFlight.isActive(player);
            if (left && !wasLeft) {
                if (leftTap > 0 && rolling) {
                    attempt(griffin, Griffin.ROLL, -1);
                }
                leftTap = leftTap > 0 ? 0 : DOUBLE_TAP;
            }
            if (right && !wasRight) {
                if (rightTap > 0 && rolling) {
                    attempt(griffin, Griffin.ROLL, 1);
                }
                rightTap = rightTap > 0 ? 0 : DOUBLE_TAP;
            }
            if (turn && !wasTurn && rolling) {
                attempt(griffin, Griffin.TURN, 0);
                downTap = 0;
            } else if (down && !wasDown && !turn) {
                if (downTap > 0) {
                    attempt(griffin, Griffin.STOP, 0);
                }
                downTap = downTap > 0 ? 0 : DOUBLE_TAP;
            }
        }
        wasLeft = left;
        wasRight = right;
        wasDown = down;
        wasTurn = turn;
        int performed = griffin.pollManeuver();
        if (performed != Griffin.NO_MANEUVER) {
            NetworkManager.sendToServer(new GriffinManeuverPayload(performed));
            FlightTutorials.performed(performed);
        }
    }

    private static void attempt(Griffin griffin, int maneuver, int side) {
        if (griffin.getManeuver() != Griffin.NO_MANEUVER || !griffin.hasManeuver(maneuver)) {
            return;
        }
        if (griffin.startManeuver(maneuver)) {
            AerobaticFlight.begin(griffin, maneuver, side);
        } else {
            MomentumBar.deny();
        }
    }
}
