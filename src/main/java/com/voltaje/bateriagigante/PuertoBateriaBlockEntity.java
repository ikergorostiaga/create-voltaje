package com.voltaje.bateriagigante;

import com.voltaje.multibloque.Enlaces;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Pasa la energía al controlador de la batería gigante a la que pertenece. */
public class PuertoBateriaBlockEntity extends BlockEntity {

    public PuertoBateriaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private BateriaGiganteBlockEntity bateria() {
        return Enlaces.controlador(level, worldPosition, BateriaGiganteBlockEntity.class);
    }

    private boolean salida() {
        BlockState st = getBlockState();
        return st.hasProperty(PuertoBateriaBlock.SALIDA) && st.getValue(PuertoBateriaBlock.SALIDA);
    }

    private final IEnergyStorage energia = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean sim) {
            BateriaGiganteBlockEntity b = bateria();
            return b == null || salida() ? 0 : b.recibir(max, sim);
        }

        public int extractEnergy(int max, boolean sim) {
            BateriaGiganteBlockEntity b = bateria();
            return b == null || !salida() ? 0 : b.sacar(max, sim);
        }

        public int getEnergyStored() {
            BateriaGiganteBlockEntity b = bateria();
            return b == null ? 0 : b.energiaInt();
        }

        public int getMaxEnergyStored() {
            BateriaGiganteBlockEntity b = bateria();
            return b == null ? 0 : b.capacidadInt();
        }

        public boolean canExtract() {
            BateriaGiganteBlockEntity b = bateria();
            return b != null && b.formado() && salida();
        }

        public boolean canReceive() {
            BateriaGiganteBlockEntity b = bateria();
            return b != null && b.formado() && !salida();
        }
    };

    public IEnergyStorage getEnergyStorage() {
        return energia;
    }
}
