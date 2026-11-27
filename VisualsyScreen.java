package pl.visualsy.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import pl.visualsy.Config;
import pl.visualsy.Gfx;
import pl.visualsy.HudModule;
import pl.visualsy.Modules;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Function;

/** Wlasne menu Visualsy (rysowane od zera, bez przyciskow Minecrafta). */
public class VisualsyScreen extends Screen {
    private static final int ROW = 18;

    private int tab = 0;
    private HudModule selected;
    private int scroll = 0;
    private int px, py, pw, ph, cx, cy, cw, ch;
    private final List<W> header = new ArrayList<>();
    private final List<W> content = new ArrayList<>();
    private W active;

    public VisualsyScreen() {
        super(Text.literal("Visualsy"));
        selected = Modules.ALL.get(0);
    }

    // ------------------------------------------------------------ widgety
    private abstract static class W {
        int x, y, w, h;

        W(int x, int y, int w, int h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }

        boolean hit(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }

        abstract void render(DrawContext c, TextRenderer tr, int mx, int my);

        boolean click(double mx, double my, int b) {
            return false;
        }

        void drag(double mx, double my) {}
    }

    private static final class Btn extends W {
        final String label;
        final Runnable action;
        final BooleanSupplier selected;

        Btn(int x, int y, int w, int h, String label, BooleanSupplier selected, Runnable action) {
            super(x, y, w, h);
            this.label = label;
            this.action = action;
            this.selected = selected;
        }

        @Override
        void render(DrawContext c, TextRenderer tr, int mx, int my) {
            boolean sel = selected != null && selected.getAsBoolean();
            boolean hov = hit(mx, my);
            int acc = Gfx.accent() & 0xFFFFFF;
            int bg = sel ? Gfx.alpha(acc, 0.35f) : hov ? 0x40FFFFFF : 0x22FFFFFF;
            Gfx.roundRect(c, x, y, w, h, 4, bg);
            c.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2 + 1,
                    sel ? Gfx.accent() : 0xFFE8E8F4, false);
        }

        @Override
        boolean click(double mx, double my, int b) {
            if (b != 0) return false;
            action.run();
            return true;
        }
    }

    private static final class Toggle extends W {
        final String label;
        final BooleanSupplier get;
        final Consumer<Boolean> set;
        float anim = -1f;

        Toggle(int x, int y, int w, int h, String label, BooleanSupplier get, Consumer<Boolean> set) {
            super(x, y, w, h);
            this.label = label;
            this.get = get;
            this.set = set;
        }

        @Override
        void render(DrawContext c, TextRenderer tr, int mx, int my) {
            boolean on = get.getAsBoolean();
            float target = on ? 1f : 0f;
            if (anim < 0f) anim = target;
            anim += (target - anim) * 0.35f;
            if (Math.abs(target - anim) < 0.02f) anim = target;

            if (hit(mx, my)) Gfx.roundRect(c, x, y, w, h, 4, 0x20FFFFFF);
            c.drawText(tr, label, x + 4, y + (h - 8) / 2 + 1, 0xFFE8E8F4, true);
            int tw = 24, th = 12;
            int tx = x + w - tw - 4, ty = y + (h - th) / 2;
            Gfx.roundRect(c, tx, ty, tw, th, 6, Gfx.lerp(0xFF3A3A4C, Gfx.accent(), anim));
            int kx = tx + 2 + Math.round(anim * (tw - th));
            Gfx.roundRect(c, kx, ty + 2, th - 4, th - 4, 4, 0xFFFFFFFF);
        }

        @Override
        boolean click(double mx, double my, int b) {
            if (b != 0) return false;
            set.accept(!get.getAsBoolean());
            return true;
        }
    }

    private static final class Slide extends W {
        final String label;
        final double min, max;
        final DoubleSupplier get;
        final DoubleConsumer set;
        final Function<Double, String> fmt;

        Slide(int x, int y, int w, String label, double min, double max,
              DoubleSupplier get, DoubleConsumer set, Function<Double, String> fmt) {
            super(x, y, w, 22);
            this.label = label;
            this.min = min;
            this.max = max;
            this.get = get;
            this.set = set;
            this.fmt = fmt;
        }

        @Override
        void render(DrawContext c, TextRenderer tr, int mx, int my) {
            double v = get.getAsDouble();
            float f = (float) Math.max(0, Math.min(1, (v - min) / (max - min)));
            c.drawText(tr, label, x + 4, y, 0xFFE8E8F4, true);
            String t = fmt.apply(v);
            c.drawText(tr, t, x + w - 4 - tr.getWidth(t), y, Gfx.accent(), true);
            int bx = x + 4, bw = w - 8, by = y + 13;
            Gfx.roundRect(c, bx, by, bw, 4, 2, 0xFF2A2A3C);
            Gfx.roundRect(c, bx, by, Math.max(4, (int) (bw * f)), 4, 2, Gfx.accent());
            Gfx.roundRect(c, bx + (int) ((bw - 6) * f), by - 2, 6, 8, 3, 0xFFFFFFFF);
        }

        private void setFrom(double mx) {
            int bx = x + 4, bw = w - 8;
            double f = Math.max(0, Math.min(1, (mx - bx) / bw));
            set.accept(min + f * (max - min));
        }

        @Override
        boolean click(double mx, double my, int b) {
            if (b != 0) return false;
            setFrom(mx);
            return true;
        }

        @Override
        void drag(double mx, double my) {
            setFrom(mx);
        }
    }

    // ------------------------------------------------------------ uklad
    @Override
    protected void init() {
        pw = Math.min(380, width - 16);
        ph = Math.min(250, height - 16);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        cx = px + 10;
        cy = py + 34;
        cw = pw - 20;
        ch = ph - 44;

        header.clear();
        header.add(new Btn(px + 92, py + 6, 62, 16, "Moduły", () -> tab == 0, () -> {
            tab = 0;
            rebuild();
        }));
        header.add(new Btn(px + 158, py + 6, 62, 16, "Wygląd", () -> tab == 1, () -> {
            tab = 1;
            rebuild();
        }));
        header.add(new Btn(px + pw - 86, py + 6, 76, 16, "Edytuj HUD", null,
                () -> client.setScreen(new HudEditorScreen(this))));
        rebuild();
    }

    private void rebuild() {
        content.clear();
        active = null;
        if (tab == 0) {
            int rx = cx + 158 + 8, rw = cw - 158 - 16, ry = cy + 24;
            content.add(new Toggle(rx, ry, rw, 16, "Włączony",
                    () -> selected.s.enabled, v -> selected.s.enabled = v));
            content.add(new Slide(rx, ry + 24, rw, "Rozmiar", 0.5, 2.5,
                    () -> selected.s.scale,
                    v -> selected.s.scale = Math.round(v * 20.0) / 20f,
                    v -> String.format(Locale.ROOT, "%.2fx", v)));
            content.add(new Btn(rx + 4, ry + 56, rw - 8, 16, "Zresetuj pozycję i rozmiar", null,
                    () -> selected.resetPos()));
        } else {
            int sx = cx + 4, sw = Math.min(cw - 8, 300), y = cy + 2;
            content.add(new Slide(sx, y, sw, "Kolor akcentu", 0, 1,
                    () -> Config.accentHue, v -> Config.accentHue = (float) v,
                    v -> ((int) (v * 360)) + "°"));
            y += 25;
            content.add(new Toggle(sx, y, sw, 16, "Tęczowy kolor",
                    () -> Config.rainbow, v -> Config.rainbow = v));
            y += 19;
            content.add(new Slide(sx, y, sw, "Przezroczystość tła", 0, 1,
                    () -> Config.bgAlpha, v -> Config.bgAlpha = (float) v,
                    v -> ((int) Math.round(v * 100)) + "%"));
            y += 25;
            content.add(new Slide(sx, y, sw, "Zaokrąglenie rogów", 0, 8,
                    () -> Config.radius, v -> Config.radius = (int) Math.round(v),
                    v -> String.valueOf((int) Math.round(v))));
            y += 25;
            content.add(new Toggle(sx, y, sw, 16, "HUD włączony",
                    () -> Config.hudEnabled, v -> Config.hudEnabled = v));
        }
    }

    // ------------------------------------------------------------ render
    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x88000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);
        TextRenderer tr = textRenderer;

        Gfx.roundRect(ctx, px, py, pw, ph, 8, 0xF2121220);
        ctx.fill(px + 8, py + 27, px + pw - 8, py + 28, 0x22FFFFFF);

        // tytul z gradientem
        String title = "Visualsy";
        int tx = px + 12;
        long t = System.currentTimeMillis();
        for (int i = 0; i < title.length(); i++) {
            String ch = String.valueOf(title.charAt(i));
            int col = Gfx.lerp(Gfx.accent(), 0xFFFFFFFF,
                    (float) (0.5 + 0.5 * Math.sin(t / 400.0 + i * 0.7)) * 0.7f);
            ctx.drawText(tr, ch, tx, py + 10, col, true);
            tx += tr.getWidth(ch);
        }

        for (W w : header) w.render(ctx, tr, mx, my);

        if (tab == 0) renderModules(ctx, tr, mx, my);
        else {
            Gfx.roundRect(ctx, cx, cy - 2, Math.min(cw, 308), ch + 2, 6, 0x28000000);
        }
        for (W w : content) w.render(ctx, tr, mx, my);

        String hint = "Prawy Shift – zamknij";
        ctx.drawText(tr, hint, px + pw - 10 - tr.getWidth(hint), py + ph - 12, 0xFF6C6C80, false);
    }

    private int visibleRows() {
        return Math.max(1, ch / ROW);
    }

    private void renderModules(DrawContext ctx, TextRenderer tr, int mx, int my) {
        int lw = 150;
        Gfx.roundRect(ctx, cx, cy, lw, ch, 6, 0x40000000);
        int vis = visibleRows();
        scroll = Math.max(0, Math.min(scroll, Math.max(0, Modules.ALL.size() - vis)));
        for (int i = 0; i < vis && i + scroll < Modules.ALL.size(); i++) {
            HudModule m = Modules.ALL.get(i + scroll);
            int ry = cy + 2 + i * ROW;
            boolean hov = mx >= cx && mx < cx + lw && my >= ry && my < ry + ROW;
            boolean sel = m == selected;
            if (sel) Gfx.roundRect(ctx, cx + 2, ry, lw - 4, ROW - 2, 4, Gfx.alpha(Gfx.accent() & 0xFFFFFF, 0.28f));
            else if (hov) Gfx.roundRect(ctx, cx + 2, ry, lw - 4, ROW - 2, 4, 0x22FFFFFF);
            ctx.drawText(tr, m.name, cx + 9, ry + 5, sel ? Gfx.accent() : 0xFFE8E8F4, true);
            int dot = m.s.enabled ? Gfx.accent() : 0xFF3A3A4C;
            Gfx.roundRect(ctx, cx + lw - 16, ry + 5, 6, 6, 3, dot);
        }
        if (Modules.ALL.size() > vis) {
            int th = Math.max(10, ch * vis / Modules.ALL.size());
            int ty = cy + (ch - th) * scroll / Math.max(1, Modules.ALL.size() - vis);
            Gfx.roundRect(ctx, cx + lw - 4, ty, 2, th, 1, 0x66FFFFFF);
        }

        int rx = cx + 158, rw = cw - 158;
        Gfx.roundRect(ctx, rx, cy, rw, ch, 6, 0x28000000);
        ctx.drawText(tr, selected.name, rx + 12, cy + 8, Gfx.accent(), true);
        ctx.drawText(tr, "Pozycję zmienisz w „Edytuj HUD”.", rx + 12, cy + 24 + 82, 0xFF8C8CA0, false);
    }

    // ------------------------------------------------------------ input
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (W w : header) {
            if (w.hit(mx, my) && w.click(mx, my, button)) return true;
        }
        for (W w : content) {
            if (w.hit(mx, my) && w.click(mx, my, button)) {
                active = w;
                return true;
            }
        }
        if (tab == 0 && button == 0) {
            int lw = 150;
            int vis = visibleRows();
            for (int i = 0; i < vis && i + scroll < Modules.ALL.size(); i++) {
                int ry = cy + 2 + i * ROW;
                if (mx >= cx && mx < cx + lw && my >= ry && my < ry + ROW) {
                    HudModule m = Modules.ALL.get(i + scroll);
                    if (mx >= cx + lw - 22) m.s.enabled = !m.s.enabled;
                    else selected = m;
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (active != null && button == 0) {
            active.drag(mx, my);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        active = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horiz, double vert) {
        if (tab == 0 && mx >= cx && mx < cx + 150) {
            scroll -= (int) Math.signum(vert);
            return true;
        }
        return super.mouseScrolled(mx, my, horiz, vert);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() {
        Config.save();
    }
}
