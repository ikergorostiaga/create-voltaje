package com.voltaje.infeccion.laboratorio;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.voltaje.infeccion.cura.EscanerItem;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

/** Para administradores: el laboratorio más cercano al centro del mundo, contando los sitios desde su esquina aunque el juego lo haya girado. */
public final class VerLaboratorio {

    private record Sitio(BlockPos esquina, Rotation giro) {
    }

    private static final Map<ServerLevel, Sitio> SITIOS = new HashMap<>();

    private VerLaboratorio() {
    }

    @Nullable
    private static Sitio buscar(ServerLevel l) {
        if (SITIOS.containsKey(l))
            return SITIOS.get(l);
        BlockPos p = l.findNearestMapStructure(EscanerItem.LABORATORIO, BlockPos.ZERO, 60, false);
        if (p == null)
            return null;
        var trozo = l.getChunk(p);
        for (var h : l.registryAccess().registryOrThrow(Registries.STRUCTURE).getTagOrEmpty(EscanerItem.LABORATORIO)) {
            var st = l.structureManager().getStartForStructure(SectionPos.bottomOf(trozo), h.value(), trozo);
            if (st != null && st.isValid() && st.getPieces().getFirst() instanceof PoolElementStructurePiece q) {
                Sitio s = new Sitio(q.getPosition(), q.getRotation());
                SITIOS.put(l, s);
                return s;
            }
        }
        return null;
    }

    /** Ese punto del laboratorio, en el mundo. */
    @Nullable
    public static Vec3 en(ServerLevel l, double x, double y, double z) {
        Sitio s = buscar(l);
        return s == null ? null : StructureTemplate.transform(new Vec3(x, y, z), Mirror.NONE, s.giro, BlockPos.ZERO).add(Vec3.atLowerCornerOf(s.esquina));
    }

    /** Pone al jugador en un punto, mirando a otro. */
    public static int mirar(ServerPlayer p, double[] n) {
        Vec3 a = en(p.serverLevel(), n[0], n[1], n[2]), b = en(p.serverLevel(), n[3], n[4], n[5]);
        if (a == null || b == null)
            return 0;
        p.teleportTo(p.serverLevel(), a.x, a.y, a.z, 0, 0);
        p.lookAt(EntityAnchorArgument.Anchor.EYES, b);
        p.connection.teleport(a.x, a.y, a.z, p.getYRot(), p.getXRot());
        return 1;
    }

    /** Da una orden como si estuviera en ese punto. */
    public static int orden(CommandSourceStack s, double x, double y, double z, String que) {
        Vec3 a = en(s.getLevel(), x, y, z);
        if (a == null)
            return 0;
        s.getServer().getCommands().performPrefixedCommand(s.withPosition(a), que);
        return 1;
    }
}
