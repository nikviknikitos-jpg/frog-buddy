package com.example.frogbuddy.client;

import com.example.frogbuddy.network.FrogSync;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;

public class FrogCompanionScreen extends Screen {
    private final int entityId;
    private int mode;
    private int hat;
    private int color;
    private String pattern;
    private int combat, miner, agility;
    private int tab = 0;

    public FrogCompanionScreen(int entityId, int mode, int hat, int color, String pattern,
                               int combat, int miner, int agility) {
        super(Text.literal("Лягушка-Друг"));
        this.entityId = entityId;
        this.mode = mode;
        this.hat = hat;
        this.color = color;
        this.pattern = pattern;
        this.combat = combat;
        this.miner = miner;
        this.agility = agility;
    }

    @Override
    protected void init() {
        super.init();
        int cx = width / 2;
        int top = height / 2 - 100;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Прокачка"), b -> { tab = 0; refresh(); })
                .dimensions(cx - 110, top, 100, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Внешность"), b -> { tab = 1; refresh(); })
                .dimensions(cx + 10, top, 100, 20).build());

        if (tab == 0) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Следовать"), b -> { mode = 0; pushUpdate(); })
                    .dimensions(cx - 150, top + 40, 100, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Ждать"), b -> { mode = 1; pushUpdate(); })
                    .dimensions(cx - 50, top + 40, 100, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Добыча руды"), b -> { mode = 2; pushUpdate(); })
                    .dimensions(cx + 50, top + 40, 100, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("+ Боевой язык " + combat + "/3"), b -> { combat = Math.min(3, combat + 1); pushUpdate(); })
                    .dimensions(cx - 150, top + 70, 200, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("+ Шахтёрский нюх " + miner + "/3"), b -> { miner = Math.min(3, miner + 1); pushUpdate(); })
                    .dimensions(cx - 150, top + 95, 200, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("+ Супер-прыжок " + agility + "/3"), b -> { agility = Math.min(3, agility + 1); pushUpdate(); })
                    .dimensions(cx - 150, top + 120, 200, 20).build());
        } else {
            int[] hats = {0, 1, 2, 3, 4};
            String[] names = {"Без шляпы", "Рожки", "Корона", "Гриб", "Очки"};
            for (int i = 0; i < 5; i++) {
                final int v = hats[i];
                this.addDrawableChild(ButtonWidget.builder(Text.literal(names[i]), b -> { hat = v; pushUpdate(); })
                        .dimensions(cx - 200 + i * 80, top + 40, 78, 20).build());
            }
            int[] colors = {0xFFFFFF, 0xFF4040, 0xFFD700, 0x9B30FF, 0x40C0FF, 0x202020};
            String[] cnames = {"Обычный", "Красный", "Золотой", "Фиолетовый", "Голубой", "Чёрный"};
            for (int i = 0; i < 6; i++) {
                final int v = colors[i];
                this.addDrawableChild(ButtonWidget.builder(Text.literal(cnames[i]), b -> { color = v; pushUpdate(); })
                        .dimensions(cx - 200 + (i % 3) * 130, top + 70 + (i / 3) * 24, 120, 20).build());
            }
            // paint grid 8x8
            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    final int r = row, c = col;
                    this.addDrawableChild(ButtonWidget.builder(Text.literal("·"), b -> {
                        char[] chars = pattern.toCharArray();
                        // cycle colour 1..7
                        int cur = chars[r * 8 + c] - '0';
                        cur = (cur + 1) % 8;
                        chars[r * 8 + c] = (char) ('0' + cur);
                        pattern = new String(chars);
                        pushUpdate();
                    }).dimensions(cx - 100 + col * 20, top + 130 + row * 20, 18, 18).build());
                }
            }
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Очистить"), b -> { pattern = "0".repeat(64); pushUpdate(); })
                    .dimensions(cx - 50, top + 300, 100, 20).build());
        }
    }

    private void refresh() {
        this.clearChildren();
        this.init();
    }

    private void pushUpdate() {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(entityId);
        buf.writeInt(mode);
        buf.writeInt(hat);
        buf.writeInt(color);
        buf.writeString(pattern);
        buf.writeInt(combat);
        buf.writeInt(miner);
        buf.writeInt(agility);
        ClientPlayNetworking.send(FrogSync.UPDATE, buf);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int cx = width / 2;
        int cy = height / 2;
        context.fill(cx - 200, cy - 120, cx + 200, cy + 130, 0xFFF4E2C0);
        context.drawBorder(cx - 200, cy - 120, 400, 250, 0xFF603020);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Лягушка-Друг"), cx, cy - 110, 0xFF603020);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
