package com.voltaje.feria.puesto;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.AparatoBlockEntity;
import com.voltaje.feria.FeriaBlocks;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.LogrosFeria;
import com.voltaje.feria.gente.Atraccion;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El martillo de fuerza: la luz sube y baja, y hay que darle justo cuando está arriba del todo. Si suena la campana, hay peluche. */
public class MartilloBlockEntity extends AparatoBlockEntity implements Atraccion {

    public static final int CAPACIDAD = 40_000, ENTRA = 1_000, GASTO = 400;
    public static final int QUIETO = 0, LUZ = 1, SUBE = 2;
    /** Lo que tarda la luz en subir y bajar una vez, y lo que tarda la pieza en llegar arriba y volver. */
    private static final int VAIVEN = 26, VUELO = 34;

    public int fase = QUIETO, desde = 0, fuerza100 = 0;
    @Nullable
    private Player tira;

    public MartilloBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, ENTRA);
    }

    /** Dónde está la luz, de 0 a 1: cada vez va más deprisa. */
    public float luz(float pt) {
        float t = desde + pt, k = t / VAIVEN + t * t / 9000f;
        float x = k - (float) Math.floor(k);
        return x < 0.5f ? x * 2 : 2 - x * 2;
    }

    /** Dónde está la pieza que sube por la torre, de 0 a 1. */
    public float pieza(float pt) {
        if (fase != SUBE)
            return 0;
        float t = Math.min(1, (desde + pt) / VUELO), h = fuerza100 / 100f;
        float x = t < 0.4f ? 1 - Mth.square(1 - t / 0.4f) : 1 - Mth.square((t - 0.4f) / 0.6f);
        return x * h;
    }

    /** Para las escenas de ayuda. */
    public void demo(int fase, int fuerza) {
        this.fase = fase;
        fuerza100 = fuerza;
        desde = 0;
    }

    /** Lo que pasa al tocarlo: primero se enciende la luz, y luego se pega. */
    public void tocar(@Nullable Player p) {
        if (fase == QUIETO) {
            if (!gastar(GASTO)) {
                if (p != null)
                    p.displayClientMessage(Component.literal("El martillo no tiene energía").withStyle(ChatFormatting.RED), true);
                return;
            }
            fase = LUZ;
            desde = 0;
            tira = p;
            level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.8f, 1.2f);
            if (p != null)
                p.displayClientMessage(Component.literal("¡Dale cuando la luz esté arriba del todo!").withStyle(ChatFormatting.YELLOW), true);
        } else if (fase == LUZ && desde > 6)
            pegar(p, luz(0));
        sendData();
    }

    private void pegar(@Nullable Player p, float fuerza) {
        fase = SUBE;
        desde = 0;
        fuerza100 = Math.round(fuerza * 100);
        // casi arriba del todo cuenta como arriba
        if (fuerza100 >= 91)
            fuerza100 = 100;
        tira = p;
        level.playSound(null, worldPosition, FeriaRegistro.SON_MAZO.get(), SoundSource.BLOCKS, 1.5f, 0.8f + fuerza * 0.3f);
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (fase == QUIETO)
            return false;
        desde++;
        if (fase == LUZ && desde > 400) {
            fase = QUIETO;
            sendData();
        } else if (fase == SUBE) {
            if (desde == (int) (VUELO * 0.4) && fuerza100 >= 100)
                campana(l);
            if (desde >= VUELO + 10) {
                fase = QUIETO;
                if (tira != null && fuerza100 < 100)
                    tira.displayClientMessage(Component.literal("Fuerza: " + fuerza100 + " de 100. " + (fuerza100 > 75 ? "¡Casi!" : fuerza100 > 40 ? "No está mal" : "Más flojo no se puede")).withStyle(ChatFormatting.YELLOW), true);
                tira = null;
                sendData();
            }
        }
        return fase != QUIETO;
    }

    private void campana(ServerLevel l) {
        Vec3 p = worldPosition.getBottomCenter().add(0, 4.4, 0);
        l.playSound(null, p.x, p.y, p.z, FeriaRegistro.SON_CAMPANA.get(), SoundSource.BLOCKS, 2.5f, 1);
        l.sendParticles(ParticleTypes.FIREWORK, p.x, p.y, p.z, 40, 0.2, 0.2, 0.2, 0.18);
        if (tira == null)
            return;
        var peluches = List.of(FeriaBlocks.PELUCHE_CREEPER, FeriaBlocks.PELUCHE_VACA, FeriaBlocks.PELUCHE_DINO, FeriaBlocks.PELUCHE_PATO);
        ItemStack s = peluches.get(l.random.nextInt(peluches.size())).asStack();
        Direction d = getBlockState().getValue(AparatoBlock.FRENTE);
        Block.popResourceFromFace(l, worldPosition, d, s);
        tira.displayClientMessage(Component.literal("¡CAMPANA! Te llevas un peluche").withStyle(ChatFormatting.GOLD), true);
        if (tira instanceof ServerPlayer j)
            LogrosFeria.dar(j, "campana");
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && level.isClientSide && fase != QUIETO)
            desde++;
    }

    @Override
    public Clase clase() {
        return Clase.MARTILLO;
    }

    @Override
    public boolean funciona() {
        return fe() >= GASTO * 2;
    }

    @Override
    public float gusta() {
        return 5;
    }

    @Override
    public Vec3 cola() {
        Direction d = getBlockState().getValue(AparatoBlock.FRENTE);
        return new Vec3(worldPosition.getX() + 0.5 + d.getStepX() * 1.5, worldPosition.getY(), worldPosition.getZ() + 0.5 + d.getStepZ() * 1.5);
    }

    /** Los visitantes le dan con la fuerza que tengan. */
    @Override
    public boolean subir(Entity e) {
        if (fase != QUIETO || !gastar(GASTO))
            return false;
        pegar(null, 0.3f + level.random.nextFloat() * 0.75f > 1 ? 1 : 0.3f + level.random.nextFloat() * 0.6f);
        sendData();
        return true;
    }

    @Override
    public String nombre() {
        return "Martillo de fuerza";
    }

    @Override
    protected String estado() {
        return fase == LUZ ? "¡Dale!" : fe() < GASTO ? "Sin energía" : "Listo";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Clic para encender la luz, y otro para pegar").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, 5, 0).inflate(1);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.write(tag, r, clientPacket);
        if (clientPacket)
            tag.putIntArray("Martillo", new int[] { fase, desde, fuerza100 });
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.read(tag, r, clientPacket);
        int[] a = tag.getIntArray("Martillo");
        if (a.length == 3) {
            if (fase != a[0] || Math.abs(desde - a[1]) > 4)
                desde = a[1];
            fase = a[0];
            fuerza100 = a[2];
        }
    }
}
