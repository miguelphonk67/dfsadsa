package com.ahorcado.entity;

import com.ahorcado.Board;
import com.ahorcado.game.GameManager;
import com.ahorcado.net.ModNetwork;
import com.ahorcado.net.Packets;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;

import java.util.Arrays;

public class PizarraEntity extends StationEntity {
    public final byte[] pixels = new byte[Board.W * Board.H];

    public PizarraEntity(EntityType<? extends PizarraEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer sp)) return InteractionResult.PASS;
        if (!GameManager.I.canDraw(sp, this)) {
            sp.displayClientMessage(Component.literal("Solo el dibujante de este equipo puede usar la pizarra."), true);
            return InteractionResult.CONSUME;
        }
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp), new Packets.BoardFull(getId(), pixels));
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp), new Packets.OpenScreen(getId(), true));
        return InteractionResult.CONSUME;
    }

    /** Un jugador empieza a ver la entidad: mándale el dibujo actual. */
    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Packets.BoardFull(getId(), pixels));
    }

    public void clearAndSync() {
        Arrays.fill(pixels, (byte) 0);
        ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> this), new Packets.BoardFull(getId(), pixels));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        byte[] saved = t.getByteArray("Pixels");
        if (saved.length == pixels.length) System.arraycopy(saved, 0, pixels, 0, pixels.length);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putByteArray("Pixels", pixels);
    }
}
