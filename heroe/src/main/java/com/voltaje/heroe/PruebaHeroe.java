package com.voltaje.heroe;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.voltaje.heroe.base.PlataformaBlockEntity;
import com.voltaje.heroe.base.VitrinaBlockEntity;
import com.voltaje.heroe.traje.Armas;
import com.voltaje.heroe.traje.CentinelaEntity;
import com.voltaje.heroe.traje.Garaje;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Modulo;
import com.voltaje.heroe.traje.Ordenes;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.traje.TrajeEventos;
import com.voltaje.heroe.traje.TrajeItem;
import com.voltaje.heroe.villano.AvionEntity;
import com.voltaje.heroe.villano.CentralBlockEntity;
import com.voltaje.heroe.villano.Emergencia;
import com.voltaje.heroe.villano.Fama;
import com.voltaje.heroe.villano.MeteoritoEntity;
import com.voltaje.heroe.villano.VillanoEntity;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Las pruebas del traje: la plataforma, ponérselo, los golpes, las armas, el centinela, llamarlo, quitárselo, romperlo y las emergencias. Van tick a tick, porque al jugador de mentira no lo mueve el juego. */
final class PruebaHeroe {

    private static final int Y = -60;
    private static final BlockPos PLAT = new BlockPos(2400, Y, 1100), VIT = new BlockPos(2392, Y, 1100), CAMPO = new BlockPos(2400, Y, 1130), CENTRAL = new BlockPos(2450, Y, 1090);
    private static int reloj = -1;
    private static FakePlayer p;
    private static Ravager cerca, lado, lejos;
    private static final List<Husk> fila = new ArrayList<>();
    private static CentinelaEntity centinela;
    private static int antes, resueltas;

    private PruebaHeroe() {
    }

    private static void decir(ServerLevel l, boolean bien, String que) {
        l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack(), "say " + (bien ? "OK " : "FALLO ") + que);
    }

    private static <T extends BlockEntity> T poner(ServerLevel l, BlockPos q, BlockState st, Class<T> c) {
        l.setBlockAndUpdate(q, st);
        T be = c.cast(l.getBlockEntity(q));
        if (be instanceof AparatoBlockEntity a)
            a.llenar();
        return be;
    }

    private static <T extends Mob> T bicho(ServerLevel l, EntityType<T> t, Vec3 d) {
        T v = t.create(l);
        v.moveTo(d);
        v.setPersistenceRequired();
        v.setNoAi(true);
        v.addTag("luna");
        v.addTag("feria");
        l.addFreshEntity(v);
        return v;
    }

    private static PlataformaBlockEntity plataforma(ServerLevel l) {
        return (PlataformaBlockEntity) l.getBlockEntity(PLAT);
    }

    private static CentralBlockEntity central(ServerLevel l) {
        return (CentralBlockEntity) l.getBlockEntity(CENTRAL);
    }

    private static Vec3 campo(double x, double z) {
        return CAMPO.getBottomCenter().add(x, 0, z);
    }

    private static void mirarAlSur(Vec3 desde) {
        p.moveTo(desde.x, desde.y, desde.z, 0, 0);
        p.setYHeadRot(0);
        p.setOnGround(true);
    }

    /** Un golpe de mentira: devuelve lo que pasa a través del traje. */
    private static float golpe(DamageSource s, float n) {
        p.invulnerableTime = 0;
        var e = new LivingIncomingDamageEvent(p, new DamageContainer(s, n));
        TrajeEventos.alRecibir(e);
        return e.isCanceled() ? 0 : e.getAmount();
    }

    private static boolean tiene(ItemStack que) {
        return p.getInventory().contains(s -> s.is(que.getItem()));
    }

    static int empezar(ServerLevel l) {
        p = FakePlayerFactory.get(l, new GameProfile(UUID.fromString("7d0e4c1a-5b6f-4f0a-8c1d-00000000a0e1"), "[Heroe]"));
        p.getInventory().clearContent();
        p.getPersistentData().remove("PlayerPersisted");
        Puesto.de(p).suelta();
        fila.clear();
        resueltas = 0;
        // lo que se fabrica y los logros
        List<String> falta = new ArrayList<>();
        for (String n : List.of("placa_blindada", "nucleo_arco", "plataforma_montaje", "vitrina_traje", "central_emergencias", "estatua_heroe", "brazalete", "traje_chatarra", "traje_clasico", "traje_sombra", "traje_coloso", "modulo_misiles",
                "modulo_unirrayo", "modulo_escudo", "modulo_turbo", "modulo_centinela", "modulo_reparacion"))
            if (l.getRecipeManager().byKey(VoltajeHeroe.rl(n)).isEmpty())
                falta.add(n);
        for (String n : List.of("plataforma", "heroe", "traje_coloso", "llamada", "pintado", "modulos", "a_tope", "rayo", "unirrayo", "misiles", "centinela", "aterrizaje", "sonido", "roto", "emergencia", "meteorito", "avion", "atraco", "fama_super", "doctor"))
            if (l.getServer().getAdvancements().get(VoltajeHeroe.rl(n)) == null)
                falta.add("logro " + n);
        decir(l, falta.isEmpty(), "las recetas y los logros del traje están completos " + falta);
        // la plataforma
        PlataformaBlockEntity b = poner(l, PLAT, HeroeBlocks.PLATAFORMA.getDefaultState().setValue(AparatoBlock.FRENTE, Direction.SOUTH), PlataformaBlockEntity.class);
        mirarAlSur(b.arriba().add(0, 0, 3));
        ItemStack chatarra = new ItemStack(HeroeItems.TRAJES.get(Modelo.CHATARRA).get());
        TrajeItem.chapa(chatarra, 50);
        ObjetoConEnergia.setEnergia(chatarra, 1_000);
        b.meter(p, chatarra);
        b.meter(p, new ItemStack(com.voltaje.VoltajeItems.LINGOTE_ACERO.get(), 16));
        decir(l, chatarra.isEmpty() && Modelo.CHATARRA == TrajeItem.modelo(b.traje()) && PLAT.equals(Garaje.de(l).buscar(l, PLAT)), "la plataforma guarda el traje de chatarra y el garaje lo apunta");
        b.meter(p, HeroeItems.TRAJES.get(Modelo.CLASICO).get().lleno());
        for (Modulo m : Modulo.TODOS)
            p.getInventory().add(new ItemStack(HeroeItems.MODULOS.get(m).get()));
        for (Modulo m : List.of(Modulo.MISILES, Modulo.UNIRRAYO, Modulo.ESCUDO, Modulo.CENTINELA, Modulo.TURBO))
            b.ajustar(p, PlataformaBlockEntity.MODULO, m.ordinal());
        decir(l, TrajeItem.cuantos(b.traje()) == 4 && !TrajeItem.tiene(b.traje(), Modulo.TURBO) && tiene(new ItemStack(HeroeItems.MODULOS.get(Modulo.TURBO).get())) && !tiene(new ItemStack(HeroeItems.MODULOS.get(Modulo.ESCUDO).get())),
                "al Relámpago le caben cuatro módulos y el quinto no entra (" + TrajeItem.cuantos(b.traje()) + ")");
        b.ajustar(p, PlataformaBlockEntity.COLOR, 0x1E8C4A);
        decir(l, TrajeItem.color(b.traje(), 0) == 0x1E8C4A, "se pinta de verde");
        b.ajustar(p, PlataformaBlockEntity.PONER, 0);
        p.setPos(b.arriba());
        Puesto x = Puesto.de(p);
        decir(l, x.lleva() && !x.listo() && b.traje().isEmpty(), "los brazos empiezan a montarle el traje");
        // la vitrina, con el Sombra
        BlockState v = HeroeBlocks.VITRINA.getDefaultState();
        l.setBlock(VIT.above(), v.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), 2);
        VitrinaBlockEntity vi = poner(l, VIT, v.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER), VitrinaBlockEntity.class);
        decir(l, vi.meterTraje(HeroeItems.TRAJES.get(Modelo.SOMBRA).get().lleno()) && VIT.equals(Garaje.de(l).buscar(l, VIT)), "la vitrina guarda el Sombra");
        // la central: primero, un meteorito
        CentralBlockEntity c = poner(l, CENTRAL, HeroeBlocks.CENTRAL.getDefaultState(), CentralBlockEntity.class);
        empieza(l, c, Emergencia.METEORITO, new Vec3(2470, Y, 1100));
        decir(l, c.activa == Emergencia.METEORITO && c.queda > 0, "suena la alarma: viene un meteorito");
        reloj = 0;
        return 1;
    }

    static void tick(ServerLevel l) {
        if (reloj < 0)
            return;
        reloj++;
        p.tickCount++;
        Puesto x = Puesto.de(p);
        TrajeEventos.tick(p, x);
        central(l, reloj);
        switch (reloj) {
            case 20 -> decir(l, x.lleva() && !x.listo() && x.fase > 10 && p.getAttributeValue(Attributes.ARMOR) < 1, "a medio montar todavía no da fuerza");
            case 140 -> {
                decir(l, x.listo() && p.getAttributeValue(Attributes.ARMOR) >= 16 && p.getAttributeValue(NeoForgeMod.CREATIVE_FLIGHT) > 0 && p.getTags().contains(TrajeEventos.AIRE), "ya puesto: aguanta, vuela y trae su aire ("
                        + p.getAttributeValue(Attributes.ARMOR) + ")");
                decir(l, otro("com.voltaje.espacio.oxigeno.Oxigeno", "trajeEntero") && otro("com.voltaje.infeccion.mal.Enfermedad", "respiraBien"), "vale como traje espacial y como máscara contra las esporas");
                ItemStack s = plataforma(l).sacarTraje();
                decir(l, TrajeItem.chapa(s) > 80 && ObjetoConEnergia.energia(s) > 20_000, "mientras, la plataforma suelda y carga el de chatarra (" + TrajeItem.chapa(s) + ", " + ObjetoConEnergia.energia(s) + " FE)");
                plataforma(l).meterTraje(s);
                golpes(l, x);
                mirarAlSur(campo(0, 0));
                cerca = bicho(l, EntityType.RAVAGER, campo(0, 10));
                lado = bicho(l, EntityType.RAVAGER, campo(2.6, 10.5));
                lejos = bicho(l, EntityType.RAVAGER, campo(0, 18));
            }
            case 145 -> {
                antes = x.energia();
                Ordenes.cumplir(p, Ordenes.DISPARO, 100);
                decir(l, cerca.getHealth() < 85 && lado.getHealth() < 100 && lejos.getHealth() >= 100 && antes - x.energia() == Armas.FE_RAYO + 3_600, "el rayo a tope da al primero y salpica al de al lado (" + cerca.getHealth() + ", " + lado.getHealth()
                        + ", " + lejos.getHealth() + ")");
            }
            case 151 -> {
                float a = cerca.getHealth();
                Ordenes.cumplir(p, Ordenes.DISPARO, 256);
                decir(l, cerca.getHealth() < a && lado.getHealth() > 70, "y el rápido, con la izquierda, también da (" + a + " a " + cerca.getHealth() + ")");
                Ordenes.cumplir(p, Ordenes.UNIRRAYO, 1);
            }
            case 215 -> decir(l, x.unirrayo > Puesto.CARGA && lejos.getHealth() < 80 && cerca.getHealth() < 60, "el Unirrayo los atraviesa a todos (" + cerca.getHealth() + ", " + lejos.getHealth() + ")");
            case 260 -> {
                decir(l, x.unirrayo == 0 && x.chorro > 0, "y luego se enfría");
                for (Ravager r : List.of(cerca, lado, lejos))
                    r.discard();
                for (int i = 0; i < 4; i++)
                    fila.add(bicho(l, EntityType.HUSK, campo(i * 3 - 4.5, 13)));
            }
            case 263 -> {
                Ordenes.cumplir(p, Ordenes.MISILES, 0);
                decir(l, x.blancos.length == 4, "los misiles fijan a los cuatro zombis (" + x.blancos.length + ")");
            }
            case 335 -> {
                long dados = fila.stream().filter(h -> !h.isAlive() || h.getHealth() < h.getMaxHealth()).count();
                decir(l, dados == 4, "cada misil va a por uno (" + dados + " de 4)");
                fila.forEach(Entity::discard);
                p.setShiftKeyDown(true);
                p.setOnGround(true);
            }
            case 340 -> {
                DamageSource delante = l.damageSources().explosion(null, null), flecha = p.damageSources().mobAttack(bicho(l, EntityType.HUSK, campo(0, 4)));
                int ch = x.chapa();
                float pasa = golpe(flecha, 10);
                decir(l, x.escudo && pasa == 0 && x.chapa() == ch, "agachado, el escudo para lo que viene de frente");
                golpe(delante, 10);
                decir(l, x.chapa() < ch, "pero no lo que no viene de frente (" + ch + " a " + x.chapa() + ")");
                l.getEntitiesOfClass(Husk.class, new AABB(CAMPO).inflate(12), h -> h.getTags().contains("feria")).forEach(Entity::discard);
                p.setShiftKeyDown(false);
                Ordenes.cumplir(p, Ordenes.VISOR, 0);
            }
            case 343 -> {
                decir(l, !x.escudo && x.abierto && !p.getTags().contains(TrajeEventos.AIRE), "con la visera abierta se acaba el aire propio");
                Ordenes.cumplir(p, Ordenes.VISOR, 0);
            }
            case 350 -> {
                lejos = bicho(l, EntityType.RAVAGER, campo(0, 9));
                Ordenes.cumplir(p, Ordenes.CENTINELA, 0);
                centinela = CentinelaEntity.de(p, 10);
                if (centinela != null) {
                    centinela.addTag("luna");
                    centinela.addTag("feria");
                }
                decir(l, !x.lleva() && centinela != null && centinela.energia() > 0, "sale del traje y se queda de centinela");
            }
            case 480 -> {
                decir(l, lejos.getHealth() < 90, "el centinela lucha solo (" + lejos.getHealth() + ")");
                lejos.discard();
                p.getInventory().add(HeroeItems.BRAZALETE.asStack());
                Ordenes.cumplir(p, Ordenes.LLAMAR, 0);
                decir(l, x.lleva() && x.como == Puesto.VOLANDO && (centinela == null || centinela.isRemoved()), "el brazalete lo llama y vuelve por piezas");
            }
            case 565 -> {
                decir(l, x.listo() && x.modelo() == Modelo.CLASICO, "llega entero");
                mirarAlSur(plataforma(l).arriba());
                Ordenes.cumplir(p, Ordenes.LLAMAR, 0);
                decir(l, x.quitando, "encima de la plataforma se lo quita");
            }
            case 620 -> {
                decir(l, !x.lleva() && plataforma(l).guardado(Modelo.CLASICO) && p.getAttributeValue(NeoForgeMod.CREATIVE_FLIGHT) == 0, "y el traje queda guardado en su sitio");
                mirarAlSur(campo(0, -10));
                Ordenes.cumplir(p, Ordenes.LLAMAR, 0);
                decir(l, x.lleva() && (!plataforma(l).guardado(Modelo.CLASICO) || !plataforma(l).guardado(Modelo.CHATARRA)), "desde lejos, sale de la plataforma él solo");
            }
            case 705 -> {
                TrajeItem.chapa(x.traje(), 5);
                golpe(l.damageSources().mobAttack(bicho(l, EntityType.HUSK, campo(0, -6))), 40);
                l.getEntitiesOfClass(Husk.class, new AABB(CAMPO).inflate(20), h -> h.getTags().contains("feria")).forEach(Entity::discard);
                boolean roto = false;
                for (ItemStack s : p.getInventory().items)
                    roto |= s.getItem() instanceof TrajeItem && TrajeItem.chapa(s) == 0;
                decir(l, !x.lleva() && roto, "sin chapa, salta en pedazos y se queda en la mochila");
                Fama.sumar(p, 30);
                decir(l, Fama.de(Fama.puntos(p)) == Fama.VECINO && p.getInventory().countItem(Items.EMERALD) == 12, "con 30 de fama ya es vecino ejemplar, y le regalan esmeraldas");
            }
            case 1000 -> {
                l.getEntitiesOfClass(LivingEntity.class, new AABB(PLAT).inflate(160), e -> e instanceof CentinelaEntity || e instanceof VillanoEntity).forEach(Entity::discard);
                reloj = -1;
                decir(l, true, "la prueba del traje ha llegado al final");
            }
            default -> {
            }
        }
    }

    /** Lo que dicen los otros mods de quien lleva el traje. Si no están, nada que objetar. */
    private static boolean otro(String clase, String que) {
        try {
            return (boolean) Class.forName(clase).getMethod(que, LivingEntity.class).invoke(null, p);
        } catch (ClassNotFoundException e) {
            return true;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private static void golpes(ServerLevel l, Puesto x) {
        Husk h = bicho(l, EntityType.HUSK, campo(0, -30));
        int ch = x.chapa();
        float pasa = golpe(l.damageSources().mobAttack(h), 12);
        decir(l, pasa == 0 && x.chapa() == ch - 12, "la chapa se lleva el golpe entero (" + ch + " a " + x.chapa() + ")");
        ch = x.chapa();
        decir(l, golpe(l.damageSources().fall(), 40) == 0 && x.chapa() == ch, "las caídas no le hacen nada");
        int fe = x.energia();
        golpe(l.damageSources().lightningBolt(), 5);
        decir(l, x.energia() >= fe && x.chapa() == ch, "un rayo del cielo le carga (" + fe + " a " + x.energia() + " FE)");
        h.discard();
    }

    // ------------------------------------------------------------------ las emergencias, a la vez

    /** Con marca, para que no se los lleve la limpieza de las otras pruebas. */
    private static void empieza(ServerLevel l, CentralBlockEntity c, Emergencia e, Vec3 donde) {
        c.empezar(l, e, donde);
        for (Entity x : c.quienes(l)) {
            x.addTag("luna");
            x.addTag("feria");
        }
    }

    private static void central(ServerLevel l, int t) {
        CentralBlockEntity c = central(l);
        if (c == null)
            return;
        switch (t) {
            case 20 -> {
                Entity m = c.quienes(l).isEmpty() ? null : c.quienes(l).get(0);
                if (m instanceof MeteoritoEntity r)
                    r.dar(p, MeteoritoEntity.VIDA + 1);
                decir(l, m instanceof MeteoritoEntity && m.isRemoved(), "a tiros, el meteorito se deshace en el aire");
            }
            case 30 -> {
                decir(l, c.activa == null && c.resueltas == 1, "la central da el meteorito por resuelto (" + c.resueltas + ")");
                empieza(l, c, Emergencia.AVION, new Vec3(2480, Y, 1150));
                for (Entity e : c.quienes(l))
                    e.setPos(e.getX(), Y + 9, e.getZ());
            }
            case 40 -> decir(l, c.quienes(l).size() == 1 && c.quienes(l).get(0) instanceof AvionEntity a && a.getY() < Y + 9, "el avión cae con un motor ardiendo");
            case 240 -> {
                decir(l, c.activa == null && c.resueltas == 1, "nadie lo sujeta y se estrella: esa no cuenta (" + c.resueltas + ")");
                empieza(l, c, Emergencia.ATRACO, new Vec3(2440, Y, 1180));
            }
            case 260 -> {
                List<Entity> q = c.quienes(l);
                decir(l, q.size() == 3 && q.stream().allMatch(e -> e instanceof VillanoEntity v && v.tipo() == VillanoEntity.LADRON && Modelo.CHATARRA == v.modelo()), "tres ladrones con trajes de chatarra (" + q.size() + ")");
                for (Entity e : q) {
                    e.invulnerableTime = 0;
                    e.hurt(p.damageSources().playerAttack(p), 1000);
                }
                resueltas = l.getEntitiesOfClass(ItemEntity.class, new AABB(BlockPos.containing(2440, Y, 1180)).inflate(30), i -> i.getItem().is(Items.EMERALD)).size();
            }
            case 290 -> {
                decir(l, c.resueltas == 2 && resueltas > 0, "sin ladrones, se acabó el atraco, y sueltan esmeraldas (" + c.resueltas + ", " + resueltas + ")");
                empieza(l, c, Emergencia.DOCTOR, new Vec3(2500, Y, 1190));
            }
            case 300 -> {
                for (Entity e : c.quienes(l)) {
                    e.invulnerableTime = 0;
                    e.hurt(p.damageSources().playerAttack(p), 400);
                }
            }
            case 345 -> {
                VillanoEntity v = c.quienes(l).stream().filter(e -> e instanceof VillanoEntity).map(e -> (VillanoEntity) e).findFirst().orElse(null);
                decir(l, v != null && v.tipo() == VillanoEntity.DOCTOR && v.modelo() == Modelo.COLOSO && v.getHealth() < 400, "el Doctor aguanta con su Coloso (" + (v == null ? "no está" : v.getHealth() + " de vida, fase " + v.fase()) + ")");
                if (v != null)
                    for (int i = 0; i < 4 && v.isAlive(); i++) {
                        v.invulnerableTime = 0;
                        v.hurt(p.damageSources().playerAttack(p), 2000);
                    }
                int n = l.getEntitiesOfClass(ItemEntity.class, new AABB(BlockPos.containing(2500, Y, 1190)).inflate(60, 40, 60), i -> i.getItem().is(HeroeItems.NUCLEO_INESTABLE.get())).stream().mapToInt(i -> i.getItem().getCount()).sum();
                decir(l, n == 2, "al caer suelta dos Núcleos inestables (" + n + ")");
            }
            case 375 -> decir(l, c.resueltas == 3 && c.activa == null, "y la ciudad, a salvo (" + c.resueltas + ")");
            default -> {
            }
        }
    }
}
