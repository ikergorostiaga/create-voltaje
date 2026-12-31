package com.voltaje.infeccion.foco;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.mal.Enfermedad;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** El latido del corazón: más grande y más deprisa cuanto más ha crecido su foco. Lo que hace de verdad está en Foco. */
public class CorazonBlockEntity extends SmartBlockEntity {

    private int etapa = 0;
    public int ticks = 0;
    /** El tamaño con el que se dibuja, que cambia poco a poco. */
    public float talla = 0.6f, tallaAntes = 0.6f;

    public CorazonBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> b) {
    }

    public boolean dormido() {
        return getBlockState().hasProperty(CorazonBlock.DORMIDO) && getBlockState().getValue(CorazonBlock.DORMIDO);
    }

    public int etapa() {
        return etapa;
    }

    /** Para las escenas de ayuda y las fotos. */
    public void demo(int e) {
        etapa = e;
        talla = tallaAntes = quiere();
    }

    /** Los ticks entre latido y latido. */
    public int ritmo() {
        return dormido() ? 70 : 34 - etapa * 4;
    }

    /** El golpe del latido: de 0 a 1, con sus dos toques. */
    public float latido(float pt) {
        float t = (ticks + pt) % ritmo() / ritmo();
        return Math.max(golpe(t, 0.08f), 0.65f * golpe(t, 0.30f));
    }

    private static float golpe(float t, float c) {
        float x = (t - c) / 0.09f;
        return (float) Math.exp(-x * x);
    }

    private float quiere() {
        return dormido() ? 1.15f : 0.75f + etapa * 0.22f;
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        tallaAntes = talla;
        talla += (quiere() - talla) * 0.04f;
        if (level.isClientSide) {
            if (!dormido()) {
                if (ticks % ritmo() == 2)
                    level.playLocalSound(worldPosition, InfeccionRegistro.SON_LATIDO.get(), SoundSource.HOSTILE, 0.8f + etapa * 0.25f, 0.95f, false);
                if (level.random.nextInt(4) == 0)
                    level.addParticle(Enfermedad.VERDE, worldPosition.getX() + level.random.nextDouble() * 2 - 0.5, worldPosition.getY() + 0.5 + level.random.nextDouble(), worldPosition.getZ() + level.random.nextDouble() * 2 - 0.5, 0, 0.04, 0);
            }
            return;
        }
        if (ticks % 20 == 0 && level instanceof ServerLevel l && !dormido()) {
            Foco f = Focos.de(l).en(worldPosition);
            int e = f == null ? 1 : f.etapa();
            if (e != etapa) {
                etapa = e;
                sendData();
                setChanged();
            }
        }
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(2.5);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.write(t, r, red);
        t.putInt("Etapa", etapa);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.read(t, r, red);
        etapa = t.getInt("Etapa");
    }
}
