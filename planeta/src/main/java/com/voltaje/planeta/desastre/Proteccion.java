package com.voltaje.planeta.desastre;

import java.util.HashMap;
import java.util.Map;

import com.voltaje.planeta.VoltajePlaneta;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Qué se puede llevar por delante un desastre y qué no: las zonas de los estabilizadores, los bloques reforzados y las máquinas. */
public final class Proteccion {

    public static final TagKey<Block> RESISTE = TagKey.create(Registries.BLOCK, VoltajePlaneta.rl("resiste_desastres"));

    private static final Map<ResourceKey<Level>, Map<BlockPos, Integer>> ZONAS = new HashMap<>();

    private Proteccion() {
    }

    /** Un estabilizador en marcha, con su radio. Con radio 0 se quita. */
    public static void zona(Level l, BlockPos p, int radio) {
        Map<BlockPos, Integer> m = ZONAS.computeIfAbsent(l.dimension(), k -> new HashMap<>());
        if (radio > 0)
            m.put(p.immutable(), radio);
        else
            m.remove(p);
    }

    public static void olvidar() {
        ZONAS.clear();
    }

    /** Si ese sitio está dentro de la zona de un estabilizador: un cilindro igual de alto que de ancho. */
    public static boolean cubre(Level l, BlockPos p) {
        Map<BlockPos, Integer> m = ZONAS.get(l.dimension());
        if (m == null || m.isEmpty())
            return false;
        for (var z : m.entrySet()) {
            double dx = p.getX() - z.getKey().getX(), dz = p.getZ() - z.getKey().getZ();
            int r = z.getValue();
            if (dx * dx + dz * dz <= (r + 0.5) * (r + 0.5) && Math.abs(p.getY() - z.getKey().getY()) <= r)
                return true;
        }
        return false;
    }

    /** Si el mundo deja que las cosas rompan bloques. */
    public static boolean rompe(ServerLevel l) {
        return l.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** Lo que un desastre puede tocar: nunca las máquinas y los cofres, ni lo reforzado, ni lo irrompible, ni lo que está protegido. */
    public static boolean tocable(ServerLevel l, BlockPos p, BlockState st) {
        if (st.isAir() || st.hasBlockEntity() || st.getBlock() instanceof LiquidBlock || st.is(RESISTE))
            return false;
        float d = st.getDestroySpeed(l, p);
        return d >= 0 && d < 40 && !cubre(l, p);
    }

    /** Lo que se cae solo con mirarlo: plantas, hojas, cristales, antorchas... */
    public static boolean flojo(ServerLevel l, BlockPos p, BlockState st) {
        return st.is(BlockTags.LEAVES) || st.canBeReplaced() || st.getDestroySpeed(l, p) <= 0.31f;
    }

    /** Si el viento de esa fuerza se lo lleva. (La roca del suelo no: solo lo construido.) */
    public static boolean vuela(ServerLevel l, BlockPos p, BlockState st, int fuerza, RandomSource azar) {
        if (!tocable(l, p, st))
            return false;
        if (flojo(l, p, st))
            return true;
        float d = st.getDestroySpeed(l, p);
        if (st.is(BlockTags.MINEABLE_WITH_PICKAXE))
            return fuerza >= 4 && d <= (fuerza == 4 ? 2.1f : 5.1f) && !st.is(BlockTags.BASE_STONE_OVERWORLD) && !st.is(BlockTags.BASE_STONE_NETHER);
        if (st.is(BlockTags.MINEABLE_WITH_SHOVEL))
            return fuerza >= 4 && azar.nextInt(8) == 0;
        return d <= (fuerza == 1 ? 0.31f : fuerza == 2 ? 1.1f : 4);
    }

    /** Si un temblor de esa fuerza lo puede soltar de un techo. */
    public static boolean seCae(ServerLevel l, BlockPos p, BlockState st, int fuerza) {
        return tocable(l, p, st) && st.isCollisionShapeFullBlock(l, p) && st.getDestroySpeed(l, p) <= (fuerza >= 4 ? 3.1f : 2.1f);
    }

    /** Si ese ser está a cubierto de lo que venga desde ahí: con techo, y con algo en medio. */
    public static boolean aCubierto(Entity e, Vec3 centro) {
        Level l = e.level();
        if (cubre(l, e.blockPosition()))
            return true;
        BlockPos cabeza = BlockPos.containing(e.getEyePosition());
        if (l.canSeeSky(cabeza))
            return false;
        Vec3 ojos = e.getEyePosition(), hasta = new Vec3(centro.x, e.getY() + 3, centro.z), d = hasta.subtract(ojos);
        if (d.length() > 14)
            hasta = ojos.add(d.normalize().scale(14));
        return l.clip(new ClipContext(ojos, hasta, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e)).getType() != HitResult.Type.MISS;
    }
}
