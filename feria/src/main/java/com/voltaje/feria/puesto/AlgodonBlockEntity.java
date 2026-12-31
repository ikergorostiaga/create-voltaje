package com.voltaje.feria.puesto;

import java.util.List;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.AparatoBlockEntity;
import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.LogrosFeria;
import com.voltaje.feria.gente.Atraccion;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** El puesto de algodón de azúcar: con azúcar y energía va haciendo nubes del color que se elija. Los visitantes las compran. */
public class AlgodonBlockEntity extends AparatoBlockEntity implements Atraccion {

    public static final int CAPACIDAD = 40_000, ENTRA = 1_000, GASTO = 20, TARDA = 70, HECHOS = 12, CABE = 64;
    /** Los sabores: rosa, azul, amarillo y verde. */
    public static final int[] COLORES = { 0xFFFF9AC8, 0xFF8CD2FF, 0xFFFFE27A, 0xFFA8F0A0 };
    public static final String[] SABORES = { "Fresa", "Cielo", "Limón", "Menta" };

    public int azucar = 0, hechos = 0, avance = 0, sabor = 0;

    public AlgodonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, ENTRA);
    }

    public static final int SABOR = 0, METER = 1, COGER = 2;

    @Override
    public void ajustar(Player p, int campo, int valor) {
        switch (campo) {
            case SABOR -> sabor = Mth.clamp(valor, 0, COLORES.length - 1);
            case METER -> {
                int quiere = Math.min(CABE - azucar, p.hasInfiniteMaterials() ? CABE : p.getInventory().countItem(Items.SUGAR));
                if (quiere <= 0)
                    return;
                if (!p.hasInfiniteMaterials())
                    p.getInventory().clearOrCountMatchingItems(s -> s.is(Items.SUGAR), quiere, p.inventoryMenu.getCraftSlots());
                azucar += quiere;
                level.playSound(null, worldPosition, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.8f, 1.5f);
            }
            case COGER -> {
                if (hechos <= 0)
                    return;
                hechos--;
                ItemStack s = FeriaItems.ALGODON.asStack();
                s.set(FeriaRegistro.COLOR.get(), sabor);
                p.getInventory().placeItemBackInInventory(s);
                if (p instanceof ServerPlayer j)
                    LogrosFeria.dar(j, "algodon");
            }
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (azucar <= 0 || hechos >= HECHOS || !gastar(GASTO)) {
            avance = 0;
            return false;
        }
        if (++avance >= TARDA) {
            avance = 0;
            azucar--;
            hechos++;
            setChanged();
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        // la nube crece también entre aviso y aviso del servidor
        if (level != null && level.isClientSide && marcha)
            avance = (avance + 1) % TARDA;
    }

    public void alRomper() {
        if (azucar > 0)
            Block.popResource(level, worldPosition, new ItemStack(Items.SUGAR, azucar));
        if (hechos > 0)
            Block.popResource(level, worldPosition, new ItemStack(FeriaItems.ALGODON.get(), hechos));
    }

    @Override
    public Clase clase() {
        return Clase.PUESTO;
    }

    @Override
    public boolean funciona() {
        return hechos > 0;
    }

    @Override
    public float gusta() {
        return 6;
    }

    @Override
    public Vec3 cola() {
        Direction d = getBlockState().getValue(AparatoBlock.FRENTE);
        return new Vec3(worldPosition.getX() + 0.5 + d.getStepX() * 1.4, worldPosition.getY(), worldPosition.getZ() + 0.5 + d.getStepZ() * 1.4);
    }

    @Override
    public boolean subir(Entity e) {
        if (hechos <= 0)
            return false;
        hechos--;
        sendData();
        return true;
    }

    @Override
    public String nombre() {
        return "Algodón de azúcar";
    }

    @Override
    protected String estado() {
        return marcha ? "Haciendo algodón" : hechos >= HECHOS ? "Lleno" : azucar <= 0 ? "Sin azúcar" : "Sin energía";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Azúcar: " + azucar + " · Hechos: " + hechos).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.write(tag, r, clientPacket);
        tag.putIntArray("Algodon", new int[] { azucar, hechos, avance, sabor });
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.read(tag, r, clientPacket);
        int[] a = tag.getIntArray("Algodon");
        if (a.length == 4) {
            azucar = a[0];
            hechos = a[1];
            avance = a[2];
            sabor = Mth.clamp(a[3], 0, COLORES.length - 1);
        }
    }
}
