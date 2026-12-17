package com.voltaje.granja;

import com.voltaje.VoltajeConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Esquiladora y ordeñadora: esquila las ovejas de su área, ordeña las vacas con los cubos
 * vacíos que le metas y recoge del suelo la lana y los huevos.
 */
public class EsquiladoraBlockEntity extends MaquinaGranja {

    private int timer = 0;

    public EsquiladoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000, 2, 9);
    }

    @Override
    protected String nombre() {
        return "Esquiladora y ordeñadora";
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.is(Items.BUCKET);
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (++timer % 20 != 0)
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.ESQUILADORA_FE_POR_USO);
        if (!tieneEnergia(fe) || !hayHueco()) {
            trabajando = false;
            return;
        }
        trabajando = true;
        AABB zona = area(1, 2);

        // Ovejas: la lana cae al suelo y la recogemos justo después
        for (Sheep s : level.getEntitiesOfClass(Sheep.class, zona, Sheep::readyForShearing)) {
            s.shear(SoundSource.BLOCKS);
            gastar(fe);
            break;
        }

        // Vacas: un cubo de leche cada 5 segundos si hay cubos vacíos
        if (timer >= 100) {
            timer = 0;
            boolean hayVaca = !level.getEntitiesOfClass(Cow.class, zona, c -> c.isAlive() && !c.isBaby()).isEmpty();
            if (hayVaca && tieneEnergia(fe) && gastarEntrada(st -> st.is(Items.BUCKET))) {
                guardar(new ItemStack(Items.MILK_BUCKET));
                gastar(fe);
                level.playSound(null, worldPosition, SoundEvents.COW_MILK, SoundSource.BLOCKS, 0.6f, 1.0f);
            }
        }

        // Recoge la lana y los huevos del suelo
        for (ItemEntity ie : level.getEntitiesOfClass(ItemEntity.class, zona.inflate(1),
                e -> e.isAlive() && (e.getItem().is(ItemTags.WOOL) || e.getItem().is(Items.EGG)))) {
            ItemStack resto = meterEnSalidas(ie.getItem());
            if (resto.isEmpty())
                ie.discard();
            else
                ie.setItem(resto);
        }
    }
}
