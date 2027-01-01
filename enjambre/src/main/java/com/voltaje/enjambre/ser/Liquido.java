package com.voltaje.enjambre.ser;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.WaterloggedTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.Tags;

/** La forma líquida: un charco que cabe por media rendija, sube por las paredes y se cuela por las rejas. */
public final class Liquido {

    private Liquido() {
    }

    static boolean cabe(ServerPlayer p, EntityDimensions d) {
        return p.level().noCollision(p, d.makeBoundingBox(p.position()).deflate(0.002));
    }

    public static void cambiar(ServerPlayer p, Cuerpo c) {
        if (c.liquido) {
            salir(p, c);
            return;
        }
        if (!c.sabe(Habilidad.LIQUIDO) || !c.formado() || p.isPassenger() || c.golpe > 0)
            return;
        if (c.masa < 6) {
            Cuerpo.decir(p, "No nos queda masa para eso. Absorbe algo");
            return;
        }
        Ataques.soltar(p, c);
        c.criatura = "";
        c.titan = false;
        c.liquido = true;
        c.absorbe = false;
        p.getAbilities().flying &= p.isCreative();
        cambiado(p, c, 0.8f);
        Logros.dar(p, "liquido");
    }

    private static void cambiado(ServerPlayer p, Cuerpo c, float tono) {
        c.medir(p);
        CuerpoEventos.fuerza(p, c);
        Red.efecto(p.serverLevel(), Red.SALPICA, p, p.position(), 0.5f, c.color);
        Ataques.sonar(p, EnjambreRegistro.SON_LIQUIDO.get(), 0.9f, tono);
        c.avisar();
    }

    /** Vuelve a ponerse de pie, si hay sitio (aunque sea a gatas). */
    public static boolean salir(ServerPlayer p, Cuerpo c) {
        if (!c.liquido)
            return true;
        boolean depie = cabe(p, p.getDimensions(Pose.STANDING));
        if (!depie && !cabe(p, p.getDimensions(Pose.SWIMMING))) {
            Cuerpo.decir(p, "Aquí de pie no cabemos");
            return false;
        }
        c.liquido = false;
        if (!depie)
            p.setPose(Pose.SWIMMING);
        cambiado(p, c, 1.25f);
        return true;
    }

    static void tick(ServerPlayer p, Cuerpo c) {
        if (!c.liquido)
            return;
        c.masa = Math.max(0, c.masa - 0.012f);
        p.fallDistance = 0;
        if (c.masa < 2)
            salir(p, c);
    }

    /** El botón derecho hecho un charco: sale de golpe hacia arriba, con pinchos alrededor. */
    static boolean emerger(ServerPlayer p, Cuerpo c) {
        if (c.masa < 5 || !salir(p, c))
            return false;
        if (!p.hasInfiniteMaterials())
            c.masa -= 4;
        ServerLevel l = p.serverLevel();
        for (int i = 0; i < 7; i++) {
            double a = Math.PI * 2 * i / 7, x = p.getX() + Math.cos(a) * 1.5, z = p.getZ() + Math.sin(a) * 1.5;
            Red.efecto(l, Red.PINCHO, p, new Vec3(x, p.getY(), z), 0.8f, c.color);
        }
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(2.3, 1, 2.3), v -> Ataques.vale(p, v))) {
            Vec3 d = v.position().subtract(p.position());
            Ataques.herir(p, v, 7 + 2.5f * c.nivel(Habilidad.FILO), d.horizontalDistance() < 0.1 ? Ataques.llano(p) : d.normalize(), 0.7, 0.55);
        }
        Ataques.sonar(p, EnjambreRegistro.SON_PINCHO.get(), 1, 0.8f);
        return true;
    }

    /** Por lo que se cuela: puertas, trampillas, vallas, rejas y hojas. Por el cristal, no. */
    public static boolean poroso(BlockState st) {
        return st.is(BlockTags.DOORS) || st.is(BlockTags.TRAPDOORS) || st.is(BlockTags.FENCES) || st.is(BlockTags.FENCE_GATES) || st.is(BlockTags.LEAVES) || st.getBlock() instanceof WaterloggedTransparentBlock
                || st.getBlock() instanceof IronBarsBlock && !st.is(Tags.Blocks.GLASS_PANES);
    }

    /** Empuja contra algo con agujeros: aparece al otro lado. */
    public static boolean filtrar(ServerPlayer p, Cuerpo c, Direction d) {
        if (!c.liquido || c.nivel(Habilidad.LIQUIDO) < 2 || c.masa < 2)
            return false;
        ServerLevel l = p.serverLevel();
        AABB caja = p.getBoundingBox().deflate(0.01);
        Vec3 v = Vec3.atLowerCornerOf(d.getNormal());
        boolean dentro = false;
        for (double s = 0.1; s <= 2.9; s += 0.1) {
            AABB x = caja.move(v.scale(s));
            VoxelShape yo = Shapes.create(x);
            boolean libre = true;
            for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(x.minX, x.minY - 0.6, x.minZ), BlockPos.containing(x.maxX, x.maxY, x.maxZ))) {
                BlockState st = l.getBlockState(q);
                VoxelShape f = st.getCollisionShape(l, q);
                if (f.isEmpty() || !Shapes.joinIsNotEmpty(f.move(q.getX(), q.getY(), q.getZ()), yo, BooleanOp.AND))
                    continue;
                if (!poroso(st))
                    return false;
                libre = false;
            }
            if (!libre)
                dentro = true;
            else if (dentro) {
                Red.efecto(l, Red.SALPICA, p, p.position(), 0.3f, c.color);
                p.teleportTo(p.getX() + v.x * s, p.getY() + v.y * s, p.getZ() + v.z * s);
                c.masa -= 0.5f;
                Ataques.sonar(p, EnjambreRegistro.SON_LIQUIDO.get(), 0.6f, 1.5f);
                Logros.dar(p, "rendija");
                return true;
            }
        }
        return false;
    }
}
