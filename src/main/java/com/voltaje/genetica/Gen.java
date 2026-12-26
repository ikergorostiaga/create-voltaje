package com.voltaje.genetica;

import java.util.Locale;

import com.voltaje.Voltaje;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * Lo que un bicho aporta a la mezcla. Cada gen da algo que la quimera hace siempre y un poder que se usa montado, con clic
 * izquierdo. Qué bicho lleva cada gen lo dicen las etiquetas {@code voltaje:gen/...}, así que valen también los de otros mods.
 */
public enum Gen {

    ALAS("Alas", 0xBFD8F2, "Vuela: mantén el salto para subir y planea hacia donde miras", "Vendaval", "Una ráfaga que empuja lo que tienes delante", 50, true),
    TELETRANSPORTE("Portal", 0xC05CF0, "Nunca recibe daño de los proyectiles", "Teletransporte", "Aparece donde miras, hasta a 24 bloques", 40, false),
    EXPLOSIVO("Explosivo", 0x6FD85A, "Las explosiones no le hacen nada", "Estallido", "Una explosión que no rompe bloques ni te hace daño", 80, true),
    FUEGO("Fuego", 0xFF8A2A, "No arde y camina por encima de la lava; a ti tampoco te quema", "Llamarada", "Echa fuego por la boca", 40, true),
    HIELO("Hielo", 0x9FE8FF, "Hiela el agua que pisa", "Ventisca", "Congela y frena lo que tienes delante", 40, true),
    SONICO("Sónico", 0x2FB8B0, "Nota a los monstruos cercanos y te los marca", "Estampido sónico", "Un golpe de sonido que lo atraviesa todo", 90, true),
    VENENO("Veneno", 0x7FBF3F, "Sus mordiscos envenenan y a ti no te afecta el veneno", "Escupitajo", "Deja una nube de veneno donde miras", 70, true),
    TIRADOR("Tirador", 0xD8D2C0, "Dispara de lejos cuando va por su cuenta", "Andanada", "Cinco flechas a la vez", 40, true),
    TREPAR("Trepador", 0x8C5A5A, "Sube por las paredes", "Telaraña", "Deja pegado a lo que apuntas", 50, true),
    ACUATICO("Acuático", 0x4F9FE8, "Nada muy rápido y debajo del agua respiras", "Chorro", "Un chorro de agua que empuja y apaga el fuego", 30, true),
    SALTO("Salto", 0xE8C48A, "Salta muchísimo y no se hace daño al caer", "Gran salto", "Sale disparada hacia donde miras", 50, false),
    BODEGA("Bodega", 0xC8965A, "Lleva 27 huecos: agachado y clic derecho", "Imán", "Recoge lo que hay en el suelo cerca", 40, false),
    FUERZA("Fuerza", 0xB8B8B8, "El doble de vida y de daño", "Terremoto", "Golpea el suelo y lanza por los aires lo de alrededor", 70, true),
    VELOCIDAD("Velocidad", 0xF2D24A, "Corre casi el doble", "Embestida", "Una carrera que se lleva todo por delante", 50, false),
    GRANJA("Granja", 0x8FD86A, "Cada pocos minutos deja lo que daría en la granja", "Primavera", "Hace crecer las plantas de alrededor", 100, false);

    public final String nombre, pasivo, poder, detalle;
    public final int color, espera;
    /** Si cuando va por su cuenta usa el poder contra lo que ataca. */
    public final boolean ataca;
    public final TagKey<EntityType<?>> etiqueta;

    Gen(String nombre, int color, String pasivo, String poder, String detalle, int espera, boolean ataca) {
        this.nombre = nombre;
        this.color = color;
        this.pasivo = pasivo;
        this.poder = poder;
        this.detalle = detalle;
        this.espera = espera;
        this.ataca = ataca;
        this.etiqueta = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "gen/" + id()));
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** El gen de ese bicho. A los que no están en ninguna lista les toca uno según lo que son. */
    public static Gen de(EntityType<?> tipo) {
        for (Gen g : values())
            if (tipo.is(g.etiqueta))
                return g;
        MobCategory c = tipo.getCategory();
        return c == MobCategory.MONSTER || c == MobCategory.MISC ? FUERZA : c == MobCategory.CREATURE ? GRANJA : c == MobCategory.AMBIENT ? ALAS : ACUATICO;
    }
}
