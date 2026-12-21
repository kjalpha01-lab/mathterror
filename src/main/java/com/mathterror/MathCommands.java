package com.mathterror;

import com.mathterror.entity.WendigoEntity;
import com.mojang.brigadier.CommandDispatcher;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/**
 * Comandos de teste (precisam de cheats / permissão 2):
 *   /mathterror pergunta  -> faz uma pergunta agora
 *   /mathterror wendigo   -> invoca o Wendigo atrás de você
 *   /mathterror limpar    -> remove todos os Wendigos
 */
public final class MathCommands {
    private MathCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("mathterror")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("pergunta").executes(ctx -> {
                    QuizManager.askNow(ctx.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("wendigo").executes(ctx -> {
                    WendigoEntity.summonFor(ctx.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("limpar").executes(ctx -> {
                    int removed = 0;
                    for (ServerLevel level : ctx.getSource().getServer().getAllLevels()) {
                        List<Entity> found = new ArrayList<>();
                        for (Entity e : level.getAllEntities()) {
                            if (e instanceof WendigoEntity) found.add(e);
                        }
                        for (Entity e : found) {
                            e.discard();
                            removed++;
                        }
                    }
                    final int count = removed;
                    ctx.getSource().sendSuccess(() -> Component.literal(count + " Wendigo(s) removido(s)."), true);
                    return count;
                })));
    }
}
