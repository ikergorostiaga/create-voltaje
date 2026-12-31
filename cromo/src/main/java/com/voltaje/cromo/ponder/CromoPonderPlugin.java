package com.voltaje.cromo.ponder;

import java.util.ArrayList;
import java.util.List;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.cromo.CromoBlocks;
import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.ciber.CiberBlocks;
import com.voltaje.cromo.ciber.CiberItems;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.ciudad.CiudadBlocks;
import com.voltaje.cromo.ciudad.CiudadItems;
import com.voltaje.cromo.cuerpo.Implante;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Cromo (mantén la W sobre un objeto). Estructuras en assets/voltaje_cromo/ponder/*.nbt */
public class CromoPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajeCromo.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);
        List<ItemProviderEntry<?, ?>> implantes = new ArrayList<>(CromoItems.IMPLANTES.values());
        h.forComponents(CromoBlocks.SILLON)
                .addStoryBoard("sillon_operaciones", CromoPonderScenes::sillon);
        h.forComponents(CromoItems.IMPLANTES.get(Implante.PIERNAS_TITANIO), CromoItems.IMPLANTES.get(Implante.PIERNAS_RESORTE))
                .addStoryBoard("piernas_titanio", CromoPonderScenes::piernas);
        h.forComponents(CromoItems.IMPLANTES.get(Implante.CUCHILLAS_MANTIS), CromoItems.IMPLANTES.get(Implante.BRAZOS_GORILA), CromoItems.IMPLANTES.get(Implante.LATIGO_ENERGIA),
                CromoItems.IMPLANTES.get(Implante.LANZAMISILES))
                .addStoryBoard("armas_brazos", CromoPonderScenes::brazos);
        h.forComponents(CromoItems.IMPLANTES.get(Implante.ACELERADOR), CromoItems.IMPLANTES.get(Implante.BERSERKER), CromoItems.IMPLANTES.get(Implante.CUBIERTA_HACKEO))
                .addStoryBoard("cerebro", CromoPonderScenes::cerebro);
        h.forComponents(CromoItems.INHIBIDOR)
                .addStoryBoard("vivir_con_cromo", CromoPonderScenes::psicosis);
        h.forComponents(CromoItems.MOTO)
                .addStoryBoard("moto_neon", CromoPonderScenes::motoNeon);
        h.forComponents(CromoItems.CONTACTO, CromoItems.CONTRATO, CromoItems.PISTOLA, CromoItems.KATANA)
                .addStoryBoard("vivir_con_cromo", CromoPonderScenes::calle);
        h.forComponents(CiudadItems.TELEFONO, CiudadItems.CREDITO, CiudadItems.PAQUETE, CiudadItems.CHIP_DATOS, CiudadBlocks.CAJERO, CiudadBlocks.CAJA)
                .addStoryBoard("ciudad_neon", CromoPonderScenes::ciudad)
                .addStoryBoard("aerocoche", CromoPonderScenes::aerocoche);
        h.forComponents(CiudadItems.AEROCOCHE)
                .addStoryBoard("aerocoche", CromoPonderScenes::aerocoche)
                .addStoryBoard("ciudad_neon", CromoPonderScenes::ciudad);
        h.forComponents(CiberBlocks.SILLON, CiberItems.CUBIERTA)
                .addStoryBoard("sillon_inmersion", CromoPonderScenes::inmersion)
                .addStoryBoard("servidor_red", CromoPonderScenes::servidor);
        List<ItemProviderEntry<?, ?>> programas = new ArrayList<>(CiberItems.PROGRAMAS.values());
        programas.add(CiberItems.DISCO);
        h.forComponents(programas)
                .addStoryBoard("servidor_red", CromoPonderScenes::servidor)
                .addStoryBoard("sillon_inmersion", CromoPonderScenes::inmersion);
        h.forComponents(implantes)
                .addStoryBoard("sillon_operaciones", CromoPonderScenes::sillon)
                .addStoryBoard("vivir_con_cromo", CromoPonderScenes::cuerpo)
                .addStoryBoard("calidades", CromoPonderScenes::calidades)
                .addStoryBoard("vivir_con_cromo", CromoPonderScenes::psicosis);
        h.forComponents(CromoItems.INYECTOR)
                .addStoryBoard("vivir_con_cromo", CromoPonderScenes::cuerpo);
        h.forComponents(CromoItems.FIRMWARE_RARO, CromoItems.FIRMWARE_LEGENDARIO)
                .addStoryBoard("calidades", CromoPonderScenes::calidades);
    }
}
