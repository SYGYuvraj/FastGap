package dev.theguy.chadfastgap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ChadFastGapClient implements ClientModInitializer {
    private static final String MOD_ID = "chadfastgap";

    private static final GapTickCounter TICK_COUNTER = new GapTickCounter();
    private static final ChadFastGapConfig CONFIG = new ChadFastGapConfig();

    private static KeyMapping toggleKey;
    private static KeyMapping delayDownKey;
    private static KeyMapping delayUpKey;
    private static KeyMapping holdGapKey;
    private static KeyMapping safeGapKey;

    @Override
    public void onInitializeClient() {
        CONFIG.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );

        toggleKey = register("key.chadfastgap.toggle", InputConstants.KEY_G, category);
        delayDownKey = register("key.chadfastgap.delay_down", InputConstants.KEY_J, category);
        delayUpKey = register("key.chadfastgap.delay_up", InputConstants.KEY_K, category);
        holdGapKey = register("key.chadfastgap.hold_gap", InputConstants.KEY_H, category);
        safeGapKey = register("key.chadfastgap.safe_gap", InputConstants.KEY_N, category);

        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
    }

    private static KeyMapping register(String translationKey, int keyCode, KeyMapping.Category category) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                translationKey,
                InputConstants.Type.KEYSYM,
                keyCode,
                category
        ));
    }

    private void onEndClientTick(Minecraft client) {
        processConfigurationKeys(client);

        if (!CONFIG.isEnabled() || client.player == null || client.level == null) {
            return;
        }

        Player player = client.player;
        boolean hasGoldenAppleInEitherHand = isGoldenApple(player.getMainHandItem())
                || isGoldenApple(player.getOffhandItem());
        boolean usingGoldenApple = player.isUsingItem() && hasGoldenAppleInEitherHand;

        if (usingGoldenApple && !isGoldenApple(player.getUseItem())) {
            usingGoldenApple = false;
        }

        boolean shouldRelease = TICK_COUNTER.tick(
                usingGoldenApple,
                CONFIG.isSafeGap(),
                CONFIG.isHoldGap(),
                CONFIG.getDelayTicks()
        );

        if (shouldRelease) {
            // Preserve ChadFastGap's order: clear the local use key, then ask the
            // interaction manager to send the release-use action.
            client.options.keyUse.setDown(false);
            if (client.gameMode != null) {
                client.gameMode.releaseUsingItem(player);
            }
        }
    }

    private static boolean isGoldenApple(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == Items.GOLDEN_APPLE;
    }

    private static void processConfigurationKeys(Minecraft client) {
        while (toggleKey.consumeClick()) {
            CONFIG.setEnabled(!CONFIG.isEnabled());
            CONFIG.save();
            notify(client, "ChadFastGap " + (CONFIG.isEnabled() ? "enabled" : "disabled"));
        }

        while (delayDownKey.consumeClick()) {
            CONFIG.setDelayTicks(CONFIG.getDelayTicks() - 1);
            CONFIG.save();
            notify(client, "Delay: " + CONFIG.getDelayTicks() + " ticks");
        }

        while (delayUpKey.consumeClick()) {
            CONFIG.setDelayTicks(CONFIG.getDelayTicks() + 1);
            CONFIG.save();
            notify(client, "Delay: " + CONFIG.getDelayTicks() + " ticks");
        }

        while (holdGapKey.consumeClick()) {
            CONFIG.setHoldGap(!CONFIG.isHoldGap());
            CONFIG.save();
            notify(client, "Hold Gap " + (CONFIG.isHoldGap() ? "enabled (32 ticks)" : "disabled"));
        }

        while (safeGapKey.consumeClick()) {
            CONFIG.setSafeGap(!CONFIG.isSafeGap());
            CONFIG.save();
            notify(client, "Safe Gap " + (CONFIG.isSafeGap() ? "enabled" : "disabled"));
        }
    }

    private static void notify(Minecraft client, String message) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal(message), true);
        }
    }
}
