package com.mathterror.client;

import net.minecraft.client.Minecraft;

/** Só é carregada no cliente (nunca no servidor dedicado). */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openQuestion(String question, int ticks, int tier, int streak) {
        Minecraft.getInstance().setScreen(new MathScreen(question, ticks, tier, streak));
    }
}
