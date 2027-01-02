package com.voltaje.enjambre.colmena;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Lo que hace un brote: crecer, cubrir el suelo de rojo y soltar crías cuando hay alguien cerca. */
public class BroteBlockEntity extends SmartBlockEntity {

    /** Hasta dónde llega su manto y cuántas crías tiene fuera como mucho. */
    public static final int RADIO = 8;
    private static final int CRIAS = 3;
    public int ticks = 0, edad = 0;

    public BroteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        edad = Math.min(edad + 1, 12_000);
        if (!(level instanceof ServerLevel l))
            return;
        if (ticks % 6 == 0)
            extender(l);
        if (ticks % 400 == 0)
            setChanged();
        if (ticks % 160 != 0 || l.getDifficulty() == Difficulty.PEACEFUL)
            return;
        Player p = Colmena.cerca(l, worldPosition, 26);
        if (p != null && l.getEntitiesOfClass(RivalEntity.class, new AABB(worldPosition).inflate(26)).size() < CRIAS)
            RivalEntity.soltar(l, worldPosition.getBottomCenter().add(0, 1, 0), worldPosition, p);
    }

    /** Una baldosa roja más, del centro hacia fuera. */
    private void extender(ServerLevel l) {
        double a = l.random.nextDouble() * Math.PI * 2, r = Math.sqrt(l.random.nextDouble()) * Math.min(RADIO, 1.5 + edad / 120.0);
        BlockPos q = worldPosition.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r));
        for (int y = 2; y >= -3; y--) {
            BlockPos s = q.above(y);
            BlockState st = l.getBlockState(s), m = EnjambreBlocks.MANTO_RIVAL.getDefaultState();
            if (st.is(m.getBlock()) || st.is(EnjambreBlocks.MANTO.get()))
                return;
            if ((st.isAir() || st.canBeReplaced() && st.getFluidState().isEmpty()) && m.canSurvive(l, s)) {
                l.setBlockAndUpdate(s, m);
                return;
            }
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel l) {
            l.playSound(null, worldPosition, EnjambreRegistro.SON_VACIO.get(), SoundSource.BLOCKS, 1.5f, 0.6f);
            Red.efecto(l, Red.ONDA, null, worldPosition.getBottomCenter(), 4, RivalEntity.ROJO);
        }
    }

    /** Lo que ha crecido, de 0 a 1. */
    public float crecido(float pt) {
        return Mth.clamp((edad + pt) / 200, 0.05f, 1);
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(2, 0, 2).expandTowards(0, 2.5, 0);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        t.putInt("Edad", edad);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        edad = t.getInt("Edad");
    }
}
