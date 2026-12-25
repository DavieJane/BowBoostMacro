package com.bowboost.assist;

import com.bowboost.config.ConfigManager;
import com.bowboost.detect.BowDetector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Locks the aim, draws the bow and releases it. Runs at the start of each client tick. */
public final class BoostAssistant {
    public static final BoostAssistant INSTANCE = new BoostAssistant();

    private static final int TIMEOUT_TICKS = 40;

    private boolean shooting;
    private float yaw;
    private int ticks;
    private boolean lookForward;

    private BoostAssistant() {}

    public void start(Minecraft client) {
        LocalPlayer player = client.player;
        if (shooting || player == null || client.screen != null) return;
        if (!player.isAlive() || player.isSpectator() || player.isUsingItem()) return;
        var bow = BowDetector.heldBow(player);
        if (bow.isEmpty() || !BowDetector.hasArrows(player, bow)) return;
        yaw = player.getYRot();
        ticks = 0;
        shooting = true;
    }

    public void tick(Minecraft client) {
        // One tick after letting go, so the arrow has already left at the locked angle.
        if (lookForward) {
            if (client.player != null) client.player.setXRot(0);
            lookForward = false;
        }
        if (!shooting) return;
        LocalPlayer player = client.player;
        if (player == null || client.screen != null || !player.isAlive()
                || BowDetector.heldBow(player).isEmpty() || ++ticks > TIMEOUT_TICKS) {
            stop(client);
            return;
        }
        player.setYRot(yaw);
        player.setXRot(ConfigManager.get().targetPitch);

        if (BowDetector.isDrawing(player) && player.getTicksUsingItem() >= ConfigManager.get().chargeTicks) {
            stop(client); // letting go of Use fires the arrow
            lookForward = true;
        } else {
            client.options.keyUse.setDown(true);
        }
    }

    public void stop(Minecraft client) {
        if (shooting) client.options.keyUse.setDown(false);
        shooting = false;
    }
}
