package com.custom.armorhud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class ArmorHudMod implements ClientModInitializer {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD,
        EquipmentSlot.CHEST,
        EquipmentSlot.LEGS,
        EquipmentSlot.FEET
    };

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.HOTBAR,
            Identifier.of("customarmorhud", "armor_hud"),
            this::renderArmorHud
        );
    }

    private void renderArmorHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }

        int screenHeight = client.getWindow().getScaledHeight();

        int startX = 6;
        int startY = screenHeight - 76;

        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            ItemStack stack = client.player.getEquippedStack(ARMOR_SLOTS[i]);
            if (!stack.isEmpty()) {
                int y = startY + (i * 18);

                context.drawItem(stack, startX, y);
                context.drawStackOverlay(client.textRenderer, stack, startX, y);

                if (stack.isDamageable()) {
                    int maxDura = stack.getMaxDamage();
                    int currentDura = maxDura - stack.getDamage();
                    int percent = Math.round(((float) currentDura / maxDura) * 100f);

                    int color = 0xFF55FF55;
                    if (percent <= 25) {
                        color = 0xFFFF5555;
                    } else if (percent <= 50) {
                        color = 0xFFFFFF55;
                    }

                    context.drawTextWithShadow(
                        client.textRenderer,
                        percent + "%",
                        startX + 19,
                        y + 4,
                        color
                    );
                }
            }
        }
    }
}
