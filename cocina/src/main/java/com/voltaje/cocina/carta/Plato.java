package com.voltaje.cocina.carta;

import java.util.List;
import java.util.function.Consumer;

import com.voltaje.cocina.efecto.Efectos;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

/** Los diecisiete platos de la carta: dónde se hacen, qué llevan, lo que cuestan y lo que te pasa al comerlos. */
public enum Plato {

    ENSALADA("ensalada", "Ensalada de la huerta", Puesto.ENCIMERA, 0, 3, 6, 0.8f, "Te quita todo lo malo y te cura", e -> {
        e.da(MobEffects.REGENERATION, 20, 1);
    }, "lechuga_troceada", "tomate_rodajas", "cebolla_picada"),
    HAMBURGUESA("hamburguesa", "Hamburguesa XXL", Puesto.ENCIMERA, 0, 9, 12, 1f, "Te hace gigante: el doble de alto, más fuerza y más alcance", e -> {
        e.da(Efectos.GIGANTE, 60, 0);
    }, "pan_cortado", "carne_burger", "queso_lonchas", "lechuga_troceada", "tomate_rodajas"),
    TACOS("tacos", "Tacos de obra", Puesto.ENCIMERA, 0, 7, 9, 0.9f, "Picas y pegas mucho más deprisa", e -> {
        e.da(MobEffects.DIG_SPEED, 150, 2);
        e.da(MobEffects.DAMAGE_BOOST, 150, 0);
    }, "masa_estirada", "carne_burger", "lechuga_troceada", "tomate_rodajas"),
    SUSHI("sushi", "Sushi", Puesto.ENCIMERA, 0, 6, 7, 0.9f, "Respiras bajo el agua y nadas como un delfín", e -> {
        e.da(MobEffects.WATER_BREATHING, 240, 0);
        e.da(MobEffects.DOLPHINS_GRACE, 240, 0);
    }, "arroz", "filete_pescado", "minecraft:dried_kelp"),
    HELADO("helado", "Helado polar", Puesto.ENCIMERA, 0, 5, 5, 0.6f, "El agua se congela a tu paso y los monstruos de cerca se quedan tiesos", e -> {
        e.da(Efectos.HELADOR, 90, 0);
    }, "minecraft:snowball", "minecraft:sugar", "minecraft:sweet_berries"),

    TORTILLA("tortilla", "Tortilla de patatas", Puesto.SARTEN, 200, 5, 10, 1.1f, "Con cebolla. Corazones de más durante un buen rato", e -> {
        e.da(MobEffects.ABSORPTION, 180, 2);
    }, "patatas_cortadas", "cebolla_picada", "minecraft:egg"),
    PAELLA("paella", "Paella", Puesto.SARTEN, 300, 10, 14, 1.2f, "Resistencia y fuerza para toda la tarde", e -> {
        e.da(MobEffects.DAMAGE_RESISTANCE, 180, 1);
        e.da(MobEffects.DAMAGE_BOOST, 180, 1);
    }, "arroz", "tomate_rodajas", "filete_pescado", "minecraft:chicken"),

    PULPO("pulpo", "Pulpo a la gallega", Puesto.OLLA, 260, 9, 8, 0.9f, "Te salen ventosas: trepas por las paredes", e -> {
        e.da(Efectos.TREPA, 90, 0);
    }, "tentaculo", "patatas_cortadas", "minecraft:beetroot"),
    CREMA("crema_setas", "Crema de setas brillantes", Puesto.OLLA, 220, 6, 8, 0.8f, "Ves a oscuras, y a los monstruos a través de las paredes", e -> {
        e.da(MobEffects.NIGHT_VISION, 180, 0);
        e.da(Efectos.ECO, 180, 0);
    }, "minecraft:brown_mushroom", "minecraft:red_mushroom", "minecraft:glow_berries"),
    CURRY("curry", "Curry de blaze", Puesto.OLLA, 280, 11, 10, 0.9f, "Escupes fuego mientras vas agachado", e -> {
        e.da(Efectos.ALIENTO, 45, 0);
        e.da(MobEffects.FIRE_RESISTANCE, 60, 0);
    }, "arroz", "cebolla_picada", "minecraft:chicken", "minecraft:blaze_powder"),
    COCIDO("cocido", "Cocido explosivo", Puesto.OLLA, 300, 8, 11, 1f, "Gases a propulsión: salta otra vez en el aire", e -> {
        e.da(Efectos.GASES, 60, 0);
    }, "patatas_cortadas", "minecraft:carrot", "minecraft:porkchop", "minecraft:gunpowder"),

    PATATAS("patatas_fritas", "Patatas fritas", Puesto.FREIDORA, 140, 3, 6, 0.6f, "Corres mucho más", e -> {
        e.da(MobEffects.MOVEMENT_SPEED, 120, 1);
    }, "patatas_cortadas"),
    CHURROS("churros", "Churros con chocolate", Puesto.FREIDORA, 180, 5, 7, 0.6f, "Saltas tres bloques y no te haces daño al caer", e -> {
        e.da(MobEffects.JUMP, 120, 3);
        e.da(MobEffects.SLOW_FALLING, 30, 0);
    }, "masa_estirada", "minecraft:sugar", "minecraft:cocoa_beans"),
    ALITAS("alitas", "Alitas voladoras", Puesto.FREIDORA, 260, 14, 8, 0.8f, "Vuelas de verdad. Aterriza antes de que se acabe", e -> {
        e.da(Efectos.VOLAR, 40, 0);
        e.da(MobEffects.SLOW_FALLING, 50, 0);
    }, "minecraft:chicken", "minecraft:phantom_membrane", "minecraft:honey_bottle"),

    PIZZA("pizza", "Pizza", Puesto.HORNO, 240, 7, 11, 1f, "Te curas solo y tienes más vida", e -> {
        e.da(MobEffects.REGENERATION, 40, 0);
        e.da(MobEffects.HEALTH_BOOST, 180, 1);
    }, "masa_estirada", "tomate_rodajas", "queso_lonchas"),
    TARTA("tarta_tesla", "Tarta Tesla", Puesto.HORNO, 280, 11, 8, 0.7f, "Tus golpes sueltan rayos que saltan de un enemigo a otro", e -> {
        e.da(Efectos.ELECTRICO, 90, 0);
    }, "minecraft:egg", "minecraft:sugar", "minecraft:wheat", "minecraft:amethyst_shard"),
    MACARONS("macarons", "Macarons encogedores", Puesto.HORNO, 200, 8, 5, 0.6f, "Te quedas del tamaño de una gallina: cabes por cualquier hueco", e -> {
        e.da(Efectos.DIMINUTO, 60, 0);
    }, "minecraft:egg", "minecraft:sugar", "minecraft:chorus_fruit");

    /** A quién se le dan los efectos: segundos y nivel (0 es el I). */
    public interface Come {
        void da(Holder<MobEffect> efecto, int segundos, int nivel);
    }

    public final String id, nombre, hace;
    public final Puesto puesto;
    /** Lo que tarda en estar en su punto, en ticks. */
    public final int tarda;
    /** Lo que paga un cliente, en esmeraldas, si está bien hecho. */
    public final int precio;
    public final int llena;
    public final float sacia;
    public final Consumer<Come> efecto;
    public final List<Ing> lleva;

    Plato(String id, String nombre, Puesto puesto, int tarda, int precio, int llena, float sacia, String hace, Consumer<Come> efecto, String... lleva) {
        this.id = id;
        this.nombre = nombre;
        this.puesto = puesto;
        this.tarda = tarda;
        this.precio = precio;
        this.llena = llena;
        this.sacia = sacia;
        this.hace = hace;
        this.efecto = efecto;
        this.lleva = List.of(lleva).stream().map(Ing::new).toList();
    }

    public static final Plato[] TODOS = values();

    public static Plato num(int i) {
        return TODOS[Math.floorMod(i, TODOS.length)];
    }

    /** El plato hecho, con sus estrellas (de 1 a 3). */
    public ItemStack hecho(int estrellas) {
        ItemStack s = new ItemStack(Ing.objeto(id));
        PlatoItem.estrellas(s, estrellas);
        return s;
    }

    /** Lo que paga un cliente por él según cómo esté. */
    public int vale(int estrellas) {
        return Math.max(1, Math.round(precio * (estrellas >= 3 ? 1.4f : estrellas == 2 ? 1 : 0.5f)));
    }
}
