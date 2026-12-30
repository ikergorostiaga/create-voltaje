package com.voltaje.jurasico.parque;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.gigante.Gigante;
import com.voltaje.jurasico.JurasicoBlocks;
import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class PuertaParqueBlockEntity extends SmartBlockEntity implements TieneEnergia, IHaveGoggleInformation {

    /** Lo que tarda en abrirse y lo que gasta por tick mientras se mueve. */
    public static final int TARDA = 70, GASTA = 30;

    private final MotorEnergyStorage energia = new MotorEnergyStorage(40_000, 2_000);
    private boolean abriendo = false, senal = false, montada = false;
    private int avance = 0, avanceAntes = 0;
    private String nombre = "PARQUE JURÁSICO";

    public PuertaParqueBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energia;
    }

    public String nombre() {
        return nombre;
    }

    void ponerNombre(String n) {
        nombre = n.substring(0, Math.min(22, n.length()));
        setChanged();
        sendData();
    }

    /** Lo abierta que está, de 0 a 1. */
    public float abierta(float pt) {
        float x = Mth.lerp(pt, avanceAntes, avance) / TARDA;
        return x * x * (3 - 2 * x);
    }

    void usar(Player p) {
        if (energia.getEnergyStored() < GASTA * TARDA)
            p.displayClientMessage(Component.literal("La puerta no tiene corriente").withStyle(ChatFormatting.RED), true);
        else
            mover(!abriendo);
    }

    /** Para las escenas de Ponder. */
    public void demo(boolean abre) {
        abriendo = abre;
        energia.setEnergy(40_000);
    }

    private void mover(boolean abre) {
        if (abre == abriendo || level == null)
            return;
        abriendo = abre;
        BlockPos m = medio(3);
        level.playSound(null, m, JurasicoRegistro.SON_PORTON.get(), SoundSource.BLOCKS, 3, abre ? 1 : 0.92f);
        if (abre)
            ponerHojas(true);
        setChanged();
        sendData();
    }

    private Direction frente() {
        return getBlockState().getValue(Gigante.FRENTE);
    }

    private BlockPos medio(int y) {
        return worldPosition.relative(PuertaParqueBlock.lado(frente()), PuertaParqueBlock.ANCHO / 2).above(y);
    }

    void ponerHojas(boolean abierta) {
        if (level == null || level.isClientSide)
            return;
        BlockState h = JurasicoBlocks.HOJA_PUERTA.getDefaultState().setValue(HojaPuertaBlock.EJE, PuertaParqueBlock.lado(frente()).getAxis()).setValue(HojaPuertaBlock.ABIERTA, abierta);
        for (BlockPos d : PuertaParqueBlock.hojas(frente())) {
            BlockPos q = worldPosition.offset(d);
            BlockState st = level.getBlockState(q);
            if (st != h && (st.getBlock() instanceof HojaPuertaBlock || st.canBeReplaced()))
                level.setBlock(q, h, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        avanceAntes = avance;
        if (level.isClientSide) {
            int meta = abriendo ? TARDA : 0;
            if (avance != meta && energia.getEnergyStored() >= GASTA)
                avance += abriendo ? 1 : -1;
            antorchas();
            return;
        }
        if (!montada) {
            // la que viene en una estructura solo trae este bloque: lo demás lo pone ella la primera vez
            montada = true;
            if (getBlockState().getBlock() instanceof Gigante g && !level.getBlockState(worldPosition.above()).is(com.voltaje.VoltajeBlocks.PIEZA_GIGANTE.get())) {
                g.montar(level, worldPosition, getBlockState());
                ponerHojas(avance > 0);
            }
        }
        if (level.getGameTime() % 10 == 0) {
            boolean ahora = getBlockState().getBlock() instanceof Gigante g && g.senal(level, worldPosition, getBlockState());
            if (ahora != senal) {
                senal = ahora;
                if (energia.getEnergyStored() >= GASTA * TARDA)
                    mover(ahora);
            }
        }
        int meta = abriendo ? TARDA : 0;
        if (avance == meta) {
            if (level.getGameTime() % 40 == 0)
                sendData();
            return;
        }
        if (energia.getEnergyStored() < GASTA)
            return;
        energia.consume(GASTA);
        avance += abriendo ? 1 : -1;
        if (!abriendo && avance < TARDA / 3)
            apartar();
        if (avance == meta) {
            if (!abriendo)
                ponerHojas(false);
            level.playSound(null, medio(1), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.2f, 0.5f);
            sendData();
        }
        setChanged();
    }

    /** Quien esté en medio al cerrarse, sale empujado hacia el lado en el que está. */
    private void apartar() {
        Direction l = PuertaParqueBlock.lado(frente()), f = frente();
        AABB hueco = new AABB(worldPosition.relative(l)).minmax(new AABB(worldPosition.relative(l, PuertaParqueBlock.ANCHO).above(PuertaParqueBlock.ALTO - 1)));
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, hueco, x -> !x.isSpectator())) {
            Vec3 c = worldPosition.getCenter(), n = Vec3.atLowerCornerOf(f.getNormal());
            double s = e.position().subtract(c).dot(n) >= 0 ? 1 : -1;
            e.push(n.x * s * 0.35, 0.05, n.z * s * 0.35);
            e.hurtMarked = true;
        }
    }

    /** El fuego de las dos antorchas, en lo alto de las torres. */
    private void antorchas() {
        if (level.random.nextInt(2) != 0)
            return;
        Direction l = PuertaParqueBlock.lado(frente());
        for (int x : new int[] { 0, PuertaParqueBlock.ANCHO + 1 }) {
            Vec3 v = worldPosition.relative(l, x).getCenter().add(0, PuertaParqueBlock.ALTO + 2.25, 0);
            level.addParticle(ParticleTypes.FLAME, v.x + (level.random.nextDouble() - 0.5) * 0.5, v.y + level.random.nextDouble() * 0.3, v.z + (level.random.nextDouble() - 0.5) * 0.5, 0, 0.05, 0);
            if (level.random.nextInt(3) == 0)
                level.addParticle(ParticleTypes.SMOKE, v.x, v.y + 0.5, v.z, 0, 0.06, 0);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> t, boolean agachado) {
        t.add(Component.literal("    Puerta del parque").withStyle(ChatFormatting.WHITE));
        t.add(Component.literal(abriendo ? "    Abierta" : "    Cerrada").withStyle(abriendo ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        t.add(Component.literal("    Energía: " + energia.getEnergyStored() + " / " + energia.getMaxEnergyStored() + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.write(t, reg, cliente);
        t.putInt("Energy", energia.getEnergyStored());
        t.putBoolean("Abriendo", abriendo);
        t.putBoolean("Senal", senal);
        t.putInt("Avance", avance);
        t.putString("Nombre", nombre);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.read(t, reg, cliente);
        energia.setEnergy(t.getInt("Energy"));
        abriendo = t.getBoolean("Abriendo");
        senal = t.getBoolean("Senal");
        // en el juego del que mira, la hoja no da saltos: solo se corrige si se ha ido mucho
        if (!cliente || Math.abs(avance - t.getInt("Avance")) > 8)
            avance = avanceAntes = t.getInt("Avance");
        if (t.contains("Nombre"))
            nombre = t.getString("Nombre");
    }
}
