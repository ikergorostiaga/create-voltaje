package com.voltaje.cromo.ciudad;

import java.util.List;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.LogrosCromo;
import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** La policía: cada delito suma estrellas, y cuantas más, más vienen y mejor armados. Si no te ven un rato, se van olvidando. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID)
public final class Busqueda {

    /** Los que mandan con cada número de estrellas: agentes en el suelo y coches en el aire. */
    private static final int[] AGENTES = { 0, 2, 4, 6, 8, 10 }, COCHES = { 0, 1, 1, 2, 2, 3 };
    /** Los ticks sin que te vean para que quiten una estrella, y a cuánto ven. */
    public static final int OLVIDO = 300;
    private static final double VISTA = 44;
    /** Lo que cuesta cada estrella si se paga la multa. */
    public static final int MULTA = 25;

    private Busqueda() {
    }

    public static void delito(ServerPlayer p, int estrellas, String que) {
        if (!Ciudad.es(p.level()) || p.isSpectator())
            return;
        Ficha f = Ficha.de(p);
        int antes = f.buscado;
        f.buscado = Math.min(Ficha.MAXIMO, f.buscado + estrellas);
        f.calma = 0;
        f.avisar(p);
        if (f.buscado > antes) {
            p.displayClientMessage(Component.literal("★".repeat(f.buscado) + "  " + que).withStyle(ChatFormatting.RED), true);
            p.serverLevel().playSound(null, p.blockPosition(), CromoRegistro.SON_BUSCADO.get(), SoundSource.PLAYERS, 0.7f, 0.9f + f.buscado * 0.06f);
        }
        if (antes == 0)
            avisarGuardias(p);
        if (f.buscado == Ficha.MAXIMO)
            LogrosCromo.dar(p, "cinco_estrellas");
    }

    /** Los que ya andan por allí van a por él. */
    private static void avisarGuardias(ServerPlayer p) {
        for (AgenteEntity a : p.serverLevel().getEntitiesOfClass(AgenteEntity.class, p.getBoundingBox().inflate(28, 8, 28)))
            if (!p.isCreative())
                a.setTarget(p);
    }

    public static int estrellas(LivingEntity e) {
        return e instanceof ServerPlayer p ? Ficha.de(p).buscado : 0;
    }

    /** Paga y se olvidan de él. No vale con la policía delante. */
    public static void multa(ServerPlayer p) {
        Ficha f = Ficha.de(p);
        if (f.buscado == 0)
            return;
        if (visto(p)) {
            p.displayClientMessage(Component.literal("Ahora no: te están viendo").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!CiudadItems.pagar(p, f.buscado * MULTA)) {
            p.displayClientMessage(Component.literal("Te faltan créditos: son " + f.buscado * MULTA).withStyle(ChatFormatting.GOLD), true);
            return;
        }
        p.serverLevel().playSound(null, p.blockPosition(), CromoRegistro.SON_CAJERO.get(), SoundSource.PLAYERS, 0.8f, 1);
        limpiar(p, "Multa pagada: aquí no ha pasado nada");
    }

    public static void limpiar(ServerPlayer p, String texto) {
        Ficha f = Ficha.de(p);
        f.buscado = 0;
        f.calma = 0;
        f.avisar(p);
        p.displayClientMessage(Component.literal(texto).withStyle(ChatFormatting.GREEN), true);
        for (AgenteEntity a : p.serverLevel().getEntitiesOfClass(AgenteEntity.class, p.getBoundingBox().inflate(64)))
            if (a.getTarget() == p)
                a.setTarget(null);
    }

    private static boolean visto(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        for (AgenteEntity a : level.getEntitiesOfClass(AgenteEntity.class, p.getBoundingBox().inflate(VISTA), a -> a.isAlive()))
            if (a.hasLineOfSight(p))
                return true;
        for (AerococheEntity c : level.getEntitiesOfClass(AerococheEntity.class, p.getBoundingBox().inflate(VISTA), c -> c.modo() == AerococheEntity.POLICIA && c.isAlive()))
            if (level.clip(new net.minecraft.world.level.ClipContext(c.position(), p.getEyePosition(), net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, c)).getType() == net.minecraft.world.phys.HitResult.Type.MISS)
                return true;
        return false;
    }

    @SubscribeEvent
    public static void cadaTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 0)
            return;
        Ficha f = Ficha.de(p);
        if (f.buscado == 0)
            return;
        boolean aqui = Ciudad.es(p.level());
        if (aqui && visto(p)) {
            if (f.calma > 0) {
                f.calma = 0;
                f.avisar(p);
            }
        } else {
            boolean empieza = f.calma == 0;
            f.calma += 10;
            if (f.calma >= OLVIDO) {
                f.calma = 0;
                f.buscado--;
                if (f.buscado == 0)
                    limpiar(p, "Ya no te busca nadie");
                else
                    f.avisar(p);
            } else if (empieza)
                f.avisar(p);
        }
        if (aqui && f.buscado > 0 && p.tickCount % 60 == 0 && p.serverLevel().getDifficulty() != Difficulty.PEACEFUL)
            mandar(p, f.buscado);
    }

    /** Un coche patrulla desde lejos, con los agentes dentro. */
    private static void mandar(ServerPlayer p, int estrellas) {
        ServerLevel level = p.serverLevel();
        List<AgenteEntity> cerca = level.getEntitiesOfClass(AgenteEntity.class, p.getBoundingBox().inflate(72), a -> a.isAlive() && a.clase() != AgenteEntity.GUARDIA);
        List<AerococheEntity> coches = level.getEntitiesOfClass(AerococheEntity.class, p.getBoundingBox().inflate(110, 90, 110), c -> c.modo() == AerococheEntity.POLICIA && c.trabajando());
        int vienen = 0;
        for (AerococheEntity c : coches)
            vienen += c.agentes();
        if (coches.size() >= COCHES[estrellas] || cerca.size() + vienen >= AGENTES[estrellas])
            return;
        patrulla(level, p, Math.min(2 + estrellas / 2, AGENTES[estrellas] - cerca.size() - vienen), estrellas >= 4);
    }

    public static AerococheEntity patrulla(ServerLevel level, ServerPlayer p, int agentes, boolean duros) {
        AerococheEntity c = CromoRegistro.AEROCOCHE.get().create(level);
        double a = level.random.nextDouble() * Mth.TWO_PI, d = 58 + level.random.nextDouble() * 16;
        double x = p.getX() + Math.cos(a) * d, z = p.getZ() + Math.sin(a) * d;
        c.policia(p, agentes, duros);
        // llegan por encima de los tejados, y bajan a la calle más cercana
        c.moveTo(x, Math.max(p.getY() + 40, level.hasChunkAt(BlockPos.containing(x, 0, z)) ? level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)) + 6 : 120), z, 0, 0);
        level.addFreshEntity(c);
        level.playSound(null, p.getX(), p.getY() + 12, p.getZ(), CromoRegistro.SON_SIRENA.get(), SoundSource.HOSTILE, 3, 1);
        return c;
    }

    /** El sitio de la calzada más cercano: por donde pueden bajar. */
    static Vec3 calzada(double x, double z) {
        double u = Mth.positiveModulo(x, Plano.MANZANA), v = Mth.positiveModulo(z, Plano.MANZANA);
        double du = Math.min(Math.abs(u - 7), Plano.MANZANA + 7 - u), dv = Math.min(Math.abs(v - 7), Plano.MANZANA + 7 - v);
        if (du < dv)
            return new Vec3(x - u + (u > Plano.MANZANA / 2 + 7 ? Plano.MANZANA : 0) + 7, Ciudad.CALLE, z);
        return new Vec3(x, Ciudad.CALLE, z - v + (v > Plano.MANZANA / 2 + 7 ? Plano.MANZANA : 0) + 7);
    }

    /** Matar a alguien en la ciudad se paga. Y si te matan a ti, se acabó la persecución. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void alMorir(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            Ficha f = Ficha.de(p);
            f.buscado = 0;
            f.calma = 0;
            Encargos.haMuerto(p);
            return;
        }
        if (event.getSource().getEntity() instanceof ServerPlayer p && Ciudad.es(p.level())) {
            if (event.getEntity() instanceof CiudadanoEntity)
                delito(p, 1, "Asesinato");
            else if (event.getEntity() instanceof AgenteEntity)
                delito(p, 1, "Atacar a la policía");
        }
    }
}
