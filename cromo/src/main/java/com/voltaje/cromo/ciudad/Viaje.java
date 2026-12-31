package com.voltaje.cromo.ciudad;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.LogrosCromo;
import com.voltaje.cromo.ciudad.Plano.Barrio;
import com.voltaje.cromo.ciudad.Plano.Local;
import com.voltaje.cromo.ciudad.Plano.Manzana;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

/** Una carrera de taxi: baja a por ti, despega contigo dentro, y te deja en otro sitio de la ciudad, o en tu casa. */
public final class Viaje {

    /** A dónde se le puede pedir que vaya. El teléfono los enseña en este orden. */
    public static final String[] SITIOS = { "Ciudad de Neón", "A casa", "La plaza del Distrito Neón", "Centro Financiero", "Las Colmenas", "El Desguace", "Una armería", "Un concesionario", "El Club Neón", "El Bar Óxido", "La casa de empeños", "Donde el encargo" };
    public static final int CIUDAD = 0, CASA = 1, PLAZA = 2, ENCARGO = 11;
    public static final int PRECIO = 4, PRECIO_CIUDAD = 8;

    private static final int LLEGA = 0, ESPERA = 1, SUBE = 2, BAJA = 3, MARCHA = 4;

    private final UUID cliente;
    private final Vec3 recogida;
    private final Level mundo;
    private Vec3 destino;
    private final String nombre;
    /** En qué anda, los ticks que lleva en eso, y lo que lleva esperando a que se suba alguien. */
    private int fase = LLEGA, t = 0, espera = 0;

    private Viaje(ServerPlayer p, Vec3 recogida, Level mundo, Vec3 destino, String nombre) {
        cliente = p.getUUID();
        this.recogida = recogida;
        this.mundo = mundo;
        this.destino = destino;
        this.nombre = nombre;
    }

    boolean espera(AerococheEntity c) {
        return fase == ESPERA || fase == LLEGA && c.position().distanceToSqr(recogida) < 9;
    }

    // ------------------------------------------------------------------ llamarlo

    public static void pedir(ServerPlayer p, int sitio) {
        ServerLevel level = p.serverLevel();
        Ficha f = Ficha.de(p);
        boolean aqui = Ciudad.es(level);
        if (sitio < 0 || sitio >= SITIOS.length || (sitio == CIUDAD) == aqui)
            return;
        if (p.isPassenger()) {
            decir(p, "Bájate primero de donde vas montado", ChatFormatting.GOLD);
            return;
        }
        if (aqui && f.buscado > 0) {
            decir(p, "«Con la policía detrás no te recoge nadie.»", ChatFormatting.RED);
            return;
        }
        if (!aqui && !level.dimensionType().natural()) {
            decir(p, "«Hasta ahí no llegamos.»", ChatFormatting.RED);
            return;
        }
        for (AerococheEntity c : level.getEntitiesOfClass(AerococheEntity.class, p.getBoundingBox().inflate(80)))
            if (c.modo() == AerococheEntity.TAXI && c.viaje != null && c.viaje.cliente.equals(p.getUUID()) && c.viaje.fase < SUBE) {
                decir(p, "Ya tienes un taxi esperando", ChatFormatting.GOLD);
                return;
            }
        ServerLevel va = aqui && sitio != CASA ? level : null;
        Vec3 destino = null;
        if (sitio == CIUDAD) {
            va = level.getServer().getLevel(Ciudad.MUNDO);
            destino = Vec3.atBottomCenterOf(Ciudad.PARADA);
        } else if (sitio == CASA) {
            GlobalPos g = f.casa;
            va = g == null ? null : level.getServer().getLevel(g.dimension());
            if (va != null)
                destino = Vec3.atBottomCenterOf(g.pos());
            else {
                va = level.getServer().overworld();
                destino = Vec3.atBottomCenterOf(va.getSharedSpawnPos());
            }
        } else
            destino = sitio(level, p, sitio, f);
        if (va == null || destino == null) {
            decir(p, "No hay nada de eso por aquí cerca", ChatFormatting.RED);
            return;
        }
        if (va == level && destino.distanceToSqr(p.position()) < 45 * 45) {
            decir(p, "Eso está aquí al lado: ve andando", ChatFormatting.GOLD);
            return;
        }
        Vec3 recogida = recogida(level, p);
        if (recogida == null) {
            decir(p, "Sal a cielo abierto: aquí no puede bajar", ChatFormatting.GOLD);
            return;
        }
        int precio = precio(f, sitio);
        if (precio > 0 && !CiudadItems.pagarComoSea(p, precio)) {
            decir(p, "Son " + precio + " créditos (o " + (precio + 7) / 8 + " esmeraldas) y no los tienes", ChatFormatting.GOLD);
            return;
        }
        if (sitio == CIUDAD)
            f.casa = GlobalPos.of(level.dimension(), BlockPos.containing(recogida));
        AerococheEntity c = CromoRegistro.AEROCOCHE.get().create(level);
        c.taxi(new Viaje(p, recogida, va, destino, SITIOS[sitio]));
        double a = level.random.nextDouble() * Mth.TWO_PI;
        c.moveTo(recogida.x + Math.cos(a) * 26, recogida.y + 38, recogida.z + Math.sin(a) * 26, 0, 0);
        level.addFreshEntity(c);
        decir(p, "Taxi en camino: " + SITIOS[sitio], ChatFormatting.YELLOW);
    }

    /** El primer viaje a la ciudad lo paga la casa, y volver siempre es gratis. */
    public static int precio(Ficha f, int sitio) {
        return sitio == CIUDAD ? f.casa == null ? 0 : PRECIO_CIUDAD : sitio == CASA ? 0 : PRECIO;
    }

    @Nullable
    private static Vec3 sitio(ServerLevel level, ServerPlayer p, int sitio, Ficha f) {
        Plano plano = Ciudad.plano(level);
        if (plano == null)
            return null;
        double x = p.getX(), z = p.getZ();
        BlockPos b = switch (sitio) {
            case PLAZA -> Ciudad.PARADA;
            case 3 -> barrio(plano, x, z, Barrio.CENTRO);
            case 4 -> barrio(plano, x, z, Barrio.COLMENAS);
            case 5 -> barrio(plano, x, z, Barrio.DESGUACE);
            case 6 -> plano.local(x, z, 0, 2000, Local.ARMERIA);
            case 7 -> plano.local(x, z, 0, 2000, Local.CONCESIONARIO);
            case 8 -> plano.local(x, z, 0, 2000, Local.BAR_NEON);
            case 9 -> plano.local(x, z, 0, 2000, Local.BAR_OXIDO);
            case 10 -> plano.local(x, z, 0, 2000, Local.EMPENOS);
            default -> f.encargo == null ? null : f.encargo.destino;
        };
        return b == null ? null : b == Ciudad.PARADA ? Vec3.atBottomCenterOf(b) : Busqueda.calzada(b.getX() + 0.5, b.getZ() + 0.5);
    }

    @Nullable
    private static BlockPos barrio(Plano plano, double x, double z, Barrio que) {
        // no la primera manzana del barrio, sino una con otras iguales alrededor
        Manzana m = plano.busca(x, z, 0, 2600, q -> q.barrio() == que && plano.barrio(q.i() + 1, q.j()) == que && plano.barrio(q.i() - 1, q.j()) == que && plano.barrio(q.i(), q.j() + 1) == que && plano.barrio(q.i(), q.j() - 1) == que);
        if (m == null)
            m = plano.busca(x, z, 0, 2600, q -> q.barrio() == que);
        return m == null ? null : new BlockPos(m.sx() + 17, Ciudad.CALLE, m.sz() - 2);
    }

    /** Un sitio llano y sin techo a unos pasos de él. En la ciudad, si no lo hay, la calle. */
    @Nullable
    private static Vec3 recogida(ServerLevel level, ServerPlayer p) {
        for (int i = 0; i < 24; i++) {
            double a = i * 2.4, r = 3 + i * 0.35;
            int x = Mth.floor(p.getX() + Math.cos(a) * r), z = Mth.floor(p.getZ() + Math.sin(a) * r), y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            if (Math.abs(y - p.getY()) > 3)
                continue;
            boolean cabe = level.getFluidState(new BlockPos(x, y - 1, z)).isEmpty();
            for (int dx = -1; dx <= 1 && cabe; dx++)
                for (int dz = -1; dz <= 1 && cabe; dz++)
                    cabe = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x + dx, z + dz) <= y;
            if (cabe)
                return new Vec3(x + 0.5, y, z + 0.5);
        }
        return Ciudad.es(level) ? Busqueda.calzada(p.getX(), p.getZ()) : null;
    }

    private static void decir(ServerPlayer p, String s, ChatFormatting c) {
        p.displayClientMessage(Component.literal(s).withStyle(c), true);
    }

    // ------------------------------------------------------------------ la carrera

    /** Lo llama el taxi en cada tick. Devuelve si sigue haciendo falta. */
    boolean tick(AerococheEntity c) {
        t++;
        ServerLevel level = (ServerLevel) c.level();
        switch (fase) {
            case LLEGA -> {
                double lejos = Math.hypot(c.getX() - recogida.x, c.getZ() - recogida.z);
                c.hacia(recogida.x, recogida.y + 0.2 + Math.min(38, lejos * 1.3), recogida.z, 1.1);
                if (c.position().distanceToSqr(recogida) < 0.8 || t > 300) {
                    pasar(ESPERA);
                    level.playSound(null, c.getX(), c.getY(), c.getZ(), CromoRegistro.SON_CLAXON.get(), SoundSource.NEUTRAL, 1, 1.1f);
                }
            }
            case ESPERA -> {
                c.hacia(recogida.x, recogida.y + 0.2, recogida.z, 0.3);
                if (dentro(c)) {
                    // un momento, por si se sube alguien más
                    if (t > 24) {
                        pasar(SUBE);
                        level.playSound(null, c.getX(), c.getY(), c.getZ(), CromoRegistro.SON_AEROCOCHE.get(), SoundSource.NEUTRAL, 1.4f, 1.2f);
                    }
                } else if (++espera > 1200)
                    pasar(MARCHA);
                else
                    t = 0;
            }
            case SUBE -> {
                if (c.getPassengers().isEmpty()) {
                    pasar(MARCHA);
                    return true;
                }
                c.hacia(recogida.x + 14, recogida.y + 90, recogida.z + 6, 0.35 + t * 0.025);
                if (t == 44)
                    c.saltando(true);
                if (t >= 54)
                    return saltar(c, level);
            }
            case BAJA -> {
                if (t == 12)
                    c.saltando(false);
                double alto = c.getY() - destino.y;
                c.hacia(destino.x, destino.y + 0.2, destino.z, alto > 14 ? 0.75 : 0.45);
                if (alto < 0.7 || t > 400) {
                    List<Entity> van = List.copyOf(c.getPassengers());
                    c.ejectPassengers();
                    level.playSound(null, c.getX(), c.getY(), c.getZ(), CromoRegistro.SON_PUERTA_COCHE.get(), SoundSource.NEUTRAL, 0.8f, 1);
                    for (Entity e : van)
                        if (e instanceof ServerPlayer p) {
                            decir(p, "Has llegado: " + nombre, ChatFormatting.YELLOW);
                            if (Ciudad.es(level))
                                LogrosCromo.dar(p, "ciudad");
                        }
                    pasar(MARCHA);
                }
            }
            default -> {
                c.hacia(c.getX() + 18, c.getY() + 40, c.getZ() + 9, Math.min(1.3, t * 0.02));
                return t < 160;
            }
        }
        return true;
    }

    private boolean dentro(AerococheEntity c) {
        for (Entity e : c.getPassengers())
            if (e.getUUID().equals(cliente))
                return true;
        return false;
    }

    private void pasar(int f) {
        fase = f;
        t = 0;
    }

    private boolean saltar(AerococheEntity c, ServerLevel level) {
        ServerLevel va = (ServerLevel) mundo;
        int bx = Mth.floor(destino.x), bz = Mth.floor(destino.z);
        va.getChunk(bx >> 4, bz >> 4);
        if (!Ciudad.es(va))
            // en su mundo, encima de lo que haya ahora
            destino = new Vec3(destino.x, va.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz), destino.z);
        pasar(BAJA);
        Vec3 llega = destino.add(0, 42, 0);
        if (va == level) {
            c.teleportTo(level, llega.x, llega.y, llega.z, Set.of(), c.getYRot(), 0);
            c.setDeltaMovement(0, -0.6, 0);
            return true;
        }
        List<Entity> van = List.copyOf(c.getPassengers());
        Entity n = c.changeDimension(new DimensionTransition(va, llega, new Vec3(0, -0.6, 0), c.getYRot(), 0, DimensionTransition.DO_NOTHING));
        if (n instanceof AerococheEntity x) {
            x.taxi(this);
            x.saltando(true);
            c.viaje = null;
            return true;
        }
        // otro mod no deja cambiar de dimensión: se bajan aquí
        for (Entity e : van)
            e.stopRiding();
        return false;
    }
}
