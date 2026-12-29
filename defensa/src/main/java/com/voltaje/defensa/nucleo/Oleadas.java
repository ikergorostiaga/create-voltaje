package com.voltaje.defensa.nucleo;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.defensa.mar.PirataEntity;
import com.voltaje.defensa.mar.Mar;
import com.voltaje.defensa.mar.BarcoPirataEntity;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.asalto.AsaltoEntity;
import com.voltaje.defensa.asalto.TitanEntity;
import com.voltaje.defensa.ovni.NaveNodrizaEntity;
import com.voltaje.defensa.ovni.OvniEntity;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/** Qué enemigos trae cada oleada y con qué equipo. */
public final class Oleadas {

    /** Dónde guarda cada enemigo la posición del núcleo que ataca. */
    public static final String ETIQUETA = "NucleoDefensa";
    /** Cada cuántas oleadas viene el jefe. */
    public static final int CADA_JEFE = 5;
    private static final int MAXIMO = 40;

    /** Los jefes. Cada uno es un bit, porque en las oleadas altas vienen varios juntos. */
    public static final int COLOSO = 1, DIRIGIBLE = 2, GUSANO = 4, TITAN = 8, NODRIZA = 16, GALEON = 32;
    /** Desde qué oleada viene la nave nodriza en las invasiones ovni. */
    public static final int DESDE_NODRIZA = 8, DESDE_GALEON = 8;
    /** A qué distancia del núcleo aparecen los barcos: si no hay mar por ahí, no hay noche pirata. */
    public static final double MAR_CERCA = 24, MAR_LEJOS = 66;

    /** Los tipos de enemigo: desde qué oleada salen y cuánto salen (cuanto más peso, más). Los últimos, solo en la invasión ovni y en la noche pirata. */
    public enum Enemigo {
        ZOMBI("Zombis", 1, 10),
        ESQUELETO("Arqueros", 2, 6),
        ARANA("Arañas", 3, 4),
        ZAPADOR("Zapadores (creepers que vuelan los muros)", 4, 3),
        PHANTOM("Phantoms (por el aire)", 5, 2),
        BRUJA("Brujas", 6, 2),
        MEDICO("Médicos (curan a los demás)", 6, 1),
        TALADRADOR("Taladradores (abren agujeros en los muros)", 7, 2),
        VINDICADOR("Vindicadores", 8, 3),
        SABOTEADOR("Saboteadores (apagan las torretas)", 8, 1),
        PARACAIDISTA("Paracaidistas (caen dentro de la base y disparan)", 8, 2),
        ESCUDERO("Escuderos (su burbuja para los disparos)", 9, 1),
        MARCIANO("Marcianos (bajan por un rayo y disparan plasma)", 1, 7),
        CAZA_OVNI("Cazas (platillos muy rápidos: su plasma apaga las torretas)", 1, 4),
        ABDUCTOR("Abductores (bajan marcianos y se llevan a los animales)", 3, 2),
        PIRATA_SABLE("Piratas (los lanzan desde los barcos)", 1, 6),
        PIRATA_TRABUCO("Piratas con trabuco (de cerca, mucho cuidado)", 1, 4),
        BALANDRA("Balandras (barcos rápidos con tres cañones por banda)", 1, 1);

        public final String nombre;
        public final int desde, peso;

        Enemigo(String nombre, int desde, int peso) {
            this.nombre = nombre;
            this.desde = desde;
            this.peso = peso;
        }

        /** En qué noche salen: en la normal valen para todas las que no tienen enemigos propios. */
        Noche noche() {
            return ordinal() >= PIRATA_SABLE.ordinal() ? Noche.PIRATAS : ordinal() >= MARCIANO.ordinal() ? Noche.OVNIS : Noche.NORMAL;
        }

        EntityType<? extends Mob> tipo() {
            return switch (this) {
                case ZOMBI -> EntityType.ZOMBIE;
                case ESQUELETO -> EntityType.SKELETON;
                case ARANA -> EntityType.SPIDER;
                case ZAPADOR -> EntityType.CREEPER;
                case PHANTOM -> EntityType.PHANTOM;
                case BRUJA -> EntityType.WITCH;
                case TALADRADOR -> DefensaRegistro.TALADRADOR.get();
                case ESCUDERO -> DefensaRegistro.ESCUDERO.get();
                case VINDICADOR -> EntityType.VINDICATOR;
                case MEDICO -> DefensaRegistro.MEDICO.get();
                case SABOTEADOR -> DefensaRegistro.SABOTEADOR.get();
                case PARACAIDISTA -> DefensaRegistro.ASALTO.get();
                case MARCIANO -> DefensaRegistro.MARCIANO.get();
                case CAZA_OVNI, ABDUCTOR -> DefensaRegistro.OVNI.get();
                case PIRATA_SABLE, PIRATA_TRABUCO -> DefensaRegistro.PIRATA.get();
                case BALANDRA -> DefensaRegistro.BALANDRA.get();
            };
        }
    }

    private Oleadas() {
    }

    public static int cuantos(int oleada, Dificultad dificultad, Noche noche) {
        return Math.max(2, Math.round(Math.min(MAXIMO, 4 + 2 * oleada) * dificultad.enemigos * noche.enemigos));
    }

    public static boolean hayJefe(int oleada) {
        return oleada % CADA_JEFE == 0;
    }

    /**
     * Qué jefes vienen: el Coloso en la 5, el Dirigible en la 10 y el Gusano en la 15. Después se juntan: los dos primeros en
     * la 20, el Coloso y el Gusano en la 25, y en la 30 llega el Titán. A partir de ahí se turnan los tres a la vez y el Titán.
     */
    public static int jefes(int oleada, Noche noche) {
        // en la invasión ovni manda la nave nodriza: los demás jefes se quedan en casa
        if (noche == Noche.OVNIS)
            return oleada >= DESDE_NODRIZA ? NODRIZA : 0;
        if (noche == Noche.PIRATAS)
            return oleada >= DESDE_GALEON ? GALEON : 0;
        if (!hayJefe(oleada))
            return 0;
        return switch (oleada / CADA_JEFE) {
            case 1 -> COLOSO;
            case 2 -> DIRIGIBLE;
            case 3 -> GUSANO;
            case 4 -> COLOSO | DIRIGIBLE;
            case 5 -> COLOSO | GUSANO;
            case 6 -> TITAN;
            default -> oleada / CADA_JEFE % 2 == 0 ? TITAN | COLOSO : COLOSO | DIRIGIBLE | GUSANO;
        };
    }

    /** Todos los que vienen en esa oleada, con los jefes. */
    public static int total(int oleada, Dificultad dificultad, Noche noche) {
        return cuantos(oleada, dificultad, noche) + Integer.bitCount(jefes(oleada, noche));
    }

    /** Si es uno de los jefes: a esos no se les congela ni se les arrastra. */
    public static boolean esJefe(LivingEntity e) {
        return e instanceof ColosoEntity || e instanceof DirigibleEntity || e instanceof GusanoEntity || e instanceof TitanEntity || e instanceof NaveNodrizaEntity || e instanceof BarcoPirataEntity;
    }

    public static String nombreJefes(int jefes) {
        List<String> l = new ArrayList<>();
        if ((jefes & COLOSO) != 0)
            l.add("un Coloso de asedio");
        if ((jefes & DIRIGIBLE) != 0)
            l.add("un Dirigible de guerra");
        if ((jefes & GUSANO) != 0)
            l.add("un Gusano de acero");
        if ((jefes & TITAN) != 0)
            l.add("el TITÁN");
        if ((jefes & NODRIZA) != 0)
            l.add("la NAVE NODRIZA");
        if ((jefes & GALEON) != 0)
            l.add("el GALEÓN PIRATA");
        return l.size() < 2 ? String.join("", l) : String.join(", ", l.subList(0, l.size() - 1)) + " y " + l.get(l.size() - 1);
    }

    /** Los tipos que pueden salir en esa oleada. */
    public static List<Enemigo> tipos(int oleada, Noche noche) {
        List<Enemigo> l = new ArrayList<>();
        for (Enemigo e : Enemigo.values())
            if (oleada >= e.desde && e.noche() == (noche.propia() ? noche : Noche.NORMAL))
                l.add(e);
        return l;
    }

    private static Enemigo elegir(int oleada, Noche noche, RandomSource azar) {
        List<Enemigo> l = tipos(oleada, noche);
        int total = l.stream().mapToInt(e -> e.peso).sum();
        int n = azar.nextInt(total);
        for (Enemigo e : l) {
            n -= e.peso;
            if (n < 0)
                return e;
        }
        return Enemigo.ZOMBI;
    }

    /** Crea un enemigo de esa oleada en ese sitio y lo manda contra el núcleo. */
    @Nullable
    public static Mob crear(ServerLevel level, BlockPos nucleo, BlockPos sitio, int oleada, Dificultad dificultad, Noche noche) {
        if (noche == Noche.PIRATAS)
            return crearPirata(level, nucleo, oleada, dificultad);
        Enemigo tipo = elegir(oleada, noche, level.random);
        Mob m = tipo.tipo().create(level);
        if (m == null)
            return null;
        BlockPos p = sitio;
        if (tipo == Enemigo.PHANTOM) // da vueltas encima del núcleo
            p = nucleo.offset(level.random.nextInt(21) - 10, 16, level.random.nextInt(21) - 10);
        if (tipo == Enemigo.PARACAIDISTA) // cae del cielo, por encima de los muros
            p = nucleo.offset(level.random.nextInt(25) - 12, 34 + level.random.nextInt(12), level.random.nextInt(25) - 12);
        if (tipo == Enemigo.MARCIANO) // baja por un rayo, fuera de los muros o dentro
            p = nucleo.offset(level.random.nextInt(33) - 16, 24 + level.random.nextInt(10), level.random.nextInt(33) - 16);
        if (m instanceof OvniEntity o) {
            o.setTipo(tipo == Enemigo.ABDUCTOR ? OvniEntity.ABDUCTOR : OvniEntity.CAZA);
            p = sitio.above(36);
        }
        m = soltar(level, m, nucleo, p, oleada, dificultad);
        if (m instanceof AsaltoEntity a)
            a.abrirParacaidas();
        return m;
    }

    /** El mar más cercano por donde pueden llegar los barcos, o null. */
    @Nullable
    public static Vec3 mar(ServerLevel level, BlockPos nucleo) {
        return Mar.entrada(level, nucleo.getCenter(), MAR_CERCA, MAR_LEJOS);
    }

    /** Primero llegan los barcos, y ellos van lanzando a los piratas. Si los hundes, vienen más. */
    @Nullable
    private static Mob crearPirata(ServerLevel level, BlockPos nucleo, int oleada, Dificultad dificultad) {
        List<BarcoPirataEntity> barcos = level.getEntitiesOfClass(BarcoPirataEntity.class, AABB.ofSize(nucleo.getCenter(), 200, 120, 200),
                b -> b.isAlive() && b.getPersistentData().contains(ETIQUETA) && b.getPersistentData().getLong(ETIQUETA) == nucleo.asLong());
        long balandras = barcos.stream().filter(b -> !b.clase().galeon()).count();
        if (barcos.isEmpty() || balandras < Math.min(3, 1 + oleada / 6) && level.random.nextInt(3) == 0) {
            Vec3 p = mar(level, nucleo);
            BarcoPirataEntity b = p == null ? null : DefensaRegistro.BALANDRA.get().create(level);
            return b == null ? null : soltarBarco(level, b, nucleo, p, oleada, dificultad);
        }
        PirataEntity m = DefensaRegistro.PIRATA.get().create(level);
        if (m == null)
            return null;
        m.setVariante(level.random.nextInt(5) < 2 ? PirataEntity.TRABUCO : PirataEntity.SABLE);
        fortalecer(m, oleada, dificultad.vida);
        m.setPersistenceRequired();
        m.setCanPickUpLoot(false);
        m.getPersistentData().putLong(ETIQUETA, nucleo.asLong());
        return barcos.get(level.random.nextInt(barcos.size())).lanzar(level, m, nucleo.getCenter()) ? m : null;
    }

    @Nullable
    private static Mob soltarBarco(ServerLevel level, BarcoPirataEntity b, BlockPos nucleo, Vec3 p, int oleada, Dificultad dificultad) {
        Mob m = soltar(level, b, nucleo, BlockPos.containing(p), oleada, dificultad);
        if (m != null) {
            Vec3 d = nucleo.getCenter().subtract(p);
            m.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
            level.playSound(null, p.x, p.y + 4, p.z, DefensaRegistro.SON_CAMPANA.get(), net.minecraft.sounds.SoundSource.HOSTILE, 5, 1);
        }
        return m;
    }

    @Nullable
    public static Mob crearJefe(ServerLevel level, BlockPos nucleo, BlockPos sitio, int oleada, Dificultad dificultad, int cual) {
        if (cual == GALEON) {
            Vec3 p = mar(level, nucleo);
            BarcoPirataEntity b = p == null ? null : DefensaRegistro.GALEON.get().create(level);
            return b == null ? null : soltarBarco(level, b, nucleo, p, oleada, dificultad);
        }
        Mob m = (cual == DIRIGIBLE ? DefensaRegistro.DIRIGIBLE : cual == GUSANO ? DefensaRegistro.GUSANO : cual == TITAN ? DefensaRegistro.TITAN
                : cual == NODRIZA ? DefensaRegistro.NAVE_NODRIZA : DefensaRegistro.COLOSO).get().create(level);
        // el dirigible llega por el aire, el gusano por debajo del suelo y la nodriza baja del cielo, justo encima
        return m == null ? null : soltar(level, m, nucleo, cual == DIRIGIBLE ? sitio.above(14) : cual == GUSANO ? sitio.below(6)
                : cual == NODRIZA ? nucleo.above(62) : sitio, oleada, dificultad);
    }

    /** Un paracaidista que salta del Dirigible. Si hay un núcleo en marcha cuenta para su oleada. */
    static void paracaidista(ServerLevel level, @Nullable NucleoBlockEntity nucleo, Vec3 sitio) {
        AsaltoEntity z = DefensaRegistro.ASALTO.get().create(level);
        if (z == null)
            return;
        z.moveTo(sitio.x, sitio.y, sitio.z, level.random.nextFloat() * 360, 0);
        z.setPersistenceRequired();
        z.setCanPickUpLoot(false);
        if (nucleo != null)
            z.getPersistentData().putLong(ETIQUETA, nucleo.getBlockPos().asLong());
        if (!level.addFreshEntity(z))
            return;
        z.abrirParacaidas();
        if (nucleo != null)
            nucleo.refuerzo(z);
    }

    @Nullable
    private static Mob soltar(ServerLevel level, Mob m, BlockPos nucleo, BlockPos p, int oleada, Dificultad dificultad) {
        m.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, level.random.nextFloat() * 360, 0);
        EventHooks.finalizeMobSpawn(m, level, level.getCurrentDifficultyAt(p), MobSpawnType.EVENT, null);
        if (m instanceof Zombie z)
            z.setBaby(false);
        if (m instanceof Creeper)
            m.setCustomName(Component.literal("Zapador"));
        equipar(m, oleada, level.random);
        fortalecer(m, oleada, dificultad.vida);
        m.setPersistenceRequired();
        m.setCanPickUpLoot(false);
        m.getPersistentData().putLong(ETIQUETA, nucleo.asLong());
        return level.addFreshEntity(m) ? m : null;
    }

    /** Más vida con cada oleada, y ven más lejos para encontrar el camino. */
    private static void fortalecer(Mob m, int oleada, float porDificultad) {
        AttributeInstance lejos = m.getAttribute(Attributes.FOLLOW_RANGE);
        if (lejos != null)
            lejos.setBaseValue(Math.max(lejos.getBaseValue(), 48));
        AttributeInstance vida = m.getAttribute(Attributes.MAX_HEALTH);
        double extra = (1 + Math.min(1.5, 0.06 * (oleada - 1))) * porDificultad - 1;
        if (vida != null && Math.abs(extra) > 0.001) {
            vida.addPermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "oleada"),
                    extra, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            m.setHealth(m.getMaxHealth());
        }
    }

    private static void equipar(Mob m, int oleada, RandomSource azar) {
        boolean zombi = m instanceof Zombie;
        if (!zombi && m.getType() != EntityType.SKELETON)
            return;
        // material: cuero, cota de malla, hierro y diamante según avanza
        Item[][] ropa = {
                { Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS },
                { Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS },
                { Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS },
                { Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS } };
        Item[] conjunto = ropa[Math.min(3, oleada / 5)];
        // casco siempre: así no arden si amanece a mitad de la oleada
        poner(m, EquipmentSlot.HEAD, conjunto[0]);
        float suerte = Math.min(0.9f, 0.1f * oleada);
        if (azar.nextFloat() < suerte)
            poner(m, EquipmentSlot.CHEST, conjunto[1]);
        if (azar.nextFloat() < suerte)
            poner(m, EquipmentSlot.LEGS, conjunto[2]);
        if (azar.nextFloat() < suerte)
            poner(m, EquipmentSlot.FEET, conjunto[3]);
        if (zombi && azar.nextFloat() < suerte)
            poner(m, EquipmentSlot.MAINHAND, oleada >= 12 ? Items.DIAMOND_AXE : oleada >= 6 ? Items.IRON_AXE : Items.STONE_SWORD);
    }

    /** El equipo no se cae al morir: si no, las oleadas serían una fábrica de armaduras. */
    private static void poner(Mob m, EquipmentSlot hueco, Item item) {
        m.setItemSlot(hueco, new ItemStack(item));
        m.setDropChance(hueco, 0f);
    }
}
