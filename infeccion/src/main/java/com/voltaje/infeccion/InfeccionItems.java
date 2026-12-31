package com.voltaje.infeccion;

import java.util.function.Supplier;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.infeccion.cura.BrazoItem;
import com.voltaje.infeccion.cura.EscanerItem;
import com.voltaje.infeccion.cura.GranadaItem;
import com.voltaje.infeccion.cura.HisopoItem;
import com.voltaje.infeccion.cura.JeringaItem;
import com.voltaje.infeccion.cura.MascaraItem;
import com.voltaje.infeccion.cura.MuestraItem;
import com.voltaje.infeccion.cura.PulverizadorItem;
import com.voltaje.infeccion.cura.VialItem;
import com.voltaje.infeccion.item.BolaItem;
import com.voltaje.infeccion.item.TextoItem;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class InfeccionItems {

    /** Los cascos que no dejan pasar las esporas: el del traje antirradiación y los espaciales. */
    public static final TagKey<Item> TAPA_LA_BOCA = TagKey.create(Registries.ITEM, VoltajeInfeccion.rl("tapa_la_boca"));

    // ---- lo que se les coge
    public static final ItemEntry<HisopoItem> HISOPO = VoltajeInfeccion.REGISTRATE.item("kit_muestras", HisopoItem::new).properties(p -> p.stacksTo(16)).register();
    public static final ItemEntry<MuestraItem> MUESTRA = VoltajeInfeccion.REGISTRATE.item("muestra_virus", MuestraItem::new).properties(p -> p.stacksTo(16)).register();
    public static final ItemEntry<BolaItem> TEJIDO = VoltajeInfeccion.REGISTRATE.item("tejido_infectado", p -> new BolaItem(p, "Lo sueltan los infectados y la biomasa", "Se puede comer, pero contagia"))
            .properties(p -> p.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.1f).alwaysEdible().build())).register();
    public static final ItemEntry<TextoItem> BOLA_ESPORAS = VoltajeInfeccion.REGISTRATE.item("bola_esporas", p -> new TextoItem(p, "Lo que llevan dentro las pústulas y los hinchados")).register();
    public static final ItemEntry<TextoItem> MASA = VoltajeInfeccion.REGISTRATE.item("masa_mutante", p -> new TextoItem(p, "La suelta el Mutante. Con ella el Biorreactor", "hace la cura concentrada"))
            .properties(p -> p.rarity(Rarity.RARE)).register();
    public static final ItemEntry<TextoItem> CORAZON_CERO = VoltajeInfeccion.REGISTRATE.item("corazon_cero", p -> new TextoItem(p, "Lo que queda del Paciente Cero. Todavía late", "Con él se fabrica el Brazo mutante"))
            .properties(p -> p.rarity(Rarity.EPIC).fireResistant()).register();

    // ---- la cura
    public static final ItemEntry<TextoItem> ANTICUERPOS = VoltajeInfeccion.REGISTRATE.item("anticuerpos", p -> new TextoItem(p, "Salen de la Centrifugadora", "El Biorreactor los convierte en medicinas")).register();
    public static final ItemEntry<TextoItem> FORMULA = VoltajeInfeccion.REGISTRATE.item("formula_cura", p -> new TextoItem(p, "Las cuatro cepas, descifradas", "Va dentro del Biorreactor, y no se gasta"))
            .properties(p -> p.stacksTo(1).rarity(Rarity.UNCOMMON)).register();
    public static final ItemEntry<JeringaItem> ANTIVIRAL = jeringa("antiviral", JeringaItem.Dosis.ANTIVIRAL, Rarity.COMMON);
    public static final ItemEntry<JeringaItem> CURA = jeringa("cura", JeringaItem.Dosis.CURA, Rarity.UNCOMMON);
    public static final ItemEntry<JeringaItem> VACUNA = jeringa("vacuna", JeringaItem.Dosis.VACUNA, Rarity.RARE);
    public static final ItemEntry<JeringaItem> CONCENTRADA = jeringa("cura_concentrada", JeringaItem.Dosis.CONCENTRADA, Rarity.EPIC);
    public static final ItemEntry<GranadaItem> GRANADA = VoltajeInfeccion.REGISTRATE.item("granada_cura", GranadaItem::new).properties(p -> p.stacksTo(16)).register();

    // ---- lo que se lleva encima
    public static final ItemEntry<MascaraItem> MASCARA = VoltajeInfeccion.REGISTRATE.item("mascara_gas", MascaraItem::new).register();
    public static final ItemEntry<EscanerItem> ESCANER = VoltajeInfeccion.REGISTRATE.item("escaner_biologico", EscanerItem::new).register();
    public static final ItemEntry<PulverizadorItem> PULVERIZADOR = VoltajeInfeccion.REGISTRATE.item("pulverizador_cura", PulverizadorItem::new).register();
    public static final ItemEntry<BrazoItem> BRAZO = VoltajeInfeccion.REGISTRATE.item("brazo_mutante", BrazoItem::new).properties(p -> p.rarity(Rarity.EPIC)).register();
    public static final ItemEntry<VialItem> VIAL = VoltajeInfeccion.REGISTRATE.item("vial_mutante", VialItem::new).properties(p -> p.stacksTo(1).rarity(Rarity.RARE)).register();

    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_INFECTADO = huevo("infectado", InfeccionRegistro.INFECTADO, 0x6E7A5C, 0xB8322E);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_BESTIA = huevo("bestia", InfeccionRegistro.BESTIA, 0x6B4A3E, 0xE0A83A);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_TREPADOR = huevo("trepador", InfeccionRegistro.TREPADOR, 0x8E2F3E, 0xF0C0B0);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_HINCHADO = huevo("hinchado", InfeccionRegistro.HINCHADO, 0x7E8A54, 0x9CF070);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_MUTANTE = huevo("mutante", InfeccionRegistro.MUTANTE, 0x4E1E2A, 0xB04AE0);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_CERO = huevo("paciente_cero", InfeccionRegistro.CERO, 0x2A0E14, 0xFF5A30);

    private static ItemEntry<JeringaItem> jeringa(String id, JeringaItem.Dosis d, Rarity r) {
        return VoltajeInfeccion.REGISTRATE.item(id, p -> new JeringaItem(p, d)).properties(p -> p.stacksTo(16).rarity(r)).register();
    }

    private static ItemEntry<DeferredSpawnEggItem> huevo(String bicho, Supplier<? extends EntityType<? extends Mob>> tipo, int fondo, int manchas) {
        return VoltajeInfeccion.REGISTRATE.<DeferredSpawnEggItem>item(bicho + "_spawn_egg", p -> new DeferredSpawnEggItem(tipo, fondo, manchas, p)).register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
