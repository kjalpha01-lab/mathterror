package com.mathterror.network;

import com.mathterror.client.ClientHooks;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Servidor -> cliente: pergunta, tempo, nível de dificuldade e sequência de acertos. */
public class QuestionPacket {
    private final String question;
    private final int ticks;
    private final int tier;
    private final int streak;

    public QuestionPacket(String question, int ticks, int tier, int streak) {
        this.question = question;
        this.ticks = ticks;
        this.tier = tier;
        this.streak = streak;
    }

    public static void encode(QuestionPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.question);
        buf.writeInt(msg.ticks);
        buf.writeInt(msg.tier);
        buf.writeInt(msg.streak);
    }

    public static QuestionPacket decode(FriendlyByteBuf buf) {
        return new QuestionPacket(buf.readUtf(), buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void handle(QuestionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientHooks.openQuestion(msg.question, msg.ticks, msg.tier, msg.streak)));
        c.setPacketHandled(true);
    }
}
