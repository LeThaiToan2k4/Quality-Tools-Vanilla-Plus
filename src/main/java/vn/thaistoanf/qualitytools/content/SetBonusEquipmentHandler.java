package vn.thaistoanf.qualitytools.content;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.entity.EquipmentSlot;
import vn.thaistoanf.qualitytools.bridge.AttributeBridge;

public final class SetBonusEquipmentHandler {
    private SetBonusEquipmentHandler() {
    }

    public static void register() {
        ServerEntityEvents.EQUIPMENT_CHANGE.register((livingEntity, equipmentSlot, previousStack, currentStack) -> {
            if (isArmorOrElytraSlot(equipmentSlot)) {
                AttributeBridge.syncPlayerSetBonuses(livingEntity);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                AttributeBridge.syncPlayerSetBonuses(handler.getPlayer())
        );

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
                AttributeBridge.syncPlayerSetBonuses(newPlayer)
        );
    }

    private static boolean isArmorOrElytraSlot(EquipmentSlot slot) {
        return slot == EquipmentSlot.HEAD
                || slot == EquipmentSlot.CHEST
                || slot == EquipmentSlot.LEGS
                || slot == EquipmentSlot.FEET;
    }
}
