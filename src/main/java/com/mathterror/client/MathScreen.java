package com.mathterror.client;

import com.mathterror.ModNetwork;
import com.mathterror.network.AnswerPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/** Tela da pergunta: digite o número e aperte ENTER. O jogo NÃO pausa. */
public class MathScreen extends Screen {
    private static final String[] TIER_NAMES = {"FÁCIL", "MÉDIO", "DIFÍCIL", "INSANO"};
    private static final int[] TIER_COLORS = {0x55FF55, 0xFFFF55, 0xFFAA00, 0xFF5555};

    private final String question;
    private final int totalTicks;
    private final int tier;
    private final int streak;
    private int ticksLeft;
    private EditBox input;

    public MathScreen(String question, int totalTicks, int tier, int streak) {
        super(Component.literal("Pergunta"));
        this.question = question;
        this.totalTicks = Math.max(1, totalTicks);
        this.ticksLeft = totalTicks;
        this.tier = Mth.clamp(tier, 0, 3);
        this.streak = streak;
    }

    @Override
    protected void init() {
        this.input = new EditBox(this.font, this.width / 2 - 60, this.height / 2 + 20, 120, 20,
                Component.literal("Resposta"));
        this.input.setMaxLength(10);
        this.input.setFilter(s -> s.matches("-?\\d*"));
        this.addRenderableWidget(this.input);
        this.setInitialFocus(this.input);
    }

    @Override
    public void tick() {
        this.ticksLeft--;
        if (this.ticksLeft <= 0) {
            this.onClose(); // o servidor trata como "tempo esgotado"
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            submit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void submit() {
        try {
            int value = Integer.parseInt(this.input.getValue().trim());
            ModNetwork.CHANNEL.sendToServer(new AnswerPacket(value));
            this.onClose();
        } catch (NumberFormatException ignored) {
            // campo vazio ou só "-": não faz nada
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false; // não dá pra fugir da pergunta com ESC :)
    }

    @Override
    public boolean isPauseScreen() {
        return false; // o jogo continua rodando enquanto você responde
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        boolean danger = this.ticksLeft < 60;
        boolean flash = danger && (this.ticksLeft / 4) % 2 == 0;

        g.fill(0, 0, this.width, this.height, flash ? 0xC0300000 : 0xB0100000);
        super.render(g, mouseX, mouseY, partialTick);

        int cx = this.width / 2;
        int cy = this.height / 2;

        g.drawCenteredString(this.font, Component.literal("NÍVEL: " + TIER_NAMES[this.tier]),
                cx, cy - 98, TIER_COLORS[this.tier]);
        g.drawCenteredString(this.font, Component.literal("RESPONDA RÁPIDO!"), cx, cy - 84, 0xFF5555);

        g.pose().pushPose();
        g.pose().translate(cx, cy - 48, 0);
        g.pose().scale(2.5F, 2.5F, 1.0F);
        g.drawCenteredString(this.font, Component.literal(this.question), 0, 0, flash ? 0xFF5555 : 0xFFFFFF);
        g.pose().popPose();

        // Barra de tempo
        int barW = 200;
        int barX = cx - barW / 2;
        int barY = cy + 55;
        float frac = Math.max(0, this.ticksLeft) / (float) this.totalTicks;
        int color = frac > 0.5F ? 0xFF55FF55 : (frac > 0.25F ? 0xFFFFAA00 : 0xFFFF5555);
        g.fill(barX - 1, barY - 1, barX + barW + 1, barY + 9, 0xFF000000);
        g.fill(barX, barY, barX + (int) (barW * frac), barY + 8, color);

        int secondsLeft = (this.ticksLeft + 19) / 20;
        g.drawCenteredString(this.font, Component.literal(secondsLeft + "s  (ENTER para enviar)"),
                cx, barY + 14, 0xFFFFFF);

        if (this.streak > 0) {
            g.drawCenteredString(this.font, Component.literal("Sequência de acertos: " + this.streak),
                    cx, barY + 30, 0xFFAA00);
        }
    }
}
