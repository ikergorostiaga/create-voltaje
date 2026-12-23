package com.voltaje.defensa.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;

/** Las teclas de este mod (se cambian en Opciones > Controles). */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class Teclas {

    private static final String GRUPO = "key.categories.voltaje_defensa";

    /** Solo cuenta dentro de un vehículo: así puede ser la misma que la de correr. */
    private static final IKeyConflictContext EN_VEHICULO = new IKeyConflictContext() {

        @Override
        public boolean isActive() {
            Minecraft mc = Minecraft.getInstance();
            return mc.screen == null && mc.player != null && mc.player.getVehicle() instanceof VehiculoBlindado;
        }

        @Override
        public boolean conflicts(IKeyConflictContext otro) {
            return otro == this;
        }
    };

    public static final KeyMapping BAJAR = new KeyMapping("key.voltaje_defensa.bajar", EN_VEHICULO, InputConstants.Type.KEYSYM, InputConstants.KEY_LCONTROL, GRUPO);
    public static final KeyMapping RECARGAR = new KeyMapping("key.voltaje_defensa.recargar", InputConstants.KEY_R, GRUPO);

    @SubscribeEvent
    public static void registrar(RegisterKeyMappingsEvent event) {
        event.register(BAJAR);
        event.register(RECARGAR);
    }
}
