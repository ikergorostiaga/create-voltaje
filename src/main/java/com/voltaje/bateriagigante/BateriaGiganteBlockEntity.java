package com.voltaje.bateriagigante;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;
import com.voltaje.multibloque.Cuboide;
import com.voltaje.multibloque.Enlaces;
import com.voltaje.multibloque.Parte;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** La batería gigante: guarda la energía de todas las celdas que tenga dentro. Entra y sale por los puertos. */
public class BateriaGiganteBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private long energia = 0, capacidad = 0;
    private int celdas = 0, celdasAnti = 0;
    private boolean formado = false;
    private String fallo = "", tam = "";
    private int timer = 0;
    private long entra = 0, sale = 0;
    private int entraMostrar = 0, saleMostrar = 0;
    /** Solo en el servidor. */
    private List<BlockPos> paredes = new ArrayList<>();
    private final List<BlockPos> puertos = new ArrayList<>();
    private Cuboide caja;

    public BateriaGiganteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public static boolean esPared(BlockState st) {
        return st.is(VoltajeBlocks.BATERIA_GIGANTE_CARCASA.get()) || st.is(VoltajeBlocks.BATERIA_GIGANTE_CRISTAL.get())
                || st.is(VoltajeBlocks.BATERIA_GIGANTE_PUERTO.get());
    }

    private static boolean dentro(BlockState st) {
        return st.isAir() || st.is(VoltajeBlocks.CELDA_BATERIA.get()) || st.is(VoltajeBlocks.CELDA_ANTIMATERIA.get());
    }

    public void comprobar() {
        if (level == null || level.isClientSide)
            return;
        Direction fuera = getBlockState().getValue(BateriaGiganteBlock.FACING);
        Cuboide c = Cuboide.buscar(level, worldPosition, fuera, 3, 9, BateriaGiganteBlockEntity::esPared,
                BateriaGiganteBlockEntity::dentro);
        int n = 0, na = 0;
        if (c.ok())
            for (BlockPos p : c.interior) {
                BlockState st = level.getBlockState(p);
                if (st.is(VoltajeBlocks.CELDA_BATERIA.get()))
                    n++;
                else if (st.is(VoltajeBlocks.CELDA_ANTIMATERIA.get()))
                    na++;
            }
        boolean ok = c.ok() && n + na > 0;
        fallo = !c.ok() ? c.error : (n + na == 0 ? "Pon celdas de batería dentro" : "");
        List<BlockPos> antes = paredes;
        if (ok) {
            boolean igual = formado && c.paredes.equals(paredes);
            caja = c;
            celdas = n;
            celdasAnti = na;
            capacidad = (long) n * VoltajeConfig.get(VoltajeConfig.BATERIA_GIGANTE_CELDA)
                    + (long) na * VoltajeConfig.get(VoltajeConfig.BATERIA_GIGANTE_CELDA_ANTI);
            energia = Math.min(energia, capacidad);
            tam = c.ancho() + "x" + c.alto() + "x" + c.largo();
            if (!igual) {
                Enlaces.quitar(level, puertos, worldPosition);
                puertos.clear();
                for (BlockPos p : c.paredes)
                    if (level.getBlockState(p).is(VoltajeBlocks.BATERIA_GIGANTE_PUERTO.get()))
                        puertos.add(p);
                Enlaces.poner(level, puertos, worldPosition);
                paredes = new ArrayList<>(c.paredes);
                List<BlockPos> sobran = new ArrayList<>(antes);
                sobran.removeAll(paredes);
                Parte.soltar(level, sobran);
                Parte.marcar(level, paredes, c.min, c.max);
            }
        } else if (formado || !paredes.isEmpty()) {
            Enlaces.quitar(level, puertos, worldPosition);
            puertos.clear();
            Parte.soltar(level, paredes);
            paredes = new ArrayList<>();
            caja = null;
            capacidad = 0;
        }
        if (ok != formado) {
            formado = ok;
            estado();
        }
        sendData();
    }

    /** El controlador se ha roto. */
    public void deshacer() {
        if (level == null || level.isClientSide)
            return;
        Enlaces.quitar(level, puertos, worldPosition);
        Parte.soltar(level, paredes);
        puertos.clear();
        paredes = new ArrayList<>();
        formado = false;
    }

    private void estado() {
        BlockState st = getBlockState();
        int carga = !formado || capacidad <= 0 ? 0 : (int) Math.round(energia * 8.0 / capacidad);
        BlockState nuevo = st.setValue(BateriaGiganteBlock.FORMADO, formado).setValue(BateriaGiganteBlock.CARGA, carga);
        if (nuevo != st)
            level.setBlock(worldPosition, nuevo, Block.UPDATE_ALL);
    }

    // ------------------------------------------------------------ lo que usan los puertos
    public int recibir(int max, boolean simular) {
        if (!formado)
            return 0;
        long n = Math.min(Math.min(max, VoltajeConfig.get(VoltajeConfig.BATERIA_GIGANTE_TRANSFER)), capacidad - energia);
        if (n <= 0)
            return 0;
        if (!simular) {
            energia += n;
            entra += n;
            setChanged();
        }
        return (int) n;
    }

    public int sacar(int max, boolean simular) {
        if (!formado)
            return 0;
        long n = Math.min(Math.min(max, VoltajeConfig.get(VoltajeConfig.BATERIA_GIGANTE_TRANSFER)), energia);
        if (n <= 0)
            return 0;
        if (!simular) {
            energia -= n;
            sale += n;
            setChanged();
        }
        return (int) n;
    }

    public int energiaInt() {
        return (int) Math.min(Integer.MAX_VALUE, energia);
    }

    public int capacidadInt() {
        return (int) Math.min(Integer.MAX_VALUE, capacidad);
    }

    public boolean formado() {
        return formado;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (++timer == 1 || timer % 40 == 0)
            comprobar();
        if (formado && caja != null)
            for (BlockPos p : puertos) {
                if (energia <= 0)
                    break;
                BlockState st = level.getBlockState(p);
                if (!st.hasProperty(PuertoBateriaBlock.SALIDA) || !st.getValue(PuertoBateriaBlock.SALIDA))
                    continue;
                Direction d = Cuboide.haciaFuera(caja, p);
                if (d == null)
                    continue;
                IEnergyStorage t = level.getCapability(Capabilities.EnergyStorage.BLOCK, p.relative(d), d.getOpposite());
                if (t != null && t.canReceive()) {
                    int puede = (int) Math.min(energia, VoltajeConfig.get(VoltajeConfig.BATERIA_GIGANTE_TRANSFER));
                    int dado = t.receiveEnergy(puede, false);
                    energia -= dado;
                    sale += dado;
                }
            }
        if (timer % 20 == 0) {
            entraMostrar = (int) (entra / 20);
            saleMostrar = (int) (sale / 20);
            entra = sale = 0;
            estado();
            sendData();
        }
        if (formado && (entraMostrar > 0 || saleMostrar > 0))
            com.voltaje.sonido.VoltajeSonidos.cada(level, worldPosition, com.voltaje.sonido.VoltajeSonidos.BATERIA, 40, 0.5f, 0.6f);
        setChanged();
    }

    public String estadoTexto() {
        if (!formado)
            return "Batería gigante sin montar: " + (fallo.isEmpty() ? "falta la estructura" : fallo);
        return "Batería gigante " + tam + ": " + energia + " / " + capacidad + " FE";
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Batería gigante").withStyle(ChatFormatting.WHITE));
        if (!formado) {
            tooltip.add(Component.literal("    Sin montar").withStyle(ChatFormatting.RED));
            if (!fallo.isEmpty())
                tooltip.add(Component.literal("    " + fallo).withStyle(ChatFormatting.DARK_GRAY));
            return true;
        }
        tooltip.add(Component.literal("    Tamaño: " + tam + " (" + celdas + " celdas" + (celdasAnti > 0 ? ", " + celdasAnti + " de antimateria" : "") + ")")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + String.format("%,d", energia) + " / " + String.format("%,d", capacidad) + " FE")
                .withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Entra: " + entraMostrar + " FE/t   Sale: " + saleMostrar + " FE/t").withStyle(ChatFormatting.AQUA));
        return true;
    }

    /** Al romper el controlador, la energía se queda guardada en el objeto. */
    @Override
    protected void collectImplicitComponents(net.minecraft.core.component.DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        CompoundTag tag = new CompoundTag();
        tag.putLong("Energia", energia);
        net.minecraft.world.level.block.entity.BlockEntity.addEntityType(tag, getType());
        components.set(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA, net.minecraft.world.item.component.CustomData.of(tag));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Energia", energia);
        if (clientPacket) {
            tag.putLong("Capacidad", capacidad);
            tag.putBoolean("Formado", formado);
            tag.putString("Fallo", fallo);
            tag.putString("Tam", tam);
            tag.putInt("Celdas", celdas);
            tag.putInt("CeldasAnti", celdasAnti);
            tag.putInt("Entra", entraMostrar);
            tag.putInt("Sale", saleMostrar);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energia = tag.getLong("Energia");
        if (clientPacket) {
            capacidad = tag.getLong("Capacidad");
            formado = tag.getBoolean("Formado");
            fallo = tag.getString("Fallo");
            tam = tag.getString("Tam");
            celdas = tag.getInt("Celdas");
            celdasAnti = tag.getInt("CeldasAnti");
            entraMostrar = tag.getInt("Entra");
            saleMostrar = tag.getInt("Sale");
        }
    }
}
