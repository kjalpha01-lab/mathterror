package com.mathterror;

import com.mathterror.entity.WendigoEntity;
import com.mathterror.network.QuestionPacket;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;

/** Controla quando as perguntas aparecem, o tempo, o acerto, o erro e a sequência de acertos. */
public final class QuizManager {
    private static final int GRACE_TICKS = 10; // folga pra latência de rede

    private record Pending(MathQuestions.Question question, int deadlineTick) {}

    private static final Map<UUID, Pending> PENDING = new HashMap<>();
    private static final Map<UUID, Integer> NEXT_QUESTION = new HashMap<>();
    private static final Map<UUID, Integer> STREAK = new HashMap<>();
    private static final Random RNG = new Random();

    private QuizManager() {}

    public static void reset() {
        PENDING.clear();
        NEXT_QUESTION.clear();
        STREAK.clear();
    }

    public static void tick(MinecraftServer server) {
        int now = server.getTickCount();
        boolean enabled = MTConfig.QUESTIONS_ENABLED.get();

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();
            Pending pending = PENDING.get(id);

            if (pending != null) {
                if (!player.isAlive()) {
                    PENDING.remove(id);
                    scheduleNext(id, now);
                } else if (now >= pending.deadlineTick()) {
                    PENDING.remove(id);
                    scheduleNext(id, now);
                    fail(player, "TEMPO ESGOTADO!", pending.question());
                } else {
                    // bipes nos últimos 3 segundos
                    int left = pending.deadlineTick() - GRACE_TICKS - now;
                    if (left == 60 || left == 40 || left == 20) {
                        player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.MASTER, 1.0F,
                                left == 60 ? 1.4F : (left == 40 ? 1.7F : 2.0F));
                    }
                }
                continue;
            }

            if (!enabled || !player.isAlive() || player.isSpectator()) continue;

            Integer next = NEXT_QUESTION.get(id);
            if (next == null) {
                scheduleNext(id, now);
            } else if (now >= next) {
                ask(player, now);
            }
        }

        PENDING.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
        NEXT_QUESTION.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
    }

    /** Usado pelo comando /mathterror pergunta */
    public static void askNow(ServerPlayer player) {
        if (!PENDING.containsKey(player.getUUID())) {
            ask(player, player.server.getTickCount());
        }
    }

    private static void scheduleNext(UUID id, int now) {
        int min = MTConfig.MIN_INTERVAL_SECONDS.get();
        int max = Math.max(min, MTConfig.MAX_INTERVAL_SECONDS.get());
        int seconds = min + RNG.nextInt(max - min + 1);
        NEXT_QUESTION.put(id, now + seconds * 20);
    }

    private static void ask(ServerPlayer player, int now) {
        UUID id = player.getUUID();
        int streak = STREAK.getOrDefault(id, 0);
        int answerTicks = MTConfig.ANSWER_SECONDS.get() * 20;

        MathQuestions.Question q = MathQuestions.generate(streak);
        PENDING.put(id, new Pending(q, now + answerTicks + GRACE_TICKS));
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new QuestionPacket(q.text(), answerTicks, q.tier(), streak));
        player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.MASTER, 1.0F, 0.5F);
    }

    public static void handleAnswer(ServerPlayer player, int answer) {
        UUID id = player.getUUID();
        Pending pending = PENDING.remove(id);
        if (pending == null) return; // resposta atrasada ou sem pergunta ativa

        scheduleNext(id, player.server.getTickCount());

        if (answer == pending.question().answer()) {
            success(player);
        } else {
            fail(player, "ERRADO!", pending.question());
        }
    }

    private static void success(ServerPlayer player) {
        UUID id = player.getUUID();
        int streak = STREAK.getOrDefault(id, 0) + 1;
        STREAK.put(id, streak);

        boolean jackpot = streak % MTConfig.STREAK_FOR_JACKPOT.get() == 0;

        title(player,
                Component.literal(jackpot ? "JACKPOT!" : "CORRETO!").withStyle(jackpot ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GREEN),
                Component.literal("Sequência: " + streak).withStyle(ChatFormatting.GOLD));
        player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.MASTER, 1.0F, jackpot ? 0.7F : 1.0F);

        giveStacks(player, Rewards.roll(player));
        if (jackpot) {
            player.sendSystemMessage(Component.literal("★ SEQUÊNCIA DE " + streak + " ACERTOS! Prêmio extra! ★")
                    .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
            giveStacks(player, Rewards.roll(player));
            giveStacks(player, Rewards.roll(player));
        }
    }

    private static void fail(ServerPlayer player, String reason, MathQuestions.Question q) {
        int lost = STREAK.getOrDefault(player.getUUID(), 0);
        STREAK.put(player.getUUID(), 0);

        title(player,
                Component.literal(reason).withStyle(ChatFormatting.DARK_RED),
                Component.literal("O Wendigo sentiu seu cheiro...").withStyle(ChatFormatting.RED));
        player.sendSystemMessage(
                Component.literal("A resposta certa era " + q.answer() + "."
                        + (lost >= 2 ? " Você perdeu sua sequência de " + lost + "." : ""))
                        .withStyle(ChatFormatting.GRAY));

        if (WendigoEntity.isHunting(player)) {
            player.sendSystemMessage(
                    Component.literal("O Wendigo já está atrás de você!").withStyle(ChatFormatting.DARK_RED));
        } else {
            WendigoEntity.summonFor(player);
        }
    }

    /** Recompensa épica por matar o Wendigo. */
    public static void giveBounty(ServerPlayer player) {
        title(player,
                Component.literal("VOCÊ SOBREVIVEU!").withStyle(ChatFormatting.GOLD),
                Component.literal("Recompensa por matar o Wendigo").withStyle(ChatFormatting.YELLOW));
        player.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 1.0F, 1.0F);
        giveStacks(player, Rewards.roll(player));
        giveStacks(player, Rewards.roll(player));
    }

    private static void giveStacks(ServerPlayer player, List<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            Component name = stack.getHoverName();
            int count = stack.getCount();
            player.getInventory().placeItemBackInInventory(stack);
            player.sendSystemMessage(
                    Component.literal("Você ganhou: " + (count > 1 ? count + "x " : ""))
                            .withStyle(ChatFormatting.GREEN)
                            .append(name));
        }
    }

    private static void title(ServerPlayer player, Component title, Component subtitle) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(5, 50, 15));
        player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
        player.connection.send(new ClientboundSetTitleTextPacket(title));
    }
}
