package com.ahorcado.client;

import com.ahorcado.AhorcadoMod;
import com.ahorcado.Board;
import com.ahorcado.entity.PizarraEntity;
import com.ahorcado.net.ModNetwork;
import com.ahorcado.net.Packets;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Pizarra (textures/gui/pizarra_gui.png, 648x418): tizas abajo a la izquierda, borrador abajo a la derecha.
 * Clic en una tiza = color. Clic en el borrador = goma. Shift + clic en el borrador = borrar todo.
 * Rueda = grosor. Clic derecho sobre el lienzo = goma momentánea.
 */
public class PizarraScreen extends Screen {
    private static final ResourceLocation BG = new ResourceLocation(AhorcadoMod.ID, "textures/gui/pizarra_gui.png");
    private static final ResourceLocation CHALK = new ResourceLocation(AhorcadoMod.ID, "textures/gui/chalk.png");
    private static final ResourceLocation ERASER = new ResourceLocation(AhorcadoMod.ID, "textures/gui/eraser.png");

    private static final int TW = 648, TH = 418;
    private static final int CX = 18, CY = 18;               // esquina del lienzo en la textura
    private static final float CELL = 4.5f;                   // 612/136 = 360/80
    private static final int CH_X0 = 30, CH_STEP = 14, CH_W = 12, CH_H = 34, CH_BASE = 394, LIFT = 6;
    private static final int ER_X = 516, ER_Y = 344, ER_W = 112, ER_H = 52;

    private final PizarraEntity board;
    private float sc;
    private int ox, oy;
    private int sel = 2;          // 0 = goma, 1..14 = color (2 = negro)
    private int brush = 2;        // 1..10
    private int lx = -1, ly = -1, curVal;
    private boolean drawing;
    private final List<Integer> pending = new ArrayList<>();

    public PizarraScreen(PizarraEntity board) {
        super(Component.literal("Pizarra"));
        this.board = board;
    }

    @Override
    protected void init() {
        sc = Math.min(width * 0.96f / TW, height * 0.96f / TH);
        ox = Math.round((width - TW * sc) / 2f);
        oy = Math.round((height - TH * sc) / 2f);
    }

    private double tx(double mx) { return (mx - ox) / sc; }
    private double ty(double my) { return (my - oy) / sc; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0);
        g.pose().scale(sc, sc, 1f);
        g.blit(BG, 0, 0, 0, 0, TW, TH, TW, TH);

        // Dibujo (1 celda = 1 unidad dentro de esta escala)
        g.pose().pushPose();
        g.pose().translate(CX, CY, 0);
        g.pose().scale(CELL, CELL, 1f);
        byte[] px = board.pixels;
        for (int y = 0; y < Board.H; y++) {
            int x = 0;
            while (x < Board.W) {
                byte v = px[y * Board.W + x];
                int x2 = x;
                while (x2 < Board.W && px[y * Board.W + x2] == v) x2++;
                if (v > 0 && v <= Board.PALETTE.length) g.fill(x, y, x2, y + 1, Board.PALETTE[v - 1]);
                x = x2;
            }
        }
        g.pose().popPose();

        // Tizas (la elegida sube) y borrador
        for (int i = 0; i < Board.PALETTE.length; i++) {
            int lift = sel == i + 1 ? LIFT : 0;
            g.blit(CHALK, CH_X0 + i * CH_STEP, CH_BASE - CH_H - lift, i * CH_W, 0, CH_W, CH_H, Board.PALETTE.length * CH_W, CH_H);
        }
        g.blit(ERASER, ER_X, ER_Y - (sel == 0 ? 4 : 0), 0, 0, ER_W, ER_H, ER_W, ER_H);

        g.pose().pushPose();
        g.pose().translate(238, 391, 0);
        g.pose().scale(0.8f, 0.8f, 1f);
        g.drawString(font, "Grosor: " + brush + "   (rueda)   |   Shift + borrador: borrar todo", 0, 0, 0xFFEDE6D0, true);
        g.pose().popPose();
        g.pose().popPose();
        super.render(g, mx, my, pt);
    }

    private int chalkAt(double x, double y) {
        for (int i = 0; i < Board.PALETTE.length; i++) {
            int cx = CH_X0 + i * CH_STEP;
            if (x >= cx && x < cx + CH_W && y >= CH_BASE - CH_H - LIFT && y < CH_BASE) return i + 1;
        }
        return -1;
    }

    private boolean onEraser(double x, double y) { return x >= ER_X && x < ER_X + ER_W && y >= ER_Y - 4 && y < ER_Y + ER_H; }
    private boolean onCanvas(double x, double y) { return x >= CX && y >= CY && x < CX + Board.W * CELL && y < CY + Board.H * CELL; }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        double x = tx(mx), y = ty(my);
        if (btn == 0) {
            int c = chalkAt(x, y);
            if (c > 0) { sel = c; return true; }
            if (onEraser(x, y)) {
                if (hasShiftDown()) {
                    Arrays.fill(board.pixels, (byte) 0);
                    ModNetwork.CHANNEL.sendToServer(new Packets.Draw(board.getId(), -1, new int[0]));
                } else sel = 0;
                return true;
            }
        }
        if (onCanvas(x, y) && (btn == 0 || btn == 1)) {
            curVal = btn == 1 ? 0 : sel;
            drawing = true;
            lx = -1;
            strokeTo(x, y);
            return true;
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (drawing) { strokeTo(tx(mx), ty(my)); return true; }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        if (drawing) { drawing = false; lx = -1; flush(); return true; }
        return super.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        brush = Mth.clamp(brush + (delta > 0 ? 1 : -1), 1, 10);
        return true;
    }

    private void strokeTo(double x, double y) {
        int gx = Mth.clamp((int) Math.floor((x - CX) / CELL), 0, Board.W - 1);
        int gy = Mth.clamp((int) Math.floor((y - CY) / CELL), 0, Board.H - 1);
        if (lx < 0) stamp(gx, gy);
        else {
            int x0 = lx, y0 = ly, dx = Math.abs(gx - x0), dy = -Math.abs(gy - y0);
            int sx = x0 < gx ? 1 : -1, sy = y0 < gy ? 1 : -1, err = dx + dy;
            while (true) {
                stamp(x0, y0);
                if (x0 == gx && y0 == gy) break;
                int e2 = 2 * err;
                if (e2 >= dy) { err += dy; x0 += sx; }
                if (e2 <= dx) { err += dx; y0 += sy; }
            }
        }
        lx = gx; ly = gy;
        if (pending.size() >= 512) flush();
    }

    private void stamp(int gx, int gy) {
        int r = brush - 1;
        for (int dy = -r; dy <= r; dy++)
            for (int dx = -r; dx <= r; dx++) {
                if (dx * dx + dy * dy > r * r + r) continue;
                int x = gx + dx, y = gy + dy;
                if (x < 0 || y < 0 || x >= Board.W || y >= Board.H) continue;
                int i = y * Board.W + x;
                if (board.pixels[i] != curVal) { board.pixels[i] = (byte) curVal; pending.add(i); }
            }
    }

    private void flush() {
        if (pending.isEmpty()) return;
        int[] arr = pending.stream().mapToInt(Integer::intValue).toArray();
        pending.clear();
        ModNetwork.CHANNEL.sendToServer(new Packets.Draw(board.getId(), curVal, arr));
    }

    @Override public void tick() { flush(); }
    @Override public boolean isPauseScreen() { return false; }
}
