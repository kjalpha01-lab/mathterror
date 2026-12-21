package com.mathterror;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Configurações do mod. O arquivo fica em:  config/mathterror-common.toml
 * (abra com o Bloco de Notas, mude os números e reinicie o jogo).
 */
public final class MTConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue QUESTIONS_ENABLED;
    public static final ForgeConfigSpec.IntValue ANSWER_SECONDS;
    public static final ForgeConfigSpec.IntValue MIN_INTERVAL_SECONDS;
    public static final ForgeConfigSpec.IntValue MAX_INTERVAL_SECONDS;
    public static final ForgeConfigSpec.IntValue STREAK_FOR_JACKPOT;

    public static final ForgeConfigSpec.DoubleValue WENDIGO_HEALTH;
    public static final ForgeConfigSpec.DoubleValue WENDIGO_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue WENDIGO_SPEED;
    public static final ForgeConfigSpec.BooleanValue HEARTBEAT;
    public static final ForgeConfigSpec.BooleanValue DARKNESS_ON_SPAWN;
    public static final ForgeConfigSpec.BooleanValue BOUNTY_ON_KILL;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Perguntas de matemática").push("quiz");
        QUESTIONS_ENABLED = b.comment("Ligar/desligar as perguntas automáticas")
                .define("questionsEnabled", true);
        ANSWER_SECONDS = b.comment("Segundos para responder")
                .defineInRange("answerSeconds", 10, 3, 120);
        MIN_INTERVAL_SECONDS = b.comment("Intervalo MÍNIMO entre perguntas (segundos)")
                .defineInRange("minIntervalSeconds", 60, 5, 3600);
        MAX_INTERVAL_SECONDS = b.comment("Intervalo MÁXIMO entre perguntas (segundos)")
                .defineInRange("maxIntervalSeconds", 180, 5, 7200);
        STREAK_FOR_JACKPOT = b.comment("A cada quantos acertos seguidos você ganha prêmio extra (JACKPOT)")
                .defineInRange("streakForJackpot", 5, 2, 100);
        b.pop();

        b.comment("O Wendigo").push("wendigo");
        WENDIGO_HEALTH = b.comment("Vida do Wendigo (20 = 10 corações)")
                .defineInRange("health", 120.0D, 10.0D, 2000.0D);
        WENDIGO_DAMAGE = b.comment("Dano por golpe (2 = 1 coração)")
                .defineInRange("damage", 7.0D, 1.0D, 100.0D);
        WENDIGO_SPEED = b.comment("Velocidade base (zumbi = 0.23; 0.30 = um pouco mais rápido que você correndo)")
                .defineInRange("speed", 0.30D, 0.15D, 0.6D);
        HEARTBEAT = b.comment("Batimento cardíaco que acelera quando o Wendigo chega perto")
                .define("heartbeat", true);
        DARKNESS_ON_SPAWN = b.comment("Escuridão por alguns segundos quando o Wendigo aparece")
                .define("darknessOnSpawn", true);
        BOUNTY_ON_KILL = b.comment("Recompensa épica se você MATAR o Wendigo")
                .define("bountyOnKill", true);
        b.pop();

        SPEC = b.build();
    }

    private MTConfig() {}
}
