package com.mathterror;

import com.mathterror.network.AnswerPacket;
import com.mathterror.network.QuestionPacket;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            MathTerror.id("main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);

    private ModNetwork() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, QuestionPacket.class,
                QuestionPacket::encode, QuestionPacket::decode, QuestionPacket::handle);
        CHANNEL.registerMessage(id++, AnswerPacket.class,
                AnswerPacket::encode, AnswerPacket::decode, AnswerPacket::handle);
    }
}
