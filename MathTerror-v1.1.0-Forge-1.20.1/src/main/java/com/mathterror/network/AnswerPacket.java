package com.mathterror.network;

import com.mathterror.QuizManager;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Cliente -> servidor: a resposta digitada. */
public class AnswerPacket {
    private final int answer;

    public AnswerPacket(int answer) {
        this.answer = answer;
    }

    public static void encode(AnswerPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.answer);
    }

    public static AnswerPacket decode(FriendlyByteBuf buf) {
        return new AnswerPacket(buf.readInt());
    }

    public static void handle(AnswerPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer player = c.getSender();
            if (player != null) {
                QuizManager.handleAnswer(player, msg.answer);
            }
        });
        c.setPacketHandled(true);
    }
}
