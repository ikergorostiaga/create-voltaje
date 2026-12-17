package com.voltaje.escudo;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.MejoraItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Escudo de energía: mientras tiene energía, no aparecen monstruos en su radio y echa a los que entran.
 * Con mejoras de área llega más lejos.
 */
public class EscudoBlockEntity extends MaquinaGranja {

    /** Escudos encendidos ahora mismo (para cancelar la aparición de monstruos). */
    private static final Set<EscudoBlockEntity> ACTIVOS = ConcurrentHashMap.newKeySet();

    private int timer = 0;

    public EscudoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 200_000, 0, 0);
    }

    @Override
    protected String nombre() {
        return "Escudo de energía";
    }

    @Override
    public boolean aceptaMejora(MejoraItem.Tipo tipo) {
        return tipo != MejoraItem.Tipo.VELOCIDAD;
    }

    public int radioEscudo() {
        return VoltajeConfig.get(VoltajeConfig.ESCUDO_RADIO) + extraArea();
    }

    /** Si algún escudo encendido protege ese punto. */
    public static boolean protege(Level level, double x, double y, double z) {
        for (EscudoBlockEntity e : ACTIVOS) {
            if (e.isRemoved() || e.level != level || !e.trabajando)
                continue;
            int r = e.radioEscudo();
            BlockPos p = e.worldPosition;
            double dx = x - (p.getX() + 0.5), dy = y - (p.getY() + 0.5), dz = z - (p.getZ() + 0.5);
            if (dx * dx + dy * dy + dz * dz <= (double) r * r)
                return true;
        }
        return false;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (!gastar(VoltajeConfig.get(VoltajeConfig.ESCUDO_FE_PER_TICK))) {
            trabajando = false;
            ACTIVOS.remove(this);
            return;
        }
        trabajando = true;
        ACTIVOS.add(this);
        if (++timer < 5)
            return;
        timer = 0;
        int r = radioEscudo();
        Vec3 centro = Vec3.atCenterOf(worldPosition);
        int fe = VoltajeConfig.get(VoltajeConfig.ESCUDO_FE_EMPUJON);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(worldPosition).inflate(r),
                m -> m instanceof Enemy && m.isAlive() && m.position().distanceToSqr(centro) < (double) r * r)) {
            if (!gastar(fe))
                break;
            Vec3 fuera = mob.position().subtract(centro).multiply(1, 0, 1);
            if (fuera.lengthSqr() < 0.01)
                fuera = new Vec3(1, 0, 0);
            fuera = fuera.normalize().scale(1.2);
            mob.setDeltaMovement(fuera.x, 0.4, fuera.z);
            mob.hurtMarked = true;
            mob.setTarget(null);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, mob.getX(), mob.getY() + mob.getBbHeight() / 2, mob.getZ(),
                    8, 0.3, 0.4, 0.3, 0.1);
            level.playSound(null, mob.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.3f, 2f);
        }
        // Chispas en el borde del escudo, para que se vea dónde llega
        if (level.getGameTime() % 20 == 0)
            for (int i = 0; i < 12; i++) {
                double a = level.random.nextDouble() * Math.PI * 2;
                level.sendParticles(ParticleTypes.END_ROD, centro.x + Math.cos(a) * r, centro.y + level.random.nextDouble() * 3,
                        centro.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        ACTIVOS.remove(this);
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Radio: " + radioEscudo() + " bloques").withStyle(ChatFormatting.GRAY));
    }
}
