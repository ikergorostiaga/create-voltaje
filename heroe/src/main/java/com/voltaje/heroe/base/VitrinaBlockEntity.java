package com.voltaje.heroe.base;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.traje.Garaje;
import com.voltaje.heroe.traje.GuardaTraje;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.traje.TrajeItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El traje de una vitrina. */
public class VitrinaBlockEntity extends SmartBlockEntity implements GuardaTraje {

    private ItemStack traje = ItemStack.EMPTY;
    public int ticks = 0;
    /** La puerta, de 0 (cerrada) a 1, para el dibujo. */
    public float puerta = 0, puertaAntes = 0;
    public int abierta = 0;

    public VitrinaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    public ItemStack traje() {
        return traje;
    }

    @Override
    public ItemStack elTraje() {
        return TrajeItem.chapa(traje) > 0 ? traje : ItemStack.EMPTY;
    }

    @Override
    public ItemStack sacarTraje() {
        ItemStack s = traje;
        poner(ItemStack.EMPTY);
        return s;
    }

    @Override
    public boolean meterTraje(ItemStack s) {
        if (!traje.isEmpty())
            return false;
        poner(s.copyWithCount(1));
        return true;
    }

    private void poner(ItemStack s) {
        traje = s;
        if (level instanceof ServerLevel l) {
            Garaje.de(l).apuntar(worldPosition, !s.isEmpty());
            l.playSound(null, worldPosition, HeroeRegistro.SON_VISERA.get(), SoundSource.BLOCKS, 0.9f, 0.8f);
            BloqueConBE.activa(l, worldPosition, !s.isEmpty());
        }
        setChanged();
        sendData();
    }

    /** Con la mano vacía te lo pones; agachado, te lo llevas en la maleta. */
    public void coger(Player p) {
        if (!(p instanceof ServerPlayer sp))
            return;
        if (p.isShiftKeyDown() || Puesto.de(p).lleva() || TrajeItem.chapa(traje) <= 0) {
            ItemStack s = sacarTraje();
            if (!p.getInventory().add(s))
                p.drop(s, false);
            return;
        }
        Vec3 de = worldPosition.getBottomCenter().add(0, 0.2, 0);
        ItemStack s = sacarTraje();
        Puesto x = Puesto.de(p);
        x.poner(sp, s, Puesto.VOLANDO, de);
        x.casa = worldPosition;
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        puertaAntes = puerta;
        if (abierta > 0)
            abierta--;
        puerta = Math.clamp(puerta + (abierta > 0 ? 0.12f : -0.06f), 0, 1);
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, 1, 0).inflate(1);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        if (!traje.isEmpty())
            t.put("Traje", traje.save(r));
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        boolean habia = !traje.isEmpty();
        traje = t.contains("Traje") ? ItemStack.parseOptional(r, t.getCompound("Traje")) : ItemStack.EMPTY;
        if (cliente && habia != !traje.isEmpty())
            abierta = 24;
    }
}
