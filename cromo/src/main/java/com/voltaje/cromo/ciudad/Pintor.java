package com.voltaje.cromo.ciudad;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;

/**
 * Dibuja en un chunk y solo en ese: quien construye pinta el edificio entero y aquí se recorta lo que cae fuera. Con {@link #marco} se
 * puede dibujar un local mirando siempre al norte, y él lo gira y lo pone en su sitio.
 */
public final class Pintor {

    private final ChunkAccess chunk;
    private final int x0, z0, x1, z1, abajo, arriba;
    private final it.unimi.dsi.fastutil.longs.LongOpenHashSet conDatos = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
    private final BlockPos.MutableBlockPos aqui = new BlockPos.MutableBlockPos();

    public Pintor(ChunkAccess chunk) {
        this.chunk = chunk;
        x0 = chunk.getPos().getMinBlockX();
        z0 = chunk.getPos().getMinBlockZ();
        x1 = x0 + 15;
        z1 = z0 + 15;
        abajo = chunk.getMinBuildHeight();
        arriba = chunk.getMaxBuildHeight() - 1;
    }

    public boolean toca(int xa, int za, int xb, int zb) {
        return xa <= x1 && xb >= x0 && za <= z1 && zb >= z0;
    }

    public void b(int x, int y, int z, BlockState st) {
        if (x < x0 || x > x1 || z < z0 || z > z1 || y < abajo || y > arriba)
            return;
        LevelChunkSection s = chunk.getSection(chunk.getSectionIndex(y));
        s.setBlockState(x & 15, y & 15, z & 15, st, false);
        // si aquí había algo con datos y se pinta encima, los datos sobran
        if (!conDatos.isEmpty() && conDatos.remove(BlockPos.asLong(x, y, z)))
            chunk.removeBlockEntity(new BlockPos(x, y, z));
        if (st.getBlock() instanceof net.minecraft.world.level.block.EntityBlock e && e.newBlockEntity(aqui.set(x, y, z).immutable(), st) != null) {
            CompoundTag t = new CompoundTag();
            t.putString("id", "DUMMY");
            datos(x, y, z, t);
        }
    }

    public BlockState que(int x, int y, int z) {
        return chunk.getBlockState(aqui.set(x, y, z));
    }

    /** Un bloque con cosas dentro: el "id" de los datos es el de su block entity. */
    void b(int x, int y, int z, BlockState st, CompoundTag t) {
        if (x < x0 || x > x1 || z < z0 || z > z1 || y < abajo || y > arriba)
            return;
        b(x, y, z, st);
        datos(x, y, z, t);
    }

    private void datos(int x, int y, int z, CompoundTag t) {
        t.putInt("x", x);
        t.putInt("y", y);
        t.putInt("z", z);
        chunk.setBlockEntityNbt(t);
        conDatos.add(BlockPos.asLong(x, y, z));
    }

    /** De esquina a esquina, las dos incluidas. */
    public void caja(int xa, int ya, int za, int xb, int yb, int zb, BlockState st) {
        int xi = Math.max(xa, x0), xf = Math.min(xb, x1), zi = Math.max(za, z0), zf = Math.min(zb, z1), yi = Math.max(ya, abajo), yf = Math.min(yb, arriba);
        for (int y = yi; y <= yf; y++)
            for (int z = zi; z <= zf; z++)
                for (int x = xi; x <= xf; x++)
                    b(x, y, z, st);
    }

    /** Las cuatro paredes de una caja, sin suelo ni techo. */
    void muros(int xa, int ya, int za, int xb, int yb, int zb, BlockState st) {
        caja(xa, ya, za, xb, yb, za, st);
        caja(xa, ya, zb, xb, yb, zb, st);
        caja(xa, ya, za, xa, yb, zb, st);
        caja(xb, ya, za, xb, yb, zb, st);
    }

    void gente(double x, double y, double z, float giro, CompoundTag t) {
        if (x < x0 || x >= x1 + 1 || z < z0 || z >= z1 + 1 || !(chunk instanceof ProtoChunk p))
            return;
        ListTag pos = new ListTag(), rot = new ListTag();
        pos.add(DoubleTag.valueOf(x));
        pos.add(DoubleTag.valueOf(y));
        pos.add(DoubleTag.valueOf(z));
        rot.add(FloatTag.valueOf(giro));
        rot.add(FloatTag.valueOf(0));
        t.put("Pos", pos);
        t.put("Rotation", rot);
        p.addEntity(t);
    }

    /** Un sitio para dibujar mirando al norte: u de oeste a este, v hacia dentro (al sur), y desde el suelo de la calle. */
    Marco marco(int ox, int oz, boolean alSur) {
        return new Marco(ox, oz, alSur);
    }

    final class Marco {

        private final int ox, oz, signo;
        private final Rotation giro;

        private Marco(int ox, int oz, boolean alSur) {
            this.ox = ox;
            this.oz = oz;
            signo = alSur ? -1 : 1;
            giro = alSur ? Rotation.CLOCKWISE_180 : Rotation.NONE;
        }

        void b(int u, int y, int v, BlockState st) {
            Pintor.this.b(ox + u * signo, Plano.SUELO + y, oz + v * signo, st.rotate(giro));
        }

        void b(int u, int y, int v, Block b) {
            b(u, y, v, b.defaultBlockState());
        }

        void b(int u, int y, int v, BlockState st, CompoundTag t) {
            Pintor.this.b(ox + u * signo, Plano.SUELO + y, oz + v * signo, st.rotate(giro), t);
        }

        void caja(int u0, int y0, int v0, int u1, int y1, int v1, BlockState st) {
            int xa = ox + u0 * signo, xb = ox + u1 * signo, za = oz + v0 * signo, zb = oz + v1 * signo;
            Pintor.this.caja(Math.min(xa, xb), Plano.SUELO + y0, Math.min(za, zb), Math.max(xa, xb), Plano.SUELO + y1, Math.max(za, zb), st.rotate(giro));
        }

        void caja(int u0, int y0, int v0, int u1, int y1, int v1, Block b) {
            caja(u0, y0, v0, u1, y1, v1, b.defaultBlockState());
        }

        /** Giro 0: mira hacia la calle. */
        void gente(double u, double y, double v, float yaw, CompoundTag t) {
            Pintor.this.gente(ox + 0.5 + (u) * signo, Plano.SUELO + y, oz + 0.5 + (v) * signo, (signo > 0 ? 180 : 0) + yaw, t);
        }
    }

    int seccion(int y) {
        return SectionPos.blockToSectionCoord(y);
    }
}
