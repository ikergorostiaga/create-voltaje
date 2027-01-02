package com.voltaje.enjambre;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.voltaje.enjambre.ser.Ataque;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.CuerpoEventos;
import com.voltaje.enjambre.ser.Evolucion;
import com.voltaje.enjambre.ser.Forma;
import com.voltaje.enjambre.ser.Formas;
import com.voltaje.enjambre.ser.Habilidad;
import com.voltaje.enjambre.ser.Liquido;
import com.voltaje.enjambre.ser.Materia;
import com.voltaje.enjambre.ser.NubeEntity;
import com.voltaje.enjambre.ser.Ordenes;
import com.voltaje.enjambre.ser.Piel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Las pruebas de la segunda entrega: la piel, el charco, las criaturas, la nube y el segundo núcleo. Empiezan cuando acaba {@link PruebaEnjambre}. */
final class PruebaFormas {

    private static final BlockPos CAMPO = new BlockPos(2400, -60, 1270);
    private static int reloj = -1;
    private static FakePlayer p;
    private static Cuerpo c;
    private static final List<Mob> fila = new ArrayList<>();
    private static float antes;

    private PruebaFormas() {
    }

    private static Vec3 campo(double x, double z) {
        return CAMPO.getBottomCenter().add(x, 0, z);
    }

    private static void mirar(Vec3 desde, float yaw, float pitch) {
        p.moveTo(desde.x, desde.y, desde.z, yaw, pitch);
        p.setYHeadRot(yaw);
        p.setOnGround(true);
    }

    /** La masa que le quita un golpe. */
    private static float golpe(DamageSource s, float n) {
        c.masa = 200;
        var caja = new DamageContainer(s, n);
        var e = new LivingIncomingDamageEvent(p, caja);
        CuerpoEventos.alRecibir(e);
        if (!e.isCanceled()) {
            var d = new LivingDamageEvent.Pre(p, caja);
            d.setNewDamage(e.getAmount());
            CuerpoEventos.alDoler(d);
        }
        float quita = 200 - c.masa;
        c.masa = 200;
        return quita;
    }

    private static void aprende(Habilidad h, int nivel) {
        c.niveles[h.ordinal()] = nivel;
        c.avisar();
    }

    private static void limpiar() {
        fila.forEach(Entity::discard);
        fila.clear();
    }

    static void empezar(ServerLevel l) {
        p = FakePlayerFactory.get(l, new GameProfile(UUID.fromString("7d0e4c1a-5b6f-4f0a-8c1d-00000000a0e3"), "[Formas]"));
        p.getInventory().clearContent();
        c = Cuerpo.de(p);
        c.leer(new Cuerpo().guardar(true));
        fila.clear();
        mirar(campo(0, 0), 0, 0);
        Evolucion.convertir(p, c);
        c.forma = Cuerpo.FORMAR;
        for (Materia m : Materia.TODAS) {
            c.materias[m.ordinal()] = 100;
            c.vistas |= m.bit();
        }
        aprende(Habilidad.DENSIDAD, 5);
        c.masa = 200;
        reloj = 0;
    }

    static void tick(ServerLevel l) {
        if (reloj < 0)
            return;
        reloj++;
        p.tickCount++;
        CuerpoEventos.tick(p, c);
        switch (reloj) {
            case 10 -> pieles(l);
            case 90 -> {
                // con el segundo nivel se pone sola
                aprende(Habilidad.PIEL, 2);
                c.materias[Materia.NETHERITA.ordinal()] = 0;
                golpe(l.damageSources().lava(), 4);
                PruebaEnjambre.decir(l, c.lleva(Materia.FUEGO) && golpe(l.damageSources().lava(), 10) == 0, "se adapta sola a la lava, y deja de quemar (" + c.piel() + ")");
                golpe(l.damageSources().explosion(null, null), 4);
                PruebaEnjambre.decir(l, c.lleva(Materia.FUEGO), "pero no cambia dos veces seguidas");
                Ordenes.cumplir(p, Ordenes.PIEL, -1);
                PruebaEnjambre.decir(l, c.piel() == null, "y se la quita");
            }
            case 95 -> charco(l);
            case 100 -> todas(l);
            case 105 -> {
                aprende(Habilidad.COPIA, 1);
                copiar(l);
            }
            case 120 -> {
                // el dragón de mentira ya no está; el murciélago vuela
                boolean vuela = p.getAttributeValue(NeoForgeMod.CREATIVE_FLIGHT) > 0;
                PruebaEnjambre.decir(l, "minecraft:bat".equals(c.criatura) && vuela && p.getBbHeight() < 1, "hecho un murciélago vuela y mide poco (" + Math.round(p.getBbHeight() * 100) / 100.0 + ")");
                Ordenes.cumplir(p, Ordenes.CRIATURA, -1);
                PruebaEnjambre.decir(l, c.criatura.isEmpty() && p.getAttributeValue(NeoForgeMod.CREATIVE_FLIGHT) == 0 && p.getBbHeight() > 1.4, "y al volver a su cuerpo, no");
                c.masa = 200;
                mirar(campo(0, 0), 0, 0);
                PruebaEnjambre.decir(l, Formas.convertir(p, c, sabe("minecraft:blaze")) && c.masa < 200, "se convierte en un blaze, y gasta masa (" + c.masa + ")");
            }
            case 135 -> {
                int habia = bolas(l);
                Ordenes.cumplir(p, Ordenes.ATACAR, 0);
                PruebaEnjambre.decir(l, bolas(l) == habia + 3, "y lanza tres bolas de fuego (" + bolas(l) + ")");
                l.getEntitiesOfClass(SmallFireball.class, new AABB(CAMPO).inflate(20)).forEach(Entity::discard);
                PruebaEnjambre.decir(l, golpe(l.damageSources().inFire(), 10) == 0, "el fuego no le hace nada");
                // las muy grandes, con el segundo nivel
                PruebaEnjambre.decir(l, !Formas.convertir(p, c, sabe("minecraft:ravager")), "un devastador es demasiado grande todavía");
                aprende(Habilidad.COPIA, 2);
                PruebaEnjambre.decir(l, Formas.convertir(p, c, "minecraft:ravager") && p.getBbWidth() > 1.5, "y con el segundo nivel, no (" + p.getBbWidth() + ")");
            }
            case 150 -> {
                for (int i = 0; i < 2; i++)
                    fila.add(PruebaEnjambre.bicho(l, EntityType.HUSK, campo(i - 0.5, 1.6)));
                Ordenes.cumplir(p, Ordenes.ATACAR, 0);
            }
            case 160 -> {
                PruebaEnjambre.decir(l, fila.stream().allMatch(h -> h.getHealth() < h.getMaxHealth()), "la embestida se los lleva por delante");
                limpiar();
                mirar(campo(0, 0), 0, 0);
                Ordenes.cumplir(p, Ordenes.CRIATURA, -1);
                // se guarda lo aprendido
                Cuerpo otro = new Cuerpo();
                CompoundTag t = c.guardar(false);
                otro.leer(t);
                PruebaEnjambre.decir(l, otro.criaturas.equals(c.criaturas) && otro.nivel(Habilidad.COPIA) == 2, "las criaturas aprendidas se guardan (" + otro.criaturas.size() + ")");
                nube(l);
            }
            case 400 -> {
                boolean vivo = !fila.isEmpty() && fila.get(0).isAlive();
                PruebaEnjambre.decir(l, !vivo && c.masa > antes, "la nube se come al zombi y vuelve con su masa (" + antes + " a " + c.masa + ")");
                PruebaEnjambre.decir(l, c.criaturas.contains("minecraft:husk"), "y de paso aprende a ser como él");
                PruebaEnjambre.decir(l, l.getEntitiesOfClass(NubeEntity.class, new AABB(CAMPO).inflate(60)).isEmpty(), "no quedan nubes sueltas");
                limpiar();
                nucleo(l);
            }
            case 520 -> {
                PruebaEnjambre.decir(l, c.nucleo == 0 && c.masa > 40 && c.reserva < 1, "y se rehace con lo que tenía guardado (" + c.masa + ")");
                explota(l);
            }
            case 540 -> {
                Evolucion.humano(p, c);
                PruebaEnjambre.decir(l, c.criatura.isEmpty() && c.piel() == null && p.getBbHeight() > 1.7, "vuelve a ser humano del todo");
                limpiar();
                reloj = -1;
                PruebaEnjambre.decir(l, true, "la prueba de las formas ha llegado al final");
                PruebaColmena.empezar(l);
                PruebaBase.empezar(l);
                PruebaVida.empezar(l);
                PruebaCorte.empezar(l);
            }
            default -> {
            }
        }
    }

    private static String sabe(String id) {
        if (!c.criaturas.contains(id))
            c.criaturas.add(id);
        return id;
    }

    private static int bolas(ServerLevel l) {
        return l.getEntitiesOfClass(SmallFireball.class, new AABB(CAMPO).inflate(20)).size();
    }

    private static void pieles(ServerLevel l) {
        PruebaEnjambre.decir(l, !Piel.poner(p, c, Materia.HIERRO), "sin aprenderla no se puede cambiar de piel");
        aprende(Habilidad.PIEL, 1);
        Ordenes.cumplir(p, Ordenes.PIEL, Materia.OBSIDIANA.ordinal());
        boolean puesta = c.lleva(Materia.OBSIDIANA) && c.tiene(Materia.OBSIDIANA) < 100 && c.masa < 200;
        PruebaEnjambre.decir(l, puesta && golpe(l.damageSources().explosion(null, null), 20) == 0, "con la piel de obsidiana las explosiones no le hacen nada, y cuesta lo suyo (" + c.tiene(Materia.OBSIDIANA) + ")");
        Ordenes.cumplir(p, Ordenes.PIEL, Materia.SLIME.ordinal());
        PruebaEnjambre.decir(l, golpe(l.damageSources().fall(), 20) == 0, "con la de slime no le duelen las caídas");
        Mob h = PruebaEnjambre.bicho(l, EntityType.HUSK, campo(0, 3));
        Ordenes.cumplir(p, Ordenes.PIEL, -1);
        float sin = golpe(l.damageSources().mobAttack(h), 10);
        Ordenes.cumplir(p, Ordenes.PIEL, Materia.DIAMANTE.ordinal());
        float con = golpe(l.damageSources().mobAttack(h), 10);
        PruebaEnjambre.decir(l, sin == 30 && con < 20 && con > 10, "con la de diamante los golpes hacen casi la mitad (" + sin + " y " + con + ")");
        h.discard();
        Cuerpo otro = new Cuerpo();
        otro.leer(c.guardar(false));
        PruebaEnjambre.decir(l, otro.lleva(Materia.DIAMANTE), "la piel se guarda");
    }

    private static void charco(ServerLevel l) {
        aprende(Habilidad.LIQUIDO, 1);
        mirar(campo(0, 0), 0, 0);
        c.masa = 200;
        Ordenes.cumplir(p, Ordenes.LIQUIDO, 0);
        float alto = p.getBbHeight();
        PruebaEnjambre.decir(l, c.liquido && alto < 0.5f, "se vuelve un charco que cabe por media rendija (" + alto + ")");
        // debajo de media losa no se puede poner de pie
        for (BlockPos q : BlockPos.betweenClosed(CAMPO.offset(-1, 0, -1), CAMPO.offset(1, 0, 1)))
            l.setBlock(q, Blocks.STONE_SLAB.defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP), 2);
        boolean cabe = l.noCollision(p);
        Ordenes.cumplir(p, Ordenes.LIQUIDO, 0);
        PruebaEnjambre.decir(l, cabe && c.liquido, "debajo de media losa cabe, pero no se puede poner de pie");
        for (BlockPos q : BlockPos.betweenClosed(CAMPO.offset(-1, 0, -1), CAMPO.offset(1, 0, 1)))
            l.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        // las rejas
        BlockState rejas = Blocks.IRON_BARS.defaultBlockState().setValue(net.minecraft.world.level.block.CrossCollisionBlock.EAST, true).setValue(net.minecraft.world.level.block.CrossCollisionBlock.WEST, true);
        mirar(campo(0, 0.2), 0, 0);
        l.setBlock(CAMPO.offset(0, 0, 1), rejas, 2);
        PruebaEnjambre.decir(l, !Liquido.filtrar(p, c, Direction.SOUTH), "por las rejas no pasa todavía");
        aprende(Habilidad.LIQUIDO, 2);
        PruebaEnjambre.decir(l, Liquido.filtrar(p, c, Direction.SOUTH), "y con el segundo nivel se cuela");
        l.setBlock(CAMPO.offset(0, 0, 1), Blocks.GLASS.defaultBlockState(), 2);
        PruebaEnjambre.decir(l, !Liquido.filtrar(p, c, Direction.SOUTH), "por el cristal no");
        l.setBlock(CAMPO.offset(0, 0, 1), Blocks.AIR.defaultBlockState(), 2);
        // y sale de golpe
        mirar(campo(0, 0), 0, 0);
        fila.add(PruebaEnjambre.bicho(l, EntityType.HUSK, campo(1.4, 0)));
        Ordenes.cumplir(p, Ordenes.ATACAR, 0);
        PruebaEnjambre.decir(l, !c.liquido && fila.get(0).getHealth() < fila.get(0).getMaxHealth() && p.getBbHeight() > 1.4, "sale del charco con pinchos alrededor");
        limpiar();
    }

    /** Que ninguna criatura, de ningún mod, rompa nada. */
    private static void todas(ServerLevel l) {
        int si = 0;
        List<String> mal = new ArrayList<>();
        for (EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) {
            try {
                Forma f = Forma.de(t, l);
                if (f == null)
                    continue;
                si++;
                if (f.boton == null || f.medida.height() > 3.7f || f.medida.width() > 2.7f || f.medida.height() < 0.05f)
                    mal.add(f.id);
            } catch (RuntimeException e) {
                mal.add(BuiltInRegistries.ENTITY_TYPE.getKey(t) + " " + e);
            }
        }
        PruebaEnjambre.decir(l, si > 70 && mal.isEmpty(), "se pueden copiar " + si + " criaturas " + mal);
        PruebaEnjambre.decir(l, Forma.de(EntityType.ENDER_DRAGON, l) == null && Forma.de(EntityType.WITHER, l) == null && Forma.de(EntityType.ARMOR_STAND, l) == null && Forma.de(EnjambreRegistro.REINA.get(), l) == null && Forma.de(EnjambreRegistro.CRIA.get(), l) == null, "pero ni los jefes ni un soporte de armadura");
    }

    private static void copiar(ServerLevel l) {
        mirar(campo(0, 0), 0, 0);
        Mob b = PruebaEnjambre.bicho(l, EntityType.BAT, campo(0, 2).add(0, p.getEyeHeight() - 0.45, 0));
        int n = 0;
        Ordenes.cumplir(p, Ordenes.ABSORBER, 1);
        while (n < 200 && !c.criaturas.contains("minecraft:bat")) {
            p.tickCount++;
            CuerpoEventos.tick(p, c);
            n++;
        }
        Ordenes.cumplir(p, Ordenes.ABSORBER, 0);
        CuerpoEventos.tick(p, c);
        PruebaEnjambre.decir(l, c.criaturas.contains("minecraft:bat") && n > 20 && b.isAlive(), "con la R copia a un murciélago sin hacerle daño (" + n + " ticks)");
        b.discard();
        c.masa = 200;
        Ordenes.cumplir(p, Ordenes.CRIATURA, c.criaturas.indexOf("minecraft:bat"));
    }

    private static void nube(ServerLevel l) {
        aprende(Habilidad.NUBE, 2);
        mirar(campo(0, 0), 0, 0);
        c.masa = antes = 100;
        fila.add(PruebaEnjambre.bicho(l, EntityType.HUSK, campo(0, 9)));
        Ordenes.cumplir(p, Ordenes.ELEGIR_ATAQUE, Ataque.NUBE.ordinal());
        Ordenes.cumplir(p, Ordenes.ATACAR, 0);
        PruebaEnjambre.decir(l, c.masa < 90 && l.getEntitiesOfClass(NubeEntity.class, new AABB(CAMPO).inflate(20)).size() == 1, "suelta una nube de nanites (" + c.masa + ")");
    }

    private static void nucleo(ServerLevel l) {
        aprende(Habilidad.NUCLEO, 2);
        c.masa = 0;
        c.reserva = 50;
        fila.add(PruebaEnjambre.bicho(l, EntityType.HUSK, campo(2, 0)));
        LivingDeathEvent e = new LivingDeathEvent(p, l.damageSources().generic());
        CuerpoEventos.alCasiMorir(e);
        LivingEntity h = fila.get(0);
        PruebaEnjambre.decir(l, e.isCanceled() && c.nucleo > 0 && p.getBbHeight() < 1 && h.getHealth() < h.getMaxHealth(), "con masa guardada no se muere: queda el núcleo, y revienta a los de al lado (" + p.getBbHeight() + ")");
        PruebaEnjambre.decir(l, golpe(l.damageSources().generic(), 20) == 0, "mientras se rehace no le hacen nada");
        c.masa = 0;
        limpiar();
        LivingDeathEvent otra = new LivingDeathEvent(p, l.damageSources().fellOutOfWorld());
        int va = c.nucleo;
        CuerpoEventos.alCasiMorir(otra);
        PruebaEnjambre.decir(l, !otra.isCanceled() && c.nucleo == va, "pero del vacío no le salva nadie");
    }

    private static void explota(ServerLevel l) {
        c.masa = 200;
        mirar(campo(0, 0), 0, 0);
        c.forma = Cuerpo.FORMAR;
        fila.add(PruebaEnjambre.bicho(l, EntityType.HUSK, campo(2.5, 0)));
        boolean es = Formas.convertir(p, c, sabe("minecraft:creeper"));
        c.enfriaForma = 0;
        Ordenes.cumplir(p, Ordenes.ATACAR, 0);
        Mob h = fila.get(0);
        PruebaEnjambre.decir(l, es && h.getHealth() < h.getMaxHealth() && c.criatura.isEmpty() && p.isAlive() && c.masa > 100, "hecho un creeper explota, y luego se vuelve a juntar (" + c.masa + ", le quedan " + h.getHealth() + ")");
    }
}
