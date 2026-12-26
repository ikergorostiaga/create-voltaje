package com.voltaje.genetica;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.entity.EntityType;

/**
 * Las medidas de un cuerpo, en bloques, para sentarse encima y colocar las piezas de cada gen: lo que mide, a qué altura queda la
 * espalda, cuánto tiene de ancho (la mitad) y dónde caen los hombros (hacia delante es positivo). {@code dibujo} es lo que agranda
 * su dibujo el juego.
 */
public record Cuerpo(float ancho, float alto, float espalda, float medio, float hombros, float dibujo, float vida, float dano, float velocidad) {

    private static final Map<EntityType<?>, Cuerpo> TODOS = new HashMap<>();

    static {
        pon(EntityType.WOLF, 0.6f, 0.85f, 0.81f, 0.21f, 0.1f, 1, 24, 5, 0.30f);
        pon(EntityType.CAT, 0.6f, 0.7f, 0.5f, 0.12f, 0.25f, 0.8f, 16, 4, 0.32f);
        pon(EntityType.OCELOT, 0.6f, 0.7f, 0.62f, 0.13f, 0.3f, 1, 16, 4, 0.33f);
        pon(EntityType.FOX, 0.6f, 0.7f, 0.66f, 0.19f, 0.05f, 1, 18, 4, 0.31f);
        pon(EntityType.RABBIT, 0.4f, 0.5f, 0.42f, 0.13f, 0, 1, 10, 3, 0.30f);
        pon(EntityType.CHICKEN, 0.4f, 0.7f, 0.69f, 0.2f, 0, 1, 12, 3, 0.27f);
        pon(EntityType.PIG, 0.9f, 0.9f, 0.88f, 0.31f, 0.2f, 1, 24, 4, 0.26f);
        pon(EntityType.COW, 0.9f, 1.4f, 1.38f, 0.38f, 0.3f, 1, 30, 5, 0.24f);
        pon(EntityType.MOOSHROOM, 0.9f, 1.4f, 1.38f, 0.38f, 0.3f, 1, 30, 5, 0.24f);
        pon(EntityType.SHEEP, 0.9f, 1.3f, 1.13f, 0.25f, 0.25f, 1, 24, 4, 0.25f);
        pon(EntityType.GOAT, 0.9f, 1.3f, 1.13f, 0.34f, 0.2f, 1, 26, 6, 0.27f);
        pon(EntityType.HORSE, 1.3965f, 1.6f, 1.44f, 0.34f, 0.35f, 1.1f, 34, 5, 0.30f);
        pon(EntityType.ZOMBIE_HORSE, 1.3965f, 1.6f, 1.31f, 0.31f, 0.3f, 1, 36, 6, 0.28f);
        pon(EntityType.SKELETON_HORSE, 1.3965f, 1.6f, 1.31f, 0.31f, 0.3f, 1, 30, 6, 0.32f);
        pon(EntityType.DONKEY, 1.3965f, 1.5f, 1.14f, 0.28f, 0.25f, 0.87f, 34, 4, 0.26f);
        pon(EntityType.MULE, 1.3965f, 1.6f, 1.2f, 0.29f, 0.25f, 0.92f, 34, 4, 0.27f);
        pon(EntityType.LLAMA, 0.9f, 1.87f, 1.38f, 0.38f, 0.3f, 1, 30, 4, 0.26f);
        pon(EntityType.TRADER_LLAMA, 0.9f, 1.87f, 1.38f, 0.38f, 0.3f, 1, 30, 4, 0.26f);
        pon(EntityType.CAMEL, 1.7f, 2.375f, 2.1f, 0.47f, 0.4f, 1, 44, 5, 0.25f);
        pon(EntityType.POLAR_BEAR, 1.4f, 1.4f, 1.43f, 0.5f, 0.35f, 1.2f, 44, 8, 0.27f);
        pon(EntityType.PANDA, 1.3f, 1.25f, 1.28f, 0.6f, 0.2f, 1, 36, 7, 0.23f);
        pon(EntityType.TURTLE, 1.2f, 0.4f, 0.5f, 0.6f, 0, 1, 40, 4, 0.2f);
        pon(EntityType.FROG, 0.5f, 0.5f, 0.45f, 0.2f, 0, 1, 14, 3, 0.27f);
        pon(EntityType.AXOLOTL, 0.75f, 0.42f, 0.32f, 0.25f, 0.1f, 1, 18, 4, 0.24f);
        pon(EntityType.ARMADILLO, 0.7f, 0.65f, 0.6f, 0.25f, 0, 1, 26, 4, 0.24f);
        pon(EntityType.SNIFFER, 1.9f, 1.75f, 1.7f, 0.78f, 0.4f, 1, 50, 6, 0.21f);
        pon(EntityType.STRIDER, 0.9f, 1.7f, 1.8f, 0.5f, 0, 1, 30, 4, 0.26f);
        pon(EntityType.SPIDER, 1.4f, 0.9f, 0.8f, 0.31f, -0.3f, 1, 24, 6, 0.31f);
        pon(EntityType.CAVE_SPIDER, 0.7f, 0.5f, 0.56f, 0.22f, -0.2f, 0.7f, 18, 5, 0.33f);
        pon(EntityType.HOGLIN, 1.3965f, 1.4f, 1.5f, 0.5f, 0.3f, 1, 46, 9, 0.27f);
        pon(EntityType.ZOGLIN, 1.3965f, 1.4f, 1.5f, 0.5f, 0.3f, 1, 46, 9, 0.27f);
        pon(EntityType.RAVAGER, 1.95f, 2.2f, 2.2f, 0.45f, 0.2f, 1, 60, 11, 0.25f);
        pon(EntityType.IRON_GOLEM, 1.4f, 2.7f, 2.06f, 0.56f, -0.1f, 1, 70, 12, 0.22f);
        pon(EntityType.CREEPER, 0.6f, 1.7f, 1.1f, 0.25f, -0.1f, 1, 24, 6, 0.27f);
        pon(EntityType.ZOMBIE, 0.6f, 1.95f, 1.45f, 0.25f, -0.13f, 1, 26, 5, 0.25f);
        pon(EntityType.ENDERMAN, 0.6f, 2.9f, 2.35f, 0.25f, -0.1f, 1, 40, 8, 0.3f);
        pon(EntityType.WITHER_SKELETON, 0.7f, 2.4f, 1.75f, 0.28f, -0.13f, 1.2f, 32, 7, 0.27f);
        pon(EntityType.SLIME, 0.52f, 0.52f, 0.5f, 0.25f, 0, 1, 18, 4, 0.25f);
        pon(EntityType.MAGMA_CUBE, 0.52f, 0.52f, 0.5f, 0.25f, 0, 1, 20, 5, 0.25f);
        pon(EntityType.WARDEN, 0.9f, 2.9f, 2.4f, 0.55f, -0.1f, 1, 80, 14, 0.25f);
    }

    private static void pon(EntityType<?> t, float ancho, float alto, float espalda, float medio, float hombros, float dibujo, float vida, float dano, float velocidad) {
        TODOS.put(t, new Cuerpo(ancho, alto, espalda, medio, hombros, dibujo, vida, dano, velocidad));
    }

    /** Las de ese bicho; si no está en la tabla, unas parecidas a su tamaño. */
    public static Cuerpo de(EntityType<?> t) {
        Cuerpo c = TODOS.get(t);
        if (c != null)
            return c;
        float a = t.getWidth(), h = t.getHeight(), v = Math.max(12, Math.min(60, a * a * h * 22 + 10));
        return new Cuerpo(a, h, h * 0.85f, a * 0.35f, 0, 1, v, 3 + v / 8, 0.26f);
    }

    /** Cuánto se agranda (o se encoge) para llevarte encima o para ser una mascota. */
    public float escala(boolean montura) {
        return montura ? Math.max(1, Math.min(4, Math.max(1.15f / espalda, 0.3f / medio))) : Math.min(1, 1.1f / alto);
    }
}
