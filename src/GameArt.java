import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

/**
 * Hand-coded vector art for Dungeon Master: Emberfall.
 * Everything here is painted with Java2D shapes, gradients and glows.
 */
final class GameArt {
    static final int CAP = BasicStroke.CAP_ROUND;
    static final int JOIN = BasicStroke.JOIN_ROUND;

    static final Color INK = new Color(7, 6, 16);
    static final Color CREAM = new Color(245, 236, 220);
    static final Color MUTED = new Color(174, 168, 200);
    static final Color GOLD = new Color(246, 198, 104);
    static final Color GOLD_LIGHT = new Color(255, 232, 170);
    static final Color GOLD_DARK = new Color(156, 98, 42);
    static final Color ROSE = new Color(255, 112, 92);
    static final Color CRIMSON = new Color(232, 76, 96);
    static final Color TEAL = new Color(80, 224, 202);
    static final Color VIOLET = new Color(154, 132, 255);

    static final Color[] BOOK_COLORS = {
        new Color(84, 58, 148), new Color(38, 116, 124), new Color(152, 96, 52),
        new Color(138, 46, 66), new Color(54, 68, 138), new Color(170, 136, 72),
        new Color(62, 128, 104), new Color(102, 58, 120)
    };

    static final int STAR_N = 110;
    static final double[] STAR_X = new double[STAR_N];
    static final double[] STAR_Y = new double[STAR_N];
    static final double[] STAR_S = new double[STAR_N];

    static {
        Random r = new Random(77);
        for (int i = 0; i < STAR_N; i++) {
            STAR_X[i] = r.nextDouble() * 1280;
            STAR_Y[i] = r.nextDouble() * 470;
            STAR_S[i] = 0.7 + r.nextDouble() * 1.7;
        }
    }

    private GameArt() {
    }

    // ------------------------------------------------------------------ tiny helpers

    static double sin(double x) {
        return Math.sin(x);
    }

    static double cos(double x) {
        return Math.cos(x);
    }

    static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    static double easeOut(double x) {
        double t = clamp(x, 0, 1);
        return 1 - (1 - t) * (1 - t);
    }

    static Color rgb(int r, int g, int b) {
        return new Color((int) clamp(r, 0, 255), (int) clamp(g, 0, 255), (int) clamp(b, 0, 255));
    }

    static Color alpha(Color c, double a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) clamp(Math.round(a * 255), 0, 255));
    }

    static Color mix(Color a, Color b, double t) {
        double k = clamp(t, 0, 1);
        return rgb((int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * k),
            (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * k),
            (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * k));
    }

    static Font display(float size, int style) {
        return new Font("Georgia", style, 12).deriveFont(style, size);
    }

    static Font sans(float size, int style) {
        return new Font("Segoe UI", style, 12).deriveFont(style, size);
    }

    static GradientPaint vgrad(double x, double y1, double y2, Color top, Color bottom) {
        return new GradientPaint((float) x, (float) y1, top, (float) x, (float) y2, bottom);
    }

    static GradientPaint vgrad(double x1, double y1, double x2, double y2, Color top, Color bottom) {
        return new GradientPaint((float) x1, (float) y1, top, (float) x2, (float) y2, bottom);
    }

    static void fillRound(Graphics2D g, double x, double y, double w, double h, double arc, Paint p) {
        g.setPaint(p);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
    }

    static void strokeRound(Graphics2D g, double x, double y, double w, double h, double arc, Color c, double width) {
        g.setColor(c);
        g.setStroke(new BasicStroke((float) width));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
    }

    static void paintPath(Graphics2D g, Path2D p, Paint paint, Color outline, float outlineW) {
        g.setPaint(paint);
        g.fill(p);
        if (outline != null) {
            g.setColor(outline);
            g.setStroke(new BasicStroke(outlineW, CAP, JOIN));
            g.draw(p);
        }
    }

    static void thick(Graphics2D g, double width, Paint paint, Shape s) {
        g.setStroke(new BasicStroke((float) width, CAP, JOIN));
        g.setPaint(paint);
        g.draw(s);
    }

    static void glow(Graphics2D g, double cx, double cy, double radius, Color color, double strength) {
        if (radius <= 0 || strength <= 0) {
            return;
        }
        float r = (float) radius;
        float s = (float) clamp(strength, 0, 1);
        RadialGradientPaint p = new RadialGradientPaint(new Point2D.Float((float) cx, (float) cy), r,
            new float[] {0f, 0.35f, 1f},
            new Color[] {alpha(color, s), alpha(color, s * 0.36), alpha(color, 0)});
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(p);
        g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g2.dispose();
    }

    static void text(Graphics2D g, String s, double xd, double yd, Font f, Color c, int align, boolean shadow) {
        float x = (float) xd;
        float y = (float) yd;
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        float tx = align == 1 ? x - fm.stringWidth(s) / 2f : align == 2 ? x - fm.stringWidth(s) : x;
        if (shadow) {
            g.setColor(new Color(0, 0, 0, 150));
            g.drawString(s, tx + 2f, y + 3f);
        }
        g.setColor(c);
        g.drawString(s, tx, y);
    }

    static void gradientText(Graphics2D g, String s, float cx, float baseline, Font f, Paint paint, boolean shadow) {
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        float x = cx - fm.stringWidth(s) / 2f;
        if (shadow) {
            g.setColor(new Color(0, 0, 0, 160));
            g.drawString(s, x + 3f, baseline + 4f);
        }
        g.setPaint(paint);
        g.drawString(s, x, baseline);
    }

    static float spacedWidth(String s, Font f, float tracking) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D gg = img.createGraphics();
        FontMetrics fm = gg.getFontMetrics(f);
        gg.dispose();
        float w = 0;
        for (int i = 0; i < s.length(); i++) {
            w += fm.charWidth(s.charAt(i));
            if (i < s.length() - 1) {
                w += tracking;
            }
        }
        return w;
    }

    static void spaced(Graphics2D g, String s, double xd, double yd, Font f, float tracking, Color c, int align, boolean shadow) {
        float x = (float) xd;
        float y = (float) yd;
        FontMetrics fm = g.getFontMetrics(f);
        float total = 0;
        for (int i = 0; i < s.length(); i++) {
            total += fm.charWidth(s.charAt(i));
            if (i < s.length() - 1) {
                total += tracking;
            }
        }
        float cx = align == 1 ? x - total / 2f : align == 2 ? x - total : x;
        g.setFont(f);
        for (int pass = 0; pass < 2; pass++) {
            if (pass == 0) {
                if (!shadow) {
                    continue;
                }
                g.setColor(new Color(0, 0, 0, 150));
            } else {
                g.setColor(c);
            }
            float px = cx + (pass == 0 ? 2f : 0f);
            float py = y + (pass == 0 ? 3f : 0f);
            for (int i = 0; i < s.length(); i++) {
                String ch = String.valueOf(s.charAt(i));
                g.drawString(ch, px, py);
                px += fm.charWidth(s.charAt(i)) + tracking;
            }
        }
    }

    static float drawWrapped(Graphics2D g, String s, float x, float y, float maxWidth, float lineHeight,
                             Font f, Color c, int align, boolean shadow) {
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        String[] words = s.split(" ");
        StringBuilder line = new StringBuilder();
        float cy = y;
        for (String w : words) {
            String test = line.length() == 0 ? w : line + " " + w;
            if (fm.stringWidth(test) > maxWidth && line.length() > 0) {
                text(g, line.toString(), x, cy, f, c, align, shadow);
                line = new StringBuilder(w);
                cy += lineHeight;
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            text(g, line.toString(), x, cy, f, c, align, shadow);
            cy += lineHeight;
        }
        return cy;
    }

    static void vignette(Graphics2D g) {
        RadialGradientPaint p = new RadialGradientPaint(new Point2D.Float(640, 400), 780f,
            new float[] {0.55f, 1f}, new Color[] {new Color(0, 0, 0, 0), new Color(0, 0, 0, 150)});
        g.setPaint(p);
        g.fill(new Rectangle2D.Double(0, 0, 1280, 800));
    }

    static void dim(Graphics2D g, double a) {
        g.setColor(new Color(4, 3, 12, (int) clamp(Math.round(a * 255), 0, 255)));
        g.fillRect(0, 0, 1280, 800);
    }

    static void drawStars(Graphics2D g, double t, double strength) {
        for (int i = 0; i < STAR_N; i++) {
            double tw = 0.55 + 0.45 * sin(t * 1.4 + i * 1.9);
            double r = STAR_S[i] * (0.75 + 0.25 * tw);
            g.setColor(new Color(235, 232, 255, (int) clamp(Math.round((70 + 120 * tw) * strength), 0, 255)));
            g.fill(new Ellipse2D.Double(STAR_X[i] - r / 2, STAR_Y[i] - r / 2, r, r));
        }
    }

    static void drawRuneRing(Graphics2D g, double cx, double cy, double rx, double ry, double t, Color c, double a) {
        g.setColor(alpha(c, a));
        g.setStroke(new BasicStroke(2.2f));
        g.draw(new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2));
        g.setColor(alpha(c, a * 0.8));
        g.setStroke(new BasicStroke(1.8f, CAP, JOIN, 1f, new float[] {10f, 16f}, (float) (t * 20)));
        g.draw(new Ellipse2D.Double(cx - rx * 0.82, cy - ry * 0.82, rx * 1.64, ry * 1.64));
        for (int i = 0; i < 8; i++) {
            double ang = i * Math.PI / 4 + t * 0.08;
            double px = cx + Math.cos(ang) * rx * 0.91;
            double py = cy + Math.sin(ang) * ry * 0.91;
            Path2D d = new Path2D.Double();
            d.moveTo(px, py - 4);
            d.lineTo(px + 4, py);
            d.lineTo(px, py + 4);
            d.lineTo(px - 4, py);
            d.closePath();
            g.fill(d);
        }
    }

    // ------------------------------------------------------------------ realm backgrounds

    static void drawRealm(Graphics2D g, Realm r, double t) {
        g.setPaint(new GradientPaint(0, 0, r.skyTop, 0, 590, r.skyLow));
        g.fillRect(0, 0, 1280, 800);
        glow(g, 640, 520, 620, r.accent, 0.22);
        drawStars(g, t, 0.85);
        if (r.style == 0) {
            libraryBack(g, t, r);
        } else if (r.style == 1) {
            shipBack(g, t, r);
        } else if (r.style == 2) {
            cloudBack(g, t, r);
        } else {
            iceBack(g, t, r);
        }
        drawFloor(g, t, r);
        drawTorch(g, 68, 318, t, 1.0, flameColor(r), 1.2);
        drawTorch(g, 1212, 318, t + 1.3, 1.0, flameColor(r), 4.6);
        g.setPaint(new GradientPaint(0, 532, alpha(r.fog, 0), 0, 576, alpha(r.fog, 0.16)));
        g.fillRect(0, 532, 1280, 44);
        vignette(g);
    }

    static Color flameColor(Realm r) {
        if (r.style == 1) {
            return new Color(130, 246, 206);
        }
        if (r.style == 3) {
            return new Color(132, 224, 255);
        }
        return new Color(255, 178, 96);
    }

    private static void libraryBack(Graphics2D g, double t, Realm r) {
        double wx = 912;
        double wy = 236;
        glow(g, wx, wy, 330, r.accent, 0.36);
        g.setColor(new Color(12, 9, 24));
        g.fill(new Ellipse2D.Double(wx - 160, wy - 160, 320, 320));
        RadialGradientPaint glass = new RadialGradientPaint(new Point2D.Float((float) wx, (float) wy), 140f,
            new float[] {0f, 0.55f, 1f},
            new Color[] {new Color(196, 176, 255), new Color(88, 76, 194, 235), new Color(34, 28, 88, 240)});
        g.setPaint(glass);
        g.fill(new Ellipse2D.Double(wx - 140, wy - 140, 280, 280));
        g.setColor(new Color(8, 6, 20));
        g.setStroke(new BasicStroke(9f));
        g.draw(new Ellipse2D.Double(wx - 140, wy - 140, 280, 280));
        g.setStroke(new BasicStroke(3f));
        g.draw(new Ellipse2D.Double(wx - 96, wy - 96, 192, 192));
        g.draw(new Ellipse2D.Double(wx - 46, wy - 46, 92, 92));
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            g.setStroke(new BasicStroke(5f));
            g.draw(new Line2D.Double(wx + cos(a) * 46, wy + sin(a) * 46, wx + cos(a) * 140, wy + sin(a) * 140));
        }
        drawStarIcon(g, wx, wy, 26 + sin(t * 1.6) * 2, new Color(255, 240, 190));

        for (int side = 0; side < 2; side++) {
            double bx = side == 0 ? 0 : 1014;
            for (int row = 0; row < 10; row++) {
                double ry = 132 + row * 44;
                g.setColor(new Color(15, 11, 30));
                g.fill(new Rectangle2D.Double(bx + 6, ry, 256, 40));
                for (int i = 0; i < 17; i++) {
                    double bw = 9 + ((i * 7 + row * 3 + side) % 5);
                    double bh = 26 + ((i * 5 + row * 7 + side) % 11);
                    double bxx = bx + 12 + i * 14.5;
                    Color bc = BOOK_COLORS[(i * 3 + row * 5 + side) % BOOK_COLORS.length];
                    g.setColor(alpha(bc, 0.82));
                    g.fill(new RoundRectangle2D.Double(bxx, ry + 38 - bh, bw, bh, 3, 3));
                    if ((i + row) % 4 == 0) {
                        g.setColor(alpha(GOLD, 0.5));
                        g.fill(new Rectangle2D.Double(bxx + 2, ry + 38 - bh + 6, bw - 4, 2));
                    }
                }
                g.setColor(new Color(36, 24, 44));
                g.fill(new Rectangle2D.Double(bx, ry + 38, 268, 6));
                g.setColor(alpha(GOLD, 0.25));
                g.fill(new Rectangle2D.Double(bx, ry + 38, 268, 1));
            }
            g.setColor(new Color(10, 8, 22));
            g.fill(new RoundRectangle2D.Double(bx, 100, 268, 480, 10, 10));
            g.setColor(new Color(34, 24, 54));
            g.fill(new Rectangle2D.Double(side == 0 ? 266 : 1014, 100, 34, 480));
            g.setColor(alpha(GOLD, 0.22));
            g.fill(new Rectangle2D.Double(side == 0 ? 266 : 1014, 104, 2, 472));
            strokeRound(g, bx, 100, 268, 480, 10, alpha(GOLD, 0.25), 2.5);
        }

        // floating candles and open books
        double[][] candles = {{420, 286}, {574, 212}, {742, 300}, {1100, 300}, {176, 286}};
        for (int i = 0; i < candles.length; i++) {
            double cx = candles[i][0];
            double cy = candles[i][1] + sin(t * 1.3 + i * 1.7) * 7;
            glow(g, cx, cy - 16, 36, new Color(255, 190, 100), 0.55);
            g.setColor(new Color(244, 230, 200, 220));
            g.fill(new RoundRectangle2D.Double(cx - 4, cy - 8, 8, 24, 4, 4));
            drawFlame(g, cx, cy - 8, 0.32, t, i * 1.9, new Color(255, 190, 100));
        }
        double[][] books = {{500, 238}, {832, 170}, {640, 330}};
        for (int i = 0; i < books.length; i++) {
            drawFloatingBook(g, books[i][0] + sin(t * 0.9 + i) * 9, books[i][1] + cos(t * 1.2 + i) * 6, 0.7, t, i);
        }
    }

    private static void drawFloatingBook(Graphics2D g, double cx, double cy, double s, double t, int seed) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy);
        g2.scale(s, s);
        Path2D l = new Path2D.Double();
        l.moveTo(-46, 4);
        l.quadTo(-22, -12, 0, -4);
        l.lineTo(0, 26);
        l.quadTo(-20, 14, -42, 28);
        l.closePath();
        Path2D rr = new Path2D.Double();
        rr.moveTo(46, 4);
        rr.quadTo(22, -12, 0, -4);
        rr.lineTo(0, 26);
        rr.quadTo(20, 14, 42, 28);
        rr.closePath();
        glow(g2, 0, 10, 64, new Color(160, 140, 255), 0.2);
        g2.setPaint(vgrad(0, -8, 0, 28, new Color(244, 236, 220, 225), new Color(176, 164, 200, 205)));
        g2.fill(l);
        g2.fill(rr);
        g2.setColor(new Color(60, 40, 90, 140));
        g2.setStroke(new BasicStroke(1.4f, CAP, JOIN));
        for (int i = 0; i < 3; i++) {
            g2.draw(new Line2D.Double(-34, 6 + i * 6, -8, 1 + i * 7));
            g2.draw(new Line2D.Double(8, 1 + i * 7, 34, 6 + i * 6));
        }
        g2.setColor(alpha(GOLD, 0.7 + 0.25 * sin(t * 2 + seed)));
        g2.fill(new Ellipse2D.Double(-3, 2, 6, 6));
        g2.dispose();
    }

    private static void shipBack(Graphics2D g, double t, Realm r) {
        double mx = 984;
        double my = 148;
        double mr = 60;
        glow(g, mx, my, 270, new Color(208, 244, 218), 0.42);
        g.setPaint(new RadialGradientPaint(new Point2D.Float((float) mx, (float) my), (float) mr,
            new float[] {0f, 0.75f, 1f},
            new Color[] {new Color(248, 244, 222), new Color(214, 226, 200), new Color(148, 196, 180)}));
        g.fill(new Ellipse2D.Double(mx - mr, my - mr, mr * 2, mr * 2));
        g.setColor(new Color(110, 150, 146, 60));
        g.fill(new Ellipse2D.Double(mx - 24, my - 22, 26, 22));
        g.fill(new Ellipse2D.Double(mx + 8, my + 6, 34, 26));
        g.fill(new Ellipse2D.Double(mx - 34, my + 18, 14, 12));
        for (int i = 0; i < 4; i++) {
            g.setColor(new Color(150, 200, 200, 16));
            g.fill(new RoundRectangle2D.Double(700 + sin(t * 0.2 + i) * 26 + i * 36, 160 + i * 24, 320 - i * 42, 9, 9, 9));
        }

        // ghost ship silhouette
        double sx = 852;
        double sy = 514;
        glow(g, sx + 30, sy - 50, 240, new Color(120, 240, 200), 0.24);
        g.setColor(new Color(8, 22, 34, 238));
        Path2D hull = new Path2D.Double();
        hull.moveTo(sx - 140, sy - 22);
        hull.quadTo(sx, sy + 30, sx + 164, sy - 28);
        hull.lineTo(sx + 124, sy + 12);
        hull.quadTo(sx + 10, sy + 48, sx - 112, sy + 6);
        hull.closePath();
        g.fill(hull);
        g.fill(new RoundRectangle2D.Double(sx + 86, sy - 66, 58, 48, 7, 7));
        g.setStroke(new BasicStroke(4f));
        g.setColor(new Color(10, 26, 40, 242));
        g.draw(new Line2D.Double(sx - 44, sy - 12, sx - 44, sy - 156));
        g.draw(new Line2D.Double(sx + 12, sy - 8, sx + 12, sy - 184));
        g.draw(new Line2D.Double(sx + 68, sy - 14, sx + 68, sy - 138));
        g.setColor(new Color(130, 226, 196, 46));
        int[][] sails = {{-44, -150, 48, 70}, {12, -178, 70, 94}, {68, -134, 44, 64}};
        for (int[] s : sails) {
            Path2D sail = new Path2D.Double();
            sail.moveTo(sx + s[0] + 3, sy + s[1]);
            sail.quadTo(sx + s[0] + s[2] * 0.75, sy + s[1] + s[3] * 0.35, sx + s[0] + s[2] * 0.62, sy + s[1] + s[3]);
            sail.lineTo(sx + s[0] + 4, sy + s[1] + s[3] + 12);
            sail.closePath();
            g.fill(sail);
        }
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(150, 244, 214, 95));
        g.draw(hull);
        g.setColor(new Color(255, 222, 140, 230));
        g.fill(new Ellipse2D.Double(sx + 102, sy - 44, 6, 6));
        g.fill(new Ellipse2D.Double(sx - 84, sy - 30, 5, 5));
        g.fill(new Ellipse2D.Double(sx + 36, sy - 78, 5, 5));

        // sea
        g.setPaint(new GradientPaint(0, 520, new Color(16, 62, 72), 0, 800, new Color(4, 14, 28)));
        g.fillRect(0, 520, 1280, 280);
        g.setColor(new Color(170, 238, 214, 42));
        g.fillRect(0, 520, 1280, 2);
        for (int i = 0; i < 11; i++) {
            double yy = 534 + i * 19;
            double amp = 3 + i * 0.7;
            g.setColor(new Color(120, 220, 202, 26 + i * 3));
            g.setStroke(new BasicStroke(1.6f, CAP, JOIN));
            Path2D wave = new Path2D.Double();
            for (int x = 0; x <= 1280; x += 32) {
                double wy = yy + sin(x * 0.02 + t * (1.2 + i * 0.08) + i) * amp;
                if (x == 0) {
                    wave.moveTo(x, wy);
                } else {
                    wave.lineTo(x, wy);
                }
            }
            g.draw(wave);
        }
        for (int i = 0; i < 9; i++) {
            double yy = 534 + i * 15;
            double w = 36 + i * 9;
            double off = sin(t * 1.4 + i) * 10;
            g.setColor(new Color(246, 238, 206, 80 - i * 6));
            g.fill(new RoundRectangle2D.Double(mx - w / 2 + off, yy, w, 3.5, 3, 3));
        }
    }

    private static void cloudBand(Graphics2D g, double y, double t, Color color, double speed, double height) {
        g.setColor(color);
        for (int i = 0; i < 15; i++) {
            double cx = ((i * 113 + t * speed) % 1560) - 140;
            double cy = y + sin(i * 1.7) * height * 0.22;
            double rx = 90 + (i % 4) * 30;
            double ry = height * (0.55 + (i % 3) * 0.13);
            g.fill(new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2));
        }
    }

    private static void drawTower(Graphics2D g, double x, double baseY, double w, double h, double roofH,
                                  Color body, Color roof, Color window) {
        g.setPaint(vgrad(x, baseY - h, baseY, mix(body, Color.WHITE, 0.12), body));
        g.fill(new Rectangle2D.Double(x - w / 2, baseY - h, w, h));
        Path2D rf = new Path2D.Double();
        rf.moveTo(x - w / 2 - 8, baseY - h + 2);
        rf.lineTo(x, baseY - h - roofH);
        rf.lineTo(x + w / 2 + 8, baseY - h + 2);
        rf.closePath();
        g.setPaint(vgrad(x, baseY - h - roofH, baseY - h, mix(roof, Color.WHITE, 0.15), roof));
        g.fill(rf);
        g.setColor(alpha(GOLD, 0.5));
        g.fill(new Rectangle2D.Double(x - w / 2 - 3, baseY - h - 2, w + 6, 4));
        int rows = (int) (h / 46);
        for (int i = 0; i < rows; i++) {
            double wy = baseY - h + 26 + i * 42;
            if (wy > baseY - 20) {
                break;
            }
            g.setColor(alpha(window, 0.9));
            g.fill(new RoundRectangle2D.Double(x - 4, wy, 8, 15, 5, 5));
        }
    }

    private static void cloudBack(Graphics2D g, double t, Realm r) {
        glow(g, 940, 338, 430, new Color(255, 186, 116), 0.46);
        double sx = 946;
        double sy = 342;
        double sr = 78;
        g.setPaint(new RadialGradientPaint(new Point2D.Float((float) sx, (float) sy), (float) sr,
            new float[] {0f, 0.7f, 1f},
            new Color[] {new Color(255, 246, 214), new Color(255, 206, 142), new Color(246, 142, 110)}));
        g.fill(new Ellipse2D.Double(sx - sr, sy - sr, sr * 2, sr * 2));
        cloudBand(g, 430, t, new Color(86, 50, 108, 135), 5, 82);

        // far floating island
        double bob = sin(t * 0.7) * 6;
        g.setColor(new Color(44, 30, 82, 225));
        Path2D isle = new Path2D.Double();
        isle.moveTo(118, 330 + bob);
        isle.quadTo(176, 310 + bob, 246, 330 + bob);
        isle.quadTo(226, 372 + bob, 196, 402 + bob);
        isle.quadTo(170, 372 + bob, 140, 366 + bob);
        isle.closePath();
        g.fill(isle);
        drawTower(g, 178, 332 + bob, 26, 62, 30, new Color(44, 30, 82, 235), new Color(74, 44, 98, 235), new Color(255, 208, 140));

        // main citadel island
        g.setColor(new Color(40, 28, 76, 238));
        Path2D rock = new Path2D.Double();
        rock.moveTo(690, 522);
        rock.lineTo(1178, 522);
        rock.quadTo(1110, 564, 1040, 584);
        rock.quadTo(958, 618, 900, 588);
        rock.quadTo(812, 570, 690, 522);
        rock.closePath();
        g.fill(rock);
        Color body = new Color(38, 26, 78, 240);
        Color roof = new Color(64, 34, 92, 240);
        Color win = new Color(255, 210, 140);
        drawTower(g, 764, 522, 44, 138, 54, body, roof, win);
        drawTower(g, 838, 522, 68, 226, 86, body, roof, win);
        drawTower(g, 936, 522, 86, 286, 104, body, roof, win);
        drawTower(g, 1034, 522, 58, 186, 72, body, roof, win);
        drawTower(g, 1104, 522, 42, 128, 50, body, roof, win);
        // bridge arches between towers
        g.setColor(alpha(new Color(38, 26, 78), 0.96));
        g.fill(new RoundRectangle2D.Double(800, 458, 92, 16, 8, 8));
        g.fill(new RoundRectangle2D.Double(978, 400, 72, 16, 8, 8));
        // flags
        for (int i = 0; i < 3; i++) {
            double fx = new double[] {936, 838, 1034}[i];
            double fy = new double[] {228, 290, 332}[i];
            Path2D flag = new Path2D.Double();
            flag.moveTo(fx, fy);
            flag.quadTo(fx + 24, fy + sin(t * 3 + i) * 8, fx + 42, fy + 10 + sin(t * 2.4 + i) * 5);
            flag.lineTo(fx, fy + 20);
            flag.closePath();
            g.setColor(new Color(245, 150, 110, 200));
            g.fill(flag);
        }
        cloudBand(g, 508, t, new Color(238, 150, 150, 58), 9, 86);
        cloudBand(g, 560, t, new Color(250, 184, 160, 46), 12, 60);
        // birds
        g.setColor(new Color(30, 20, 56, 170));
        g.setStroke(new BasicStroke(2.4f, CAP, JOIN));
        for (int i = 0; i < 4; i++) {
            double bx = 560 + i * 40 + sin(t * 0.5 + i) * 14;
            double by = 268 + (i % 2) * 22 + cos(t * 1.4 + i) * 5;
            g.draw(new QuadCurve2D.Double(bx - 9, by, bx - 3, by - 6, bx, by));
            g.draw(new QuadCurve2D.Double(bx, by, bx + 3, by - 6, bx + 9, by));
        }
    }

    private static void drawSpire(Graphics2D g, double x, double baseY, double w, double h, double roofH, double alphaBody) {
        g.setPaint(vgrad(x, baseY - h - roofH, baseY, alpha(new Color(178, 224, 250), alphaBody), alpha(new Color(30, 64, 114), alphaBody)));
        g.fill(new Path2D.Double() {{ moveTo(x - w / 2, baseY); lineTo(x - w * 0.36, baseY - h); lineTo(x, baseY - h - roofH); lineTo(x + w * 0.36, baseY - h); lineTo(x + w / 2, baseY); closePath(); }});
        g.setColor(new Color(220, 246, 255, 85));
        g.fill(new Polygon(new int[] {(int) x - 2, (int) x - 4, (int) x + 2}, new int[] {(int) (baseY - h - roofH + 12), (int) (baseY - h * 0.48), (int) baseY}, 3));
        g.setColor(new Color(130, 232, 255, 200));
        double wy = baseY - h * 0.42;
        double wh = Math.max(8, h * 0.1);
        g.fill(new RoundRectangle2D.Double(x - 4, wy, 8, wh, 5, 5));
    }

    private static void iceBack(Graphics2D g, double t, Realm r) {
        // aurora ribbons
        for (int b = 0; b < 3; b++) {
            Color ac = b == 0 ? new Color(90, 232, 208) : b == 1 ? new Color(140, 126, 255) : new Color(96, 200, 255);
            for (int pass = 0; pass < 2; pass++) {
                Path2D p = new Path2D.Double();
                for (int x = 0; x <= 1280; x += 32) {
                    double y = 160 + b * 40 + sin(x * 0.006 + t * (0.35 + b * 0.08) + b * 1.7) * 52
                        + sin(x * 0.013 - t * 0.25 + b) * 18;
                    if (x == 0) {
                        p.moveTo(x, y);
                    } else {
                        p.lineTo(x, y);
                    }
                }
                g.setStroke(new BasicStroke(pass == 0 ? 48 - b * 12 : 14 - b * 3, CAP, JOIN));
                g.setColor(alpha(ac, pass == 0 ? 0.10 : 0.18));
                g.draw(p);
            }
        }
        // distant peaks
        double[][] pts = {{-40, 560}, {-40, 470}, {70, 396}, {150, 466}, {246, 342}, {350, 476},
            {446, 402}, {552, 506}, {650, 428}, {748, 486}, {872, 376}, {986, 478}, {1094, 418},
            {1210, 476}, {1320, 406}, {1320, 560}};
        Path2D mount = new Path2D.Double();
        mount.moveTo(pts[0][0], pts[0][1]);
        for (int i = 1; i < pts.length; i++) {
            mount.lineTo(pts[i][0], pts[i][1]);
        }
        mount.closePath();
        g.setPaint(vgrad(0, 340, 0, 560, new Color(32, 64, 112), new Color(10, 22, 50)));
        g.fill(mount);
        // snow caps
        g.setColor(new Color(206, 234, 255, 60));
        g.fill(new Polygon(new int[] {246, 226, 248, 268}, new int[] {342, 378, 368, 376}, 4));
        g.fill(new Polygon(new int[] {872, 850, 874, 896}, new int[] {376, 412, 400, 408}, 4));
        g.fill(new Polygon(new int[] {1094, 1074, 1096, 1116}, new int[] {418, 448, 438, 446}, 4));

        // ice palace
        glow(g, 930, 400, 300, r.accent, 0.26);
        g.setColor(new Color(54, 104, 156, 190));
        g.fill(new Rectangle2D.Double(790, 430, 320, 130));
        g.setColor(new Color(86, 142, 190, 180));
        g.fill(new Rectangle2D.Double(866, 390, 150, 170));
        for (int i = 0; i < 10; i++) {
            double wx = 806 + i * 31;
            double wy = 456 + (i % 2) * 26;
            g.setColor(new Color(154, 238, 255, 200));
            g.fill(new RoundRectangle2D.Double(wx, wy, 8, 22, 6, 6));
        }
        drawSpire(g, 792, 560, 38, 172, 58, 0.84);
        drawSpire(g, 854, 560, 52, 244, 78, 0.88);
        drawSpire(g, 932, 560, 68, 326, 98, 0.92);
        drawSpire(g, 1012, 560, 52, 226, 74, 0.88);
        drawSpire(g, 1090, 560, 40, 156, 54, 0.84);
    }

    private static void drawFloor(Graphics2D g, double t, Realm r) {
        if (r.style == 1) {
            // ship railing and deck
            g.setColor(new Color(18, 18, 30, 240));
            g.fill(new RoundRectangle2D.Double(0, 548, 1280, 12, 8, 8));
            g.setPaint(vgrad(0, 560, 0, 800, new Color(50, 38, 48), new Color(12, 12, 22)));
            g.fillRect(0, 560, 1280, 240);
            g.setColor(alpha(GOLD, 0.18));
            g.fillRect(0, 560, 1280, 2);
            g.setStroke(new BasicStroke(2.2f, CAP, JOIN));
            for (int i = -10; i <= 10; i++) {
                g.setColor(new Color(10, 10, 20, 150));
                g.draw(new Line2D.Double(640 + i * 100, 562, 640 + i * 250, 800));
            }
            for (int i = 0; i < 7; i++) {
                double y = 576 + i * i * 5 + i * 10;
                g.setColor(new Color(10, 10, 20, 90));
                g.setStroke(new BasicStroke(1.6f));
                g.draw(new Line2D.Double(0, y, 1280, y));
            }
            glow(g, 640, 604, 300, r.accent, 0.18);
            drawRuneRing(g, 640, 606, 300, 24, t, r.accent, 0.3);
            return;
        }
        if (r.style == 2) {
            g.setPaint(vgrad(0, 560, 0, 800, new Color(74, 48, 92), new Color(16, 12, 34)));
            g.fillRect(0, 560, 1280, 240);
            g.setColor(alpha(GOLD, 0.22));
            g.fillRect(0, 560, 1280, 2);
            g.setStroke(new BasicStroke(1.3f));
            for (int i = -8; i <= 8; i++) {
                g.setColor(alpha(new Color(255, 200, 150), 0.09));
                g.draw(new Line2D.Double(640 + i * 90, 562, 640 + i * 260, 800));
            }
            for (int i = 0; i < 7; i++) {
                double y = 578 + i * i * 5 + i * 11;
                g.setColor(new Color(255, 200, 150, 30));
                g.draw(new Line2D.Double(0, y, 1280, y));
            }
            glow(g, 640, 604, 320, r.accent, 0.24);
            drawRuneRing(g, 640, 606, 310, 25, t, r.accent2, 0.34);
            g.setColor(new Color(250, 178, 170, 40));
            g.fill(new Ellipse2D.Double(-150, 548, 420, 112));
            g.fill(new Ellipse2D.Double(1010, 552, 420, 102));
            return;
        }
        if (r.style == 3) {
            g.setPaint(vgrad(0, 560, 0, 800, new Color(28, 62, 102), new Color(5, 12, 30)));
            g.fillRect(0, 560, 1280, 240);
            g.setColor(alpha(new Color(150, 232, 255), 0.28));
            g.fillRect(0, 560, 1280, 2);
            g.setStroke(new BasicStroke(1.4f));
            for (int i = -8; i <= 8; i++) {
                g.draw(new Line2D.Double(640 + i * 90, 562, 640 + i * 260, 800));
            }
            for (int i = 0; i < 7; i++) {
                double y = 578 + i * i * 5 + i * 11;
                g.draw(new Line2D.Double(0, y, 1280, y));
            }
            g.setColor(new Color(150, 232, 255, 56));
            g.setStroke(new BasicStroke(1.6f, CAP, JOIN));
            Path2D crack = new Path2D.Double();
            crack.moveTo(80, 640);
            crack.lineTo(230, 610);
            crack.lineTo(310, 662);
            crack.lineTo(470, 630);
            crack.moveTo(860, 668);
            crack.lineTo(1010, 628);
            crack.lineTo(1120, 660);
            crack.lineTo(1250, 620);
            g.draw(crack);
            glow(g, 640, 604, 320, r.accent, 0.22);
            drawRuneRing(g, 640, 606, 310, 25, t, r.accent, 0.34);
            g.setColor(new Color(220, 244, 255, 22));
            g.fill(new Ellipse2D.Double(-140, 566, 380, 90));
            g.fill(new Ellipse2D.Double(1040, 570, 380, 86));
            return;
        }
        // library polished floor
        g.setPaint(vgrad(0, 560, 0, 800, new Color(34, 20, 62), new Color(8, 6, 20)));
        g.fillRect(0, 560, 1280, 240);
        glow(g, 912, 620, 260, r.accent, 0.22);
        g.setColor(alpha(r.accent, 0.28));
        g.fillRect(0, 560, 1280, 2);
        g.setStroke(new BasicStroke(1.3f));
        for (int i = -8; i <= 8; i++) {
            g.setColor(alpha(GOLD, 0.09));
            g.draw(new Line2D.Double(640 + i * 90, 562, 640 + i * 260, 800));
        }
        for (int i = 0; i < 7; i++) {
            double y = 578 + i * i * 5 + i * 11;
            g.setColor(alpha(GOLD, 0.09));
            g.draw(new Line2D.Double(0, y, 1280, y));
        }
        drawRuneRing(g, 640, 606, 310, 25, t, r.accent, 0.32);
    }

    static void drawFlame(Graphics2D g, double x, double y, double scale, double t, double seed, Color color) {
        double sway1 = sin(t * 8.5 + seed) * 3.5;
        double sway2 = sin(t * 11.3 + seed * 2.1) * 2.2;
        double s = scale;
        Path2D outer = new Path2D.Double();
        outer.moveTo(x - 11 * s, y);
        outer.curveTo(x - 19 * s, y - 22 * s, x - 6 * s + sway1, y - 34 * s, x + sway2, y - 58 * s);
        outer.curveTo(x + 12 * s + sway1, y - 38 * s, x + 20 * s, y - 20 * s, x + 10 * s, y);
        outer.closePath();
        g.setPaint(vgrad(x, y - 58 * s, x, y, alpha(color, 0.95), alpha(color, 0.55)));
        g.fill(outer);
        Path2D inner = new Path2D.Double();
        inner.moveTo(x - 6 * s, y);
        inner.curveTo(x - 10 * s, y - 14 * s, x - 2 * s + sway2, y - 22 * s, x + sway1 * 0.5, y - 36 * s);
        inner.curveTo(x + 8 * s + sway2, y - 20 * s, x + 11 * s, y - 12 * s, x + 6 * s, y);
        inner.closePath();
        g.setColor(mix(color, Color.WHITE, 0.55));
        g.fill(inner);
        g.setColor(new Color(255, 255, 255, 190));
        g.fill(new Ellipse2D.Double(x - 3 * s, y - 17 * s, 6 * s, 12 * s));
    }

    static void drawTorch(Graphics2D g, double x, double y, double t, double scale, Color flame, double seed) {
        glow(g, x, y - 34 * scale, 150 * scale, flame, 0.42);
        g.setColor(new Color(30, 26, 40, 235));
        g.fill(new RoundRectangle2D.Double(x - 5 * scale, y + 4 * scale, 10 * scale, 34 * scale, 4, 4));
        Path2D bowl = new Path2D.Double();
        bowl.moveTo(x - 22 * scale, y - 6 * scale);
        bowl.lineTo(x + 22 * scale, y - 6 * scale);
        bowl.lineTo(x + 12 * scale, y + 10 * scale);
        bowl.lineTo(x - 12 * scale, y + 10 * scale);
        bowl.closePath();
        g.setPaint(vgrad(x, y - 6 * scale, x, y + 10 * scale, new Color(150, 110, 70), new Color(46, 34, 42)));
        g.fill(bowl);
        g.setColor(alpha(GOLD, 0.8));
        g.setStroke(new BasicStroke((float) (3 * scale), CAP, JOIN));
        g.draw(new Line2D.Double(x - 22 * scale, y - 6 * scale, x + 22 * scale, y - 6 * scale));
        drawFlame(g, x, y - 5 * scale, scale, t, seed, flame);
    }

    // ------------------------------------------------------------------ title scene

    static void drawTitleScene(Graphics2D g, double t) {
        g.setPaint(new GradientPaint(0, 0, new Color(7, 7, 24), 0, 360, new Color(30, 16, 52)));
        g.fillRect(0, 0, 1280, 430);
        g.setPaint(new GradientPaint(0, 360, new Color(64, 26, 58), 0, 730, new Color(10, 8, 22)));
        g.fillRect(0, 360, 1280, 440);
        drawStars(g, t, 1.0);

        double ex = 640;
        double ey = 212;
        double er = 118;
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8 + t * 0.02;
            double len = 300 + ((i % 2 == 0) ? 84 : 34) + sin(t * 0.6 + i) * 14;
            Path2D ray = new Path2D.Double();
            ray.moveTo(ex + cos(a - 0.035) * er, ey + sin(a - 0.035) * er);
            ray.lineTo(ex + cos(a) * len, ey + sin(a) * len);
            ray.lineTo(ex + cos(a + 0.035) * er, ey + sin(a + 0.035) * er);
            ray.closePath();
            g.setColor(new Color(255, 170, 90, i % 2 == 0 ? 11 : 6));
            g.fill(ray);
        }
        glow(g, ex, ey, 370, new Color(255, 150, 80), 0.44);
        g.setStroke(new BasicStroke(12f, CAP, JOIN));
        g.setPaint(new LinearGradientPaint(0, (float) (ey - er), 0, (float) (ey + er),
            new float[] {0f, 0.5f, 1f},
            new Color[] {new Color(255, 222, 150), new Color(255, 138, 84), new Color(196, 72, 100)}));
        g.draw(new Ellipse2D.Double(ex - er, ey - er, er * 2, er * 2));
        g.setStroke(new BasicStroke(2.2f));
        g.setColor(new Color(255, 220, 160, 100));
        g.draw(new Ellipse2D.Double(ex - er - 19, ey - er - 19, (er + 19) * 2, (er + 19) * 2));
        g.setStroke(new BasicStroke(3f, CAP, JOIN, 1f, new float[] {4f, 18f}, (float) (t * 18)));
        g.setColor(new Color(255, 236, 190, 150));
        g.draw(new Ellipse2D.Double(ex - er - 36, ey - er - 36, (er + 36) * 2, (er + 36) * 2));
        g.setPaint(new RadialGradientPaint(new Point2D.Float((float) ex, (float) ey), (float) er,
            new float[] {0f, 0.7f, 1f},
            new Color[] {new Color(22, 13, 38), new Color(11, 8, 22), new Color(36, 17, 42)}));
        g.fill(new Ellipse2D.Double(ex - er, ey - er, er * 2, er * 2));
        glow(g, ex, ey - 8, 130, new Color(255, 176, 86), 0.34);
        drawCrown(g, ex, ey - 4, 150, new Color(255, 208, 116), new Color(255, 150, 80));

        // floating rune diamonds beside the eclipse
        for (int i = 0; i < 6; i++) {
            double a = t * 0.25 + i * Math.PI / 3;
            double px = ex + cos(a) * 310;
            double py = ey + sin(a) * 150;
            g.setColor(new Color(255, 214, 150, 70 + (int) (40 * sin(t * 2 + i))));
            Path2D d = new Path2D.Double();
            d.moveTo(px, py - 6); d.lineTo(px + 5, py); d.lineTo(px, py + 6); d.lineTo(px - 5, py); d.closePath();
            g.fill(d);
        }
        glow(g, 640, 600, 540, new Color(255, 120, 80), 0.18);
        drawSkyline(g, t);
        drawPillar(g, 0, 70, 800);
        drawPillar(g, 1210, 70, 800);
        drawTorch(g, 74, 330, t, 1.0, new Color(255, 180, 96), 3.1);
        drawTorch(g, 1206, 330, t + 1.4, 1.0, new Color(255, 180, 96), 6.7);
        g.setPaint(new GradientPaint(0, 540, new Color(6, 5, 14, 0), 0, 800, new Color(6, 5, 14, 210)));
        g.fillRect(0, 540, 1280, 260);
        vignette(g);
    }

    private static void drawPillar(Graphics2D g, double x, double w, double h) {
        g.setPaint(vgrad(x, 0, h, new Color(24, 17, 44), new Color(6, 5, 14)));
        g.fill(new Rectangle2D.Double(x, 0, w, h));
        g.setColor(new Color(10, 8, 20, 220));
        g.fill(new Rectangle2D.Double(x, 0, w, h));
        g.setColor(alpha(GOLD, 0.18));
        g.fill(new Rectangle2D.Double(x == 0 ? w - 3 : x, 104, 3, h - 104));
        for (int i = 0; i < 3; i++) {
            double y = 104 + i * 22 + (i == 1 ? 4 : 0);
            g.setPaint(vgrad(x, y, y + 14, new Color(48, 34, 72), new Color(18, 12, 34)));
            g.fill(new RoundRectangle2D.Double(x - (x == 0 ? 0 : 8), y, w + (x == 0 ? 14 : 14), 14, 8, 8));
            g.setColor(alpha(GOLD, 0.35));
            g.fill(new Rectangle2D.Double(x - (x == 0 ? 0 : 8), y, w + 14, 2));
        }
    }

    private static void drawSkyline(Graphics2D g, double t) {
        // far ridge
        int[][] far = {{0, 640}, {80, 566}, {170, 608}, {262, 548}, {355, 614}, {450, 580}, {560, 652},
            {700, 642}, {800, 592}, {884, 634}, {992, 556}, {1100, 604}, {1192, 548}, {1280, 592}, {1280, 800}, {0, 800}};
        Path2D p = new Path2D.Double();
        p.moveTo(far[0][0], far[0][1]);
        for (int i = 1; i < far.length; i++) {
            p.lineTo(far[i][0], far[i][1]);
        }
        p.closePath();
        g.setPaint(vgrad(0, 540, 0, 800, new Color(24, 15, 42, 230), new Color(8, 7, 18, 250)));
        g.fill(p);

        // ruined arches, left and right
        for (int side = 0; side < 2; side++) {
            Graphics2D g2 = (Graphics2D) g.create();
            if (side == 1) {
                g2.translate(1280, 0);
                g2.scale(-1, 1);
            }
            g2.setColor(new Color(9, 8, 20, 245));
            g2.fill(new Rectangle2D.Double(150, 560, 38, 260));
            g2.fill(new Rectangle2D.Double(310, 610, 34, 220));
            Path2D arch = new Path2D.Double();
            arch.moveTo(150, 640); arch.quadTo(246, 478, 344, 640); arch.lineTo(344, 676); arch.quadTo(246, 528, 150, 676); arch.closePath();
            g2.fill(arch);
            g2.fill(new Rectangle2D.Double(138, 552, 62, 16));
            glow(g2, 250, 620, 110, new Color(255, 140, 80), 0.34);
            Path2D window = new Path2D.Double();
            window.moveTo(232, 670); window.quadTo(246, 590, 262, 670); window.closePath();
            g2.setColor(new Color(255, 176, 100, 180 + (int) (40 * sin(t * 2.2))));
            g2.fill(window);
            // twisted spires
            g2.setColor(new Color(10, 8, 22, 245));
            g2.fill(new Polygon(new int[] {392, 410, 438}, new int[] {760, 560, 760}, 3));
            g2.fill(new Polygon(new int[] {436, 450, 470}, new int[] {760, 628, 760}, 3));
            g2.dispose();
        }
    }

    static void drawCrown(Graphics2D g, double cx, double cy, double size, Color gold, Color jewel) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy);
        double s = size / 100.0;
        g2.scale(s, s);
        Path2D crown = new Path2D.Double();
        crown.moveTo(-44, 26);
        crown.lineTo(-52, -26);
        crown.lineTo(-26, -8);
        crown.lineTo(-20, -14);
        crown.lineTo(0, -38);
        crown.lineTo(20, -14);
        crown.lineTo(26, -8);
        crown.lineTo(52, -26);
        crown.lineTo(44, 26);
        crown.closePath();
        g2.setPaint(vgrad(0, -38 * s, 28 * s, mix(gold, Color.WHITE, 0.45), mix(gold, new Color(70, 36, 34), 0.42)));
        g2.fill(crown);
        g2.setColor(alpha(mix(gold, new Color(40, 22, 22), 0.6), 0.9));
        g2.setStroke(new BasicStroke(3f, CAP, JOIN));
        g2.draw(crown);
        g2.setPaint(vgrad(0, 14 * s, 30 * s, mix(gold, Color.WHITE, 0.3), mix(gold, new Color(50, 26, 26), 0.5)));
        g2.fill(new RoundRectangle2D.Double(-46, 14, 92, 15, 7, 7));
        // jewels
        for (int i = 0; i < 3; i++) {
            double jx = new double[] {-46, 0, 46}[i];
            double jy = new double[] {-24, -37, -24}[i];
            double jr = i == 1 ? 7 : 5.5;
            g2.setPaint(new RadialGradientPaint(new Point2D.Float((float) jx, (float) jy), (float) jr,
                new float[] {0f, 0.5f, 1f}, new Color[] {mix(jewel, Color.WHITE, 0.7), jewel, mix(jewel, new Color(40, 20, 40), 0.4)}));
            g2.fill(new Ellipse2D.Double(jx - jr, jy - jr, jr * 2, jr * 2));
        }
        for (int i = 0; i < 5; i++) {
            double jx = -34 + i * 17;
            g2.setColor(i % 2 == 0 ? jewel : mix(jewel, Color.WHITE, 0.45));
            g2.fill(new Ellipse2D.Double(jx - 3.2, 18.4, 6.4, 6.4));
        }
        g2.dispose();
    }

    // ------------------------------------------------------------------ heroes

    static void drawHero(Graphics2D g, int cls, double cx, double feetY, double scale, double t, double dx, double aura) {
        HeroClass hc = GameData.CLASSES[cls];
        double bob = sin(t * 2.2 + cls * 1.3) * 2.2 * (1.0 - clamp(aura, 0, 1) * 0.6);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx + dx, feetY + bob * scale);
        g2.scale(scale, scale);
        if (aura > 0.01) {
            glow(g2, 0, -132, 176, hc.glow, clamp(aura, 0, 1) * 0.55);
            glow(g2, 0, -132, 100, hc.color, clamp(aura, 0, 1) * 0.22);
        }
        g2.setColor(new Color(0, 0, 0, 86));
        g2.fill(new Ellipse2D.Double(-62, 2, 124, 18));
        if (cls == 0) {
            drawWarrior(g2, t);
        } else if (cls == 1) {
            drawMage(g2, t);
        } else {
            drawRogue(g2, t);
        }
        g2.dispose();
    }

    private static void drawPauldron(Graphics2D g, double cx, double cy, double rx, double ry) {
        g.setPaint(vgrad(cx, cy - ry, cx, cy + ry, new Color(188, 194, 214), new Color(62, 66, 92)));
        g.fill(new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2));
        g.setColor(GOLD);
        g.setStroke(new BasicStroke(3f, CAP, JOIN));
        g.draw(new Arc2D.Double(cx - rx, cy - ry, rx * 2, ry * 2, 18, 144, Arc2D.OPEN));
    }

    private static void drawWarrior(Graphics2D g, double t) {
        // cape
        Path2D cape = new Path2D.Double();
        cape.moveTo(-36, -170);
        cape.curveTo(-92, -150, -104, -70, -88, -8);
        cape.curveTo(-74, -22, -62, -12, -48, -26);
        cape.curveTo(-40, -18, -30, -22, -24, -32);
        cape.lineTo(24, -32);
        cape.curveTo(36, -20, 48, -26, 58, -40);
        cape.curveTo(78, -80, 72, -140, 36, -170);
        cape.closePath();
        paintPath(g, cape, vgrad(0, -170, 0, -10, new Color(168, 38, 50), new Color(66, 16, 34)), new Color(46, 10, 24), 3f);
        g.setColor(new Color(255, 120, 100, 50));
        g.setStroke(new BasicStroke(3f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-62, -140, -80, -84, -70, -34));

        // legs and boots
        g.setPaint(vgrad(0, -68, 0, 0, new Color(82, 82, 108), new Color(32, 30, 48)));
        g.fill(new RoundRectangle2D.Double(-36, -68, 27, 64, 12, 12));
        g.fill(new RoundRectangle2D.Double(9, -68, 27, 64, 12, 12));
        g.setColor(new Color(44, 32, 40));
        g.fill(new RoundRectangle2D.Double(-41, -18, 34, 22, 10, 10));
        g.fill(new RoundRectangle2D.Double(7, -18, 34, 22, 10, 10));
        g.setColor(GOLD);
        g.fill(new RoundRectangle2D.Double(-41, -6, 34, 4, 2, 2));
        g.fill(new RoundRectangle2D.Double(7, -6, 34, 4, 2, 2));
        g.setColor(new Color(128, 132, 154));
        g.fill(new Ellipse2D.Double(-30, -54, 16, 12));
        g.fill(new Ellipse2D.Double(14, -54, 16, 12));

        // tabard
        Path2D tab = new Path2D.Double();
        tab.moveTo(-38, -100); tab.lineTo(38, -100); tab.lineTo(46, -42); tab.lineTo(0, -28); tab.lineTo(-46, -42); tab.closePath();
        paintPath(g, tab, vgrad(0, -100, 0, -28, new Color(198, 54, 62), new Color(94, 22, 38)), new Color(60, 14, 24), 2.5f);
        g.setColor(GOLD);
        g.fill(new Rectangle2D.Double(-2, -96, 4, 62));

        // torso
        Path2D torso = new Path2D.Double();
        torso.moveTo(-42, -170); torso.curveTo(-48, -150, -42, -118, -36, -98); torso.lineTo(36, -98);
        torso.curveTo(42, -118, 48, -150, 42, -170); torso.closePath();
        paintPath(g, torso, vgrad(0, -170, 0, -98, new Color(164, 170, 190), new Color(64, 68, 92)), new Color(30, 32, 48), 3f);
        g.setColor(new Color(255, 255, 255, 34));
        g.fill(new RoundRectangle2D.Double(-27, -160, 15, 44, 8, 8));
        Path2D gem = new Path2D.Double();
        gem.moveTo(0, -148); gem.lineTo(13, -131); gem.lineTo(0, -114); gem.lineTo(-13, -131); gem.closePath();
        g.setPaint(vgrad(0, -148, 0, -114, GOLD_LIGHT, new Color(196, 120, 40)));
        g.fill(gem);
        g.setColor(new Color(60, 30, 10));
        g.setStroke(new BasicStroke(2f));
        g.draw(gem);

        // belt
        g.setColor(new Color(58, 38, 30));
        g.fill(new RoundRectangle2D.Double(-41, -104, 82, 14, 6, 6));
        g.setColor(GOLD);
        g.fill(new RoundRectangle2D.Double(-10, -106, 20, 18, 5, 5));
        g.setColor(new Color(70, 40, 14));
        g.fill(new RoundRectangle2D.Double(-5, -101, 10, 8, 3, 3));

        // shield arm
        g.setColor(new Color(58, 62, 86));
        g.setStroke(new BasicStroke(24f, CAP, JOIN));
        g.draw(new Line2D.Double(-42, -154, -64, -114));
        Path2D shield = new Path2D.Double();
        shield.moveTo(-92, -140); shield.lineTo(-38, -140); shield.curveTo(-36, -104, -50, -82, -65, -64);
        shield.curveTo(-80, -82, -94, -104, -92, -140); shield.closePath();
        paintPath(g, shield, vgrad(0, -140, 0, -64, new Color(46, 112, 140), new Color(14, 36, 62)), null, 0);
        g.setColor(GOLD);
        g.setStroke(new BasicStroke(4f, CAP, JOIN));
        g.draw(shield);
        drawStarIcon(g, -65, -110, 20, GOLD_LIGHT);
        drawPauldron(g, -48, -163, 30, 21);

        // sword arm
        g.setColor(new Color(84, 86, 112));
        g.setStroke(new BasicStroke(26f, CAP, JOIN));
        g.draw(new Line2D.Double(42, -152, 64, -112));
        Graphics2D s = (Graphics2D) g.create();
        s.translate(64, -112);
        s.rotate(0.22);
        s.setColor(new Color(80, 48, 32));
        s.fill(new RoundRectangle2D.Double(-5, 0, 10, 30, 4, 4));
        s.setColor(GOLD);
        s.fill(new RoundRectangle2D.Double(-25, -10, 50, 11, 5, 5));
        s.fill(new Ellipse2D.Double(-8, 26, 16, 14));
        Path2D blade = new Path2D.Double();
        blade.moveTo(-8, -9); blade.lineTo(-8, -126); blade.lineTo(0, -152); blade.lineTo(8, -126); blade.lineTo(8, -9); blade.closePath();
        s.setPaint(vgrad(0, -152, 0, -9, new Color(245, 248, 255), new Color(126, 140, 166)));
        s.fill(blade);
        s.setColor(new Color(54, 62, 84));
        s.setStroke(new BasicStroke(2f));
        s.draw(blade);
        s.setColor(new Color(255, 255, 255, 160));
        s.setStroke(new BasicStroke(2f));
        s.draw(new Line2D.Double(-2, -120, -2, -18));
        s.dispose();
        drawPauldron(g, 48, -163, 30, 21);
        g.setColor(new Color(62, 66, 90));
        g.fill(new Ellipse2D.Double(55, -122, 20, 20));

        // neck and horns
        g.setColor(new Color(44, 44, 60));
        g.fill(new RoundRectangle2D.Double(-11, -186, 22, 20, 6, 6));
        g.setColor(new Color(232, 220, 196));
        g.setStroke(new BasicStroke(9f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-24, -220, -52, -224, -42, -250));
        g.draw(new QuadCurve2D.Double(24, -220, 52, -224, 42, -250));
        // plume
        Path2D plume = new Path2D.Double();
        plume.moveTo(-4, -224); plume.curveTo(10, -254, 36, -246, 32, -218); plume.curveTo(22, -230, 10, -228, 4, -216); plume.closePath();
        g.setPaint(vgrad(0, -250, 0, -218, new Color(255, 122, 92), new Color(170, 40, 50)));
        g.fill(plume);
        // helmet
        g.setPaint(vgrad(0, -232, 0, -170, new Color(202, 208, 226), new Color(76, 80, 104)));
        g.fill(new RoundRectangle2D.Double(-28, -230, 56, 58, 26, 26));
        g.setColor(new Color(30, 32, 46));
        g.fill(new RoundRectangle2D.Double(-21, -205, 42, 9, 5, 5));
        g.setColor(new Color(22, 24, 36));
        g.fill(new RoundRectangle2D.Double(-4, -180, 8, 18, 3, 3));
        glow(g, -10, -200, 18, new Color(255, 170, 96), 0.85);
        glow(g, 10, -200, 18, new Color(255, 170, 96), 0.85);
        g.setColor(new Color(255, 218, 144));
        g.fill(new Ellipse2D.Double(-15, -204, 9, 6));
        g.fill(new Ellipse2D.Double(6, -204, 9, 6));
        g.setColor(alpha(GOLD, 0.9));
        g.setStroke(new BasicStroke(3f, CAP, JOIN));
        g.draw(new Line2D.Double(-25, -187, 25, -187));
    }

    private static void drawMage(Graphics2D g, double t) {
        // long robe
        Path2D robe = new Path2D.Double();
        robe.moveTo(-34, -170);
        robe.curveTo(-46, -130, -64, -72, -82, -20);
        robe.curveTo(-68, -30, -58, -14, -46, -26);
        robe.curveTo(-38, -10, -28, -4, -18, -22);
        robe.curveTo(-8, -4, 2, -6, 10, -24);
        robe.curveTo(20, -8, 32, -4, 42, -24);
        robe.curveTo(54, -10, 64, -14, 74, -24);
        robe.curveTo(62, -76, 48, -128, 34, -170);
        robe.closePath();
        paintPath(g, robe, vgrad(0, -170, 0, -10, new Color(114, 90, 226), new Color(28, 20, 78)), new Color(20, 14, 56), 3.5f);
        Path2D panel = new Path2D.Double();
        panel.moveTo(-16, -162); panel.lineTo(16, -162); panel.curveTo(30, -110, 36, -64, 40, -30);
        panel.curveTo(22, -44, 8, -36, -2, -26); panel.curveTo(-10, -42, -24, -44, -38, -32); panel.curveTo(-30, -78, -24, -118, -16, -162); panel.closePath();
        g.setPaint(vgrad(0, -162, 0, -26, new Color(164, 140, 255, 185), new Color(64, 44, 150, 115)));
        g.fill(panel);
        Path2D hem = new Path2D.Double();
        hem.moveTo(-82, -20); hem.curveTo(-68, -30, -58, -14, -46, -26); hem.curveTo(-38, -10, -28, -4, -18, -22);
        hem.curveTo(-8, -4, 2, -6, 10, -24); hem.curveTo(20, -8, 32, -4, 42, -24); hem.curveTo(54, -10, 64, -14, 74, -24);
        g.setColor(alpha(GOLD, 0.9));
        g.setStroke(new BasicStroke(3.2f, CAP, JOIN));
        g.draw(hem);
        // constellation on the robe
        double[][] stars = {{-52, -68}, {-62, -42}, {52, -60}, {60, -40}, {-32, -92}, {36, -96}, {-8, -52}, {18, -72}};
        for (int i = 0; i < stars.length; i++) {
            double tw = 0.62 + 0.3 * sin(t * 2 + i * 1.4);
            drawStarIcon(g, stars[i][0] + sin(t * 1.5 + i) * 1.5, stars[i][1] + cos(t * 1.3 + i) * 1.5, 5 + (i % 2) * 2, alpha(GOLD_LIGHT, tw));
        }
        // sash
        g.setPaint(vgrad(0, -110, 0, -98, GOLD_LIGHT, GOLD_DARK));
        g.fill(new RoundRectangle2D.Double(-36, -110, 72, 12, 6, 6));

        // left sleeve
        Path2D ls = new Path2D.Double();
        ls.moveTo(-32, -168); ls.curveTo(-62, -158, -82, -132, -82, -94); ls.lineTo(-52, -90); ls.curveTo(-50, -116, -42, -134, -30, -144); ls.closePath();
        paintPath(g, ls, vgrad(-80, -150, -46, -92, new Color(130, 106, 238), new Color(54, 38, 136)), new Color(24, 16, 64), 3f);
        glow(g, -66, -84, 32, new Color(108, 214, 255), 0.72);
        g.setColor(new Color(238, 202, 170));
        g.fill(new Ellipse2D.Double(-75, -91, 19, 18));
        g.setPaint(new RadialGradientPaint(new Point2D.Float(-66f, -84f), 13f, new float[] {0f, 0.6f, 1f},
            new Color[] {new Color(236, 252, 255), new Color(108, 214, 255), new Color(60, 96, 220)}));
        g.fill(new Ellipse2D.Double(-79, -97, 26, 26));

        // neck and head
        g.setColor(new Color(226, 190, 160));
        g.fill(new RoundRectangle2D.Double(-9, -186, 18, 18, 6, 6));
        g.setPaint(new RadialGradientPaint(new Point2D.Float(-6f, -200f), 32f, new float[] {0f, 1f},
            new Color[] {new Color(250, 218, 190), new Color(196, 150, 136)}));
        g.fill(new Ellipse2D.Double(-22, -218, 44, 44));
        glow(g, -8, -200, 12, new Color(108, 230, 255), 0.9);
        glow(g, 8, -200, 12, new Color(108, 230, 255), 0.9);
        g.setColor(new Color(176, 248, 255));
        g.fill(new Ellipse2D.Double(-12, -203, 8, 5));
        g.fill(new Ellipse2D.Double(4, -203, 8, 5));
        // beard
        Path2D beard = new Path2D.Double();
        beard.moveTo(-18, -190); beard.curveTo(-26, -166, -10, -148, 2, -140); beard.curveTo(14, -152, 26, -170, 18, -190);
        beard.curveTo(8, -184, -8, -184, -18, -190); beard.closePath();
        g.setPaint(vgrad(0, -192, 0, -140, new Color(240, 240, 252), new Color(154, 158, 204)));
        g.fill(beard);
        // hat
        g.setPaint(vgrad(0, -216, 0, -200, new Color(110, 86, 226), new Color(44, 28, 112)));
        g.fill(new Ellipse2D.Double(-56, -224, 112, 24));
        g.setColor(alpha(GOLD, 0.5));
        g.setStroke(new BasicStroke(2f));
        g.draw(new Ellipse2D.Double(-56, -224, 112, 24));
        Path2D cone = new Path2D.Double();
        cone.moveTo(-34, -218); cone.curveTo(-18, -244, -2, -274, 22, -292); cone.curveTo(18, -264, 20, -238, 34, -216); cone.closePath();
        paintPath(g, cone, vgrad(0, -292, 0, -216, new Color(176, 152, 255), new Color(74, 52, 176)), new Color(26, 16, 72), 3f);
        g.setColor(GOLD);
        g.setStroke(new BasicStroke(5f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-30, -219, 0, -224, 32, -218));
        drawStarIcon(g, 4, -246, 12, GOLD_LIGHT);
        drawStarIcon(g, 18, -268, 6, alpha(GOLD_LIGHT, 0.8));

        // right sleeve and staff
        Path2D rs = new Path2D.Double();
        rs.moveTo(32, -168); rs.curveTo(56, -158, 74, -134, 74, -106); rs.lineTo(48, -98); rs.curveTo(48, -120, 42, -138, 30, -146); rs.closePath();
        paintPath(g, rs, vgrad(46, -160, 76, -100, new Color(130, 106, 238), new Color(54, 38, 136)), new Color(24, 16, 64), 3f);
        g.setColor(new Color(84, 54, 42));
        g.setStroke(new BasicStroke(8f, CAP, JOIN));
        g.draw(new Line2D.Double(68, -4, 68, -238));
        g.setColor(GOLD);
        g.fill(new RoundRectangle2D.Double(62, -142, 12, 8, 3, 3));
        g.fill(new RoundRectangle2D.Double(62, -90, 12, 8, 3, 3));
        g.setColor(new Color(238, 202, 170));
        g.fill(new Ellipse2D.Double(58, -112, 20, 18));
        glow(g, 68, -248, 50, new Color(108, 214, 255), 0.86);
        g.setPaint(new RadialGradientPaint(new Point2D.Float(64f, -252f), 24f, new float[] {0f, 0.5f, 1f},
            new Color[] {new Color(248, 254, 255), new Color(120, 224, 255), new Color(62, 92, 224)}));
        g.fill(new Ellipse2D.Double(47, -269, 42, 42));
        g.setColor(new Color(255, 255, 255, 150));
        g.fill(new Ellipse2D.Double(54, -262, 12, 8));
        for (int i = 0; i < 3; i++) {
            double a = t * 1.4 + i * 2.1;
            drawStarIcon(g, 68 + cos(a) * 34, -248 + sin(a) * 16, 6, alpha(GOLD_LIGHT, 0.85));
        }
    }

    private static void drawRogue(Graphics2D g, double t) {
        // flowing cape tail
        Path2D cape = new Path2D.Double();
        cape.moveTo(-26, -168); cape.curveTo(-76, -158, -108, -118, -112, -58);
        cape.curveTo(-96, -76, -84, -64, -72, -62); cape.curveTo(-62, -84, -48, -116, -24, -130); cape.closePath();
        paintPath(g, cape, vgrad(-110, -160, -30, -62, new Color(34, 92, 110), new Color(10, 30, 46)), new Color(7, 20, 32), 3f);
        // legs
        g.setPaint(vgrad(0, -70, 0, 0, new Color(40, 70, 92), new Color(16, 26, 44)));
        g.fill(new RoundRectangle2D.Double(-38, -70, 26, 68, 12, 12));
        g.fill(new RoundRectangle2D.Double(12, -70, 26, 68, 12, 12));
        g.setColor(new Color(24, 26, 42));
        g.fill(new RoundRectangle2D.Double(-44, -18, 36, 22, 10, 10));
        g.fill(new RoundRectangle2D.Double(8, -18, 36, 22, 10, 10));
        g.setColor(GOLD);
        g.fill(new RoundRectangle2D.Double(-44, -6, 36, 3.5, 2, 2));
        g.fill(new RoundRectangle2D.Double(8, -6, 36, 3.5, 2, 2));
        g.setColor(new Color(70, 152, 160));
        g.fill(new Ellipse2D.Double(-31, -56, 15, 12));
        g.fill(new Ellipse2D.Double(16, -56, 15, 12));

        // torso
        Path2D torso = new Path2D.Double();
        torso.moveTo(-34, -168); torso.curveTo(-26, -140, -28, -112, -30, -96); torso.lineTo(30, -96);
        torso.curveTo(28, -118, 28, -144, 34, -168); torso.closePath();
        paintPath(g, torso, vgrad(0, -168, 0, -96, new Color(48, 124, 136), new Color(16, 48, 64)), new Color(8, 24, 36), 3f);
        g.setColor(new Color(74, 46, 40));
        g.setStroke(new BasicStroke(9f, CAP, JOIN));
        g.draw(new Line2D.Double(-24, -158, 26, -102));
        g.setColor(GOLD);
        g.fill(new RoundRectangle2D.Double(0, -134, 15, 11, 3, 3));
        g.setColor(new Color(120, 255, 222, 190));
        Path2D gem = new Path2D.Double(); gem.moveTo(-12, -136); gem.lineTo(-5, -128); gem.lineTo(-12, -120); gem.lineTo(-19, -128); gem.closePath(); g.fill(gem);
        // belt and pouch
        g.setColor(new Color(44, 32, 34));
        g.fill(new RoundRectangle2D.Double(-34, -102, 68, 13, 6, 6));
        g.setColor(GOLD);
        g.fill(new RoundRectangle2D.Double(-8, -104, 16, 15, 4, 4));
        g.setColor(new Color(74, 52, 44));
        g.fill(new RoundRectangle2D.Double(20, -98, 18, 24, 7, 7));
        g.setColor(GOLD);
        g.fill(new RoundRectangle2D.Double(20, -92, 18, 4, 2, 2));

        // left arm and dagger
        g.setColor(new Color(18, 54, 70));
        g.setStroke(new BasicStroke(22f, CAP, JOIN));
        g.draw(new Line2D.Double(-32, -154, -60, -116));
        Graphics2D d1 = (Graphics2D) g.create();
        d1.translate(-60, -114);
        d1.rotate(-2.55);
        drawDagger(d1);
        d1.dispose();
        g.setColor(new Color(28, 76, 92));
        g.fill(new Ellipse2D.Double(-70, -124, 19, 19));

        // scarf tail
        Path2D scarf = new Path2D.Double();
        scarf.moveTo(22, -178); scarf.curveTo(62, -176, 100, -160, 114, -130); scarf.curveTo(92, -142, 74, -138, 58, -142);
        scarf.curveTo(46, -152, 34, -162, 22, -166); scarf.closePath();
        paintPath(g, scarf, vgrad(60, -176, 112, -134, new Color(255, 128, 104), new Color(178, 50, 70)), new Color(110, 26, 48), 2.5f);

        // hood back and face
        Path2D hood = new Path2D.Double();
        hood.moveTo(-38, -160); hood.curveTo(-52, -196, -28, -246, 2, -248); hood.curveTo(30, -244, 46, -196, 38, -160);
        hood.curveTo(26, -174, -22, -174, -38, -160); hood.closePath();
        paintPath(g, hood, vgrad(0, -248, 0, -160, new Color(42, 98, 116), new Color(12, 32, 50)), new Color(7, 20, 32), 3.5f);
        g.setPaint(new RadialGradientPaint(new Point2D.Float(-4f, -198f), 30f, new float[] {0f, 1f},
            new Color[] {new Color(246, 214, 188), new Color(188, 140, 132)}));
        g.fill(new Ellipse2D.Double(-20, -218, 40, 42));
        Path2D mask = new Path2D.Double();
        mask.moveTo(-20, -196); mask.lineTo(20, -196); mask.curveTo(16, -176, 6, -174, 0, -180); mask.curveTo(-6, -174, -16, -176, -20, -196); mask.closePath();
        g.setColor(new Color(24, 42, 58));
        g.fill(mask);
        glow(g, -8, -200, 13, new Color(80, 255, 200), 0.9);
        glow(g, 8, -200, 13, new Color(80, 255, 200), 0.9);
        g.setColor(new Color(196, 255, 234));
        g.fill(new Ellipse2D.Double(-12, -204, 8, 5));
        g.fill(new Ellipse2D.Double(4, -204, 8, 5));
        g.setColor(new Color(60, 134, 146));
        g.setStroke(new BasicStroke(6f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-28, -208, 0, -238, 28, -208));

        // right arm with raised dagger
        g.setColor(new Color(26, 70, 88));
        g.setStroke(new BasicStroke(22f, CAP, JOIN));
        g.draw(new Line2D.Double(32, -154, 60, -128));
        Graphics2D d2 = (Graphics2D) g.create();
        d2.translate(60, -128);
        d2.rotate(0.75);
        drawDagger(d2);
        d2.dispose();
        g.setColor(new Color(32, 86, 102));
        g.fill(new Ellipse2D.Double(52, -138, 19, 19));

        // scarf knot
        Path2D knot = new Path2D.Double();
        knot.moveTo(-26, -176); knot.curveTo(-6, -168, 10, -170, 26, -178); knot.curveTo(10, -160, -10, -158, -28, -166); knot.closePath();
        g.setPaint(vgrad(0, -178, 0, -160, new Color(255, 128, 104), new Color(178, 50, 70)));
        g.fill(knot);
    }

    private static void drawDagger(Graphics2D g) {
        g.setColor(new Color(78, 50, 42));
        g.fill(new RoundRectangle2D.Double(-4, 0, 8, 24, 3, 3));
        g.setColor(GOLD);
        g.fill(new RoundRectangle2D.Double(-14, -5, 28, 8, 4, 4));
        g.fill(new Ellipse2D.Double(-6, 22, 12, 10));
        Path2D blade = new Path2D.Double();
        blade.moveTo(-6, -5); blade.quadTo(-10, -34, -2, -62); blade.lineTo(8, -36); blade.quadTo(8, -18, 6, -5); blade.closePath();
        g.setPaint(vgrad(-8, -60, 8, -5, new Color(246, 250, 255), new Color(120, 142, 172)));
        g.fill(blade);
        g.setColor(new Color(50, 62, 86));
        g.setStroke(new BasicStroke(1.8f, CAP, JOIN));
        g.draw(blade);
        g.setColor(new Color(90, 255, 210, 190));
        g.setStroke(new BasicStroke(2f, CAP, JOIN));
        g.draw(new Line2D.Double(0, -12, 0, -40));
    }

    // ------------------------------------------------------------------ enemies

    static void drawEnemy(Graphics2D g, Enemy e, double cx, double feetY, double scale, double t, double dx, double alpha, double scaleMul) {
        if (alpha <= 0.01 || scaleMul <= 0.01) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) clamp(alpha, 0, 1)));
        g2.translate(cx + dx, feetY);
        g2.scale(scale * scaleMul, scale * scaleMul);
        boolean floaty = e.arch == Enemy.ARCH_SORCERER || e.arch == Enemy.ARCH_WRAITH || e.arch == Enemy.ARCH_BOSS;
        double sh = floaty ? 0.82 : 1.0;
        g2.setColor(new Color(0, 0, 0, e.boss ? 105 : 82));
        g2.fill(new Ellipse2D.Double(-72 * sh, 0, 144 * sh, 22 * sh));
        if (floaty) {
            g2.translate(0, e.boss ? sin(t * 1.3) * 5 : sin(t * 1.8 + e.arch) * 8);
        }
        if (e.arch == Enemy.ARCH_BOSS) {
            glow(g2, 0, -210, 250, e.glow, 0.25);
        }
        switch (e.arch) {
            case Enemy.ARCH_SKULL:
                drawSkull(g2, e, t);
                break;
            case Enemy.ARCH_SORCERER:
                drawSorcerer(g2, e, t);
                break;
            case Enemy.ARCH_GOBLIN:
                drawGoblin(g2, e, t);
                break;
            case Enemy.ARCH_BEAST:
                drawBeast(g2, e, t);
                break;
            case Enemy.ARCH_WRAITH:
                drawWraith(g2, e, t);
                break;
            case Enemy.ARCH_GOLEM:
                drawGolem(g2, e, t);
                break;
            case Enemy.ARCH_BOSS:
                drawBoss(g2, e, t);
                break;
            default:
                break;
        }
        g2.dispose();
    }

    private static void glowEye(Graphics2D g, double x, double y, double size, Color glow, double strength) {
        glow(g, x, y, size * 3.4, glow, 0.85 * strength);
        g.setColor(mix(glow, Color.WHITE, 0.58));
        g.fill(new Ellipse2D.Double(x - size / 2, y - size * 0.36, size, size * 0.72));
    }

    private static void drawSkull(Graphics2D g, Enemy e, double t) {
        Color a = e.a;
        Color b = e.b;
        Color gl = e.glow;
        // tattered cape
        Path2D cape = new Path2D.Double();
        cape.moveTo(-34, -196); cape.curveTo(-86, -176, -98, -90, -86, -20); cape.lineTo(-66, -42); cape.lineTo(-48, -18);
        cape.lineTo(-26, -36); cape.lineTo(0, -14); cape.lineTo(24, -36); cape.lineTo(48, -18); cape.lineTo(66, -42);
        cape.lineTo(86, -20); cape.curveTo(98, -96, 80, -172, 34, -196); cape.closePath();
        paintPath(g, cape, vgrad(0, -196, 0, -14, alpha(mix(a, new Color(20, 16, 40), 0.55), 0.96), new Color(10, 9, 22)), alpha(gl, 0.25), 2.5f);
        // legs
        g.setPaint(vgrad(0, -86, 0, 0, mix(a, new Color(30, 28, 46), 0.6), new Color(18, 16, 30)));
        g.fill(new RoundRectangle2D.Double(-34, -84, 26, 82, 12, 12));
        g.fill(new RoundRectangle2D.Double(10, -84, 26, 82, 12, 12));
        g.setColor(mix(a, new Color(20, 18, 36), 0.75));
        g.fill(new RoundRectangle2D.Double(-40, -14, 34, 16, 8, 8));
        g.fill(new RoundRectangle2D.Double(8, -14, 34, 16, 8, 8));
        g.setColor(alpha(a, 0.55));
        g.setStroke(new BasicStroke(3f, CAP, JOIN));
        g.draw(new Line2D.Double(-21, -64, -21, -22));
        g.draw(new Line2D.Double(23, -64, 23, -22));

        // armor torso
        Path2D torso = new Path2D.Double();
        torso.moveTo(-44, -190); torso.curveTo(-52, -160, -42, -116, -34, -92); torso.lineTo(34, -92);
        torso.curveTo(42, -116, 52, -160, 44, -190); torso.closePath();
        paintPath(g, torso, vgrad(0, -190, 0, -92, mix(a, new Color(30, 30, 50), 0.5), new Color(16, 16, 32)), new Color(8, 8, 18), 3.5f);
        g.setColor(alpha(mix(a, Color.WHITE, 0.25), 0.8));
        g.setStroke(new BasicStroke(3.2f, CAP, JOIN));
        for (int i = 0; i < 4; i++) {
            double y = -134 - i * 13;
            g.draw(new QuadCurve2D.Double(-22, y, 0, y + 10, 22, y));
        }
        g.setColor(alpha(gl, 0.88));
        g.fill(new Ellipse2D.Double(-5, -126, 10, 10));
        glow(g, 0, -121, 22, gl, 0.6);

        // pauldrons
        g.setPaint(vgrad(0, -205, 0, -165, mix(a, new Color(40, 40, 64), 0.35), new Color(24, 24, 42)));
        g.fill(new Ellipse2D.Double(-80, -204, 50, 38));
        g.fill(new Ellipse2D.Double(30, -204, 50, 38));
        g.setColor(b);
        g.setStroke(new BasicStroke(3f, CAP, JOIN));
        g.draw(new Arc2D.Double(-80, -204, 50, 38, 10, 160, Arc2D.OPEN));
        g.draw(new Arc2D.Double(30, -204, 50, 38, 10, 160, Arc2D.OPEN));

        // left arm and gripping claws
        g.setColor(mix(a, new Color(30, 30, 50), 0.55));
        g.setStroke(new BasicStroke(22f, CAP, JOIN));
        g.draw(new Line2D.Double(-56, -176, -82, -128));
        g.fill(new Ellipse2D.Double(-96, -138, 28, 26));
        g.setColor(mix(a, Color.WHITE, 0.4));
        g.setStroke(new BasicStroke(5f, CAP, JOIN));
        for (int i = 0; i < 3; i++) {
            g.draw(new Line2D.Double(-92 + i * 8, -118, -96 + i * 9, -100 + i * 3));
        }

        // sword arm
        g.setColor(mix(a, new Color(30, 30, 50), 0.45));
        g.setStroke(new BasicStroke(22f, CAP, JOIN));
        g.draw(new Line2D.Double(56, -176, 82, -122));
        Graphics2D s = (Graphics2D) g.create();
        s.translate(82, -122);
        s.rotate(0.42);
        Path2D blade = new Path2D.Double();
        blade.moveTo(-9, 0); blade.lineTo(-11, -86); blade.lineTo(-22, -110); blade.lineTo(-6, -102); blade.lineTo(0, -154);
        blade.lineTo(8, -102); blade.lineTo(22, -114); blade.lineTo(10, -84); blade.lineTo(9, 0); blade.closePath();
        s.setPaint(vgrad(-14, -154, 14, 0, mix(a, Color.WHITE, 0.35), mix(a, new Color(30, 30, 52), 0.55)));
        s.fill(blade);
        s.setColor(alpha(b, 0.9));
        s.setStroke(new BasicStroke(3f, CAP, JOIN));
        s.draw(new Line2D.Double(0, -148, 0, -8));
        s.setColor(new Color(56, 36, 34));
        s.fill(new RoundRectangle2D.Double(-18, -4, 36, 12, 5, 5));
        s.dispose();
        g.setColor(new Color(52, 44, 58));
        g.fill(new Ellipse2D.Double(68, -132, 28, 26));

        // horns
        for (int side = -1; side <= 1; side += 2) {
            Path2D horn = new Path2D.Double();
            horn.moveTo(side * 20, -232);
            horn.curveTo(side * 58, -236, side * 70, -262, side * 56, -282);
            horn.curveTo(side * 60, -260, side * 44, -246, side * 20, -248);
            horn.closePath();
            g.setPaint(vgrad(0, -282, 0, -232, b, mix(b, new Color(40, 30, 40), 0.5)));
            g.fill(horn);
            g.setColor(new Color(20, 16, 28, 160));
            g.setStroke(new BasicStroke(2.2f, CAP, JOIN));
            g.draw(horn);
        }

        // skull
        g.setColor(mix(a, Color.WHITE, 0.55));
        g.fill(new RoundRectangle2D.Double(-21, -182, 42, 24, 9, 9));
        g.setColor(new Color(30, 24, 38, 190));
        g.setStroke(new BasicStroke(2.5f));
        for (int i = -1; i <= 1; i++) {
            g.draw(new Line2D.Double(i * 11, -180, i * 11, -160));
        }
        g.setPaint(vgrad(0, -250, 0, -180, mix(a, Color.WHITE, 0.52), mix(a, new Color(44, 40, 58), 0.35)));
        g.fill(new Ellipse2D.Double(-35, -250, 70, 72));
        g.setColor(new Color(24, 18, 34));
        g.fill(new Ellipse2D.Double(-27, -219, 23, 27));
        g.fill(new Ellipse2D.Double(4, -219, 23, 27));
        glowEye(g, -15, -205, 10, gl, 1.0);
        glowEye(g, 15, -205, 10, gl, 1.0);
        Path2D nose = new Path2D.Double();
        nose.moveTo(0, -194); nose.lineTo(6, -183); nose.lineTo(-6, -183); nose.closePath();
        g.setColor(new Color(24, 18, 34));
        g.fill(nose);
        g.setColor(new Color(54, 44, 66, 190));
        g.setStroke(new BasicStroke(2f, CAP, JOIN));
        g.draw(new Line2D.Double(-26, -238, -18, -228));
        g.draw(new Line2D.Double(-18, -228, -22, -218));
        // helmet cap
        Path2D cap = new Path2D.Double();
        cap.moveTo(-38, -232); cap.curveTo(-30, -266, 30, -266, 38, -232); cap.curveTo(18, -242, -18, -242, -38, -232); cap.closePath();
        g.setPaint(vgrad(0, -264, 0, -230, mix(a, new Color(36, 36, 60), 0.3), new Color(28, 28, 48)));
        g.fill(cap);
        g.setColor(b);
        g.setStroke(new BasicStroke(4f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-36, -233, 0, -246, 36, -233));
    }

    private static void drawSorcerer(Graphics2D g, Enemy e, double t) {
        Color a = e.a;
        Color b = e.b;
        Color gl = e.glow;
        // smoke wisps below the hovering robe
        g.setStroke(new BasicStroke(10f, CAP, JOIN));
        for (int i = 0; i < 3; i++) {
            double ox = (i - 1) * 30;
            g.setColor(alpha(mix(a, new Color(10, 8, 24), 0.5), 0.5));
            Path2D w = new Path2D.Double();
            w.moveTo(ox, -22);
            w.curveTo(ox + sin(t * 2 + i) * 18, -12, ox - 16, -8, ox + sin(t * 2 + i + 1) * 14, 4);
            g.draw(w);
        }
        // robe
        Path2D robe = new Path2D.Double();
        robe.moveTo(-32, -176); robe.curveTo(-54, -140, -70, -84, -78, -30); robe.lineTo(-58, -46); robe.lineTo(-40, -22);
        robe.lineTo(-20, -44); robe.lineTo(0, -18); robe.lineTo(22, -46); robe.lineTo(42, -22); robe.lineTo(60, -46);
        robe.lineTo(80, -28); robe.curveTo(68, -88, 52, -142, 32, -176); robe.closePath();
        paintPath(g, robe, vgrad(0, -180, 0, -18, a, mix(a, new Color(6, 6, 16), 0.78)), alpha(b, 0.55), 3.5f);
        g.setColor(alpha(b, 0.4));
        g.setStroke(new BasicStroke(2.2f, CAP, JOIN));
        g.draw(new Line2D.Double(-12, -160, -30, -36));
        g.draw(new Line2D.Double(12, -160, 30, -36));
        glow(g, 0, -124, 48, gl, 0.55);
        g.setColor(alpha(gl, 0.9));
        g.setStroke(new BasicStroke(3f));
        g.draw(new Ellipse2D.Double(-15, -141, 30, 30));
        drawStarIcon(g, 0, -126, 9, mix(gl, Color.WHITE, 0.5));
        // left sleeve
        Path2D ls = new Path2D.Double();
        ls.moveTo(-30, -170); ls.curveTo(-62, -158, -82, -130, -84, -96); ls.lineTo(-56, -90); ls.curveTo(-54, -114, -42, -134, -28, -146); ls.closePath();
        paintPath(g, ls, vgrad(-30, -170, -84, -90, mix(a, b, 0.35), alpha(mix(a, new Color(8, 8, 20), 0.5), 0.95)), alpha(b, 0.5), 3f);
        // right raised sleeve
        Path2D rs = new Path2D.Double();
        rs.moveTo(30, -170); rs.curveTo(64, -162, 90, -146, 92, -112); rs.lineTo(62, -104); rs.curveTo(58, -126, 44, -140, 28, -146); rs.closePath();
        paintPath(g, rs, vgrad(30, -170, 92, -104, b, alpha(mix(a, new Color(8, 8, 20), 0.5), 0.95)), alpha(b, 0.5), 3f);
        // hands
        glow(g, -74, -86, 26, gl, 0.7);
        glow(g, 80, -98, 26, gl, 0.7);
        g.setColor(mix(a, Color.WHITE, 0.45));
        g.fill(new Ellipse2D.Double(-86, -96, 22, 18));
        g.fill(new Ellipse2D.Double(68, -108, 22, 18));
        g.setColor(alpha(gl, 0.85));
        g.setStroke(new BasicStroke(2.5f, CAP, JOIN));
        g.draw(new Line2D.Double(-86, -90, -98, -84));
        g.draw(new Line2D.Double(-86, -84, -96, -76));
        g.draw(new Line2D.Double(88, -102, 100, -96));
        g.draw(new Line2D.Double(88, -96, 98, -88));
        // staff with crescent
        g.setColor(new Color(48, 36, 60));
        g.setStroke(new BasicStroke(8f, CAP, JOIN));
        g.draw(new Line2D.Double(80, -8, 80, -214));
        g.setColor(b);
        g.setStroke(new BasicStroke(7f, CAP, JOIN));
        g.draw(new Arc2D.Double(54, -268, 52, 56, 40, 280, Arc2D.OPEN));
        glow(g, 80, -236, 44, gl, 0.85);
        g.setPaint(new RadialGradientPaint(new Point2D.Float(80f, -236f), 21f, new float[] {0f, 0.55f, 1f},
            new Color[] {mix(gl, Color.WHITE, 0.65), gl, alpha(gl, 0.15)}));
        g.fill(new Ellipse2D.Double(59, -257, 42, 42));
        // hood
        Path2D hood = new Path2D.Double();
        hood.moveTo(-38, -178); hood.curveTo(-48, -214, -20, -254, 2, -264); hood.curveTo(26, -250, 48, -214, 38, -178);
        hood.curveTo(24, -192, -22, -192, -38, -178); hood.closePath();
        paintPath(g, hood, vgrad(0, -264, 0, -178, mix(a, b, 0.25), mix(a, new Color(6, 6, 16), 0.65)), alpha(b, 0.5), 3.5f);
        g.setColor(new Color(6, 5, 16, 245));
        g.fill(new Ellipse2D.Double(-21, -228, 42, 48));
        glowEye(g, -8, -207, 10, gl, 1.0);
        glowEye(g, 8, -207, 10, gl, 1.0);
        g.setColor(alpha(b, 0.8));
        g.setStroke(new BasicStroke(4f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-24, -210, -18, -242, 2, -252));
        g.draw(new QuadCurve2D.Double(2, -252, 22, -242, 24, -208));
        // floating runes
        for (int i = 0; i < 3; i++) {
            double ang = t * 0.9 + i * 2.1;
            drawStarIcon(g, 30 + 26 * cos(ang), -78 + 10 * sin(ang * 1.3 + i), 5, alpha(gl, 0.55 + 0.3 * sin(t * 2 + i)));
        }
    }

    private static void drawGoblin(Graphics2D g, Enemy e, double t) {
        Color a = e.a;
        Color b = e.b;
        Color gl = e.glow;
        // whipping tail
        Path2D tail = new Path2D.Double();
        tail.moveTo(30, -50);
        tail.curveTo(84, -55 + sin(t * 3) * 8, 90, -26, 70, -14);
        g.setStroke(new BasicStroke(11f, CAP, JOIN));
        g.setColor(mix(a, new Color(10, 10, 26), 0.45));
        g.draw(tail);
        // legs
        g.setColor(mix(a, new Color(14, 14, 32), 0.55));
        g.fill(new RoundRectangle2D.Double(-36, -34, 26, 34, 11, 11));
        g.fill(new RoundRectangle2D.Double(10, -34, 26, 34, 11, 11));
        g.setColor(b);
        g.fill(new RoundRectangle2D.Double(-42, -10, 34, 12, 6, 6));
        g.fill(new RoundRectangle2D.Double(8, -10, 34, 12, 6, 6));
        // body
        Path2D body = new Path2D.Double();
        body.moveTo(-34, -122); body.curveTo(-64, -100, -62, -44, -38, -24); body.curveTo(-10, -8, 22, -8, 44, -26);
        body.curveTo(64, -48, 62, -100, 34, -122); body.closePath();
        paintPath(g, body, vgrad(0, -122, 0, -10, a, mix(a, new Color(10, 10, 30), 0.62)), new Color(8, 8, 20), 3.5f);
        g.setPaint(vgrad(0, -96, 0, -26, alpha(mix(b, Color.WHITE, 0.25), 0.75), alpha(b, 0.35)));
        g.fill(new Ellipse2D.Double(-28, -98, 56, 62));
        // belt
        g.setColor(new Color(38, 28, 38));
        g.fill(new RoundRectangle2D.Double(-46, -56, 92, 12, 6, 6));
        g.setColor(GOLD);
        g.fill(new RoundRectangle2D.Double(-9, -59, 18, 18, 5, 5));
        // arms
        g.setColor(mix(a, new Color(12, 12, 34), 0.35));
        g.setStroke(new BasicStroke(20f, CAP, JOIN));
        g.draw(new Line2D.Double(-38, -108, -70, -84));
        g.draw(new Line2D.Double(38, -108, 70, -126));
        Graphics2D d = (Graphics2D) g.create();
        d.translate(-70, -84);
        d.rotate(-1.25);
        drawDagger(d);
        d.dispose();
        // crackling orb
        glow(g, 78, -138, 44, gl, 0.85);
        g.setColor(mix(gl, Color.WHITE, 0.55));
        g.setStroke(new BasicStroke(5f, CAP, JOIN));
        Path2D bolt = new Path2D.Double();
        bolt.moveTo(72, -160); bolt.lineTo(86, -144); bolt.lineTo(76, -142); bolt.lineTo(88, -124);
        g.draw(bolt);
        // ears
        Path2D le = new Path2D.Double(); le.moveTo(-30, -174); le.lineTo(-98, -194); le.lineTo(-44, -148); le.closePath();
        paintPath(g, le, vgrad(-98, -194, -30, -148, a, mix(a, new Color(10, 10, 26), 0.5)), new Color(8, 8, 20), 3f);
        Path2D re = new Path2D.Double(); re.moveTo(30, -174); re.lineTo(98, -192); re.lineTo(44, -146); re.closePath();
        paintPath(g, re, vgrad(98, -192, 30, -146, a, mix(a, new Color(10, 10, 26), 0.5)), new Color(8, 8, 20), 3f);
        g.setColor(alpha(b, 0.55));
        g.setStroke(new BasicStroke(3f, CAP, JOIN));
        g.draw(new Line2D.Double(-44, -176, -84, -186));
        g.draw(new Line2D.Double(44, -176, 84, -184));
        // head
        g.setPaint(vgrad(0, -206, 0, -130, mix(a, Color.WHITE, 0.14), mix(a, new Color(10, 10, 30), 0.35)));
        g.fill(new Ellipse2D.Double(-40, -206, 80, 78));
        g.setColor(b);
        Path2D h1 = new Path2D.Double(); h1.moveTo(-22, -198); h1.lineTo(-36, -230); h1.lineTo(-6, -204); h1.closePath(); g.fill(h1);
        Path2D h2 = new Path2D.Double(); h2.moveTo(10, -204); h2.lineTo(28, -230); h2.lineTo(30, -196); h2.closePath(); g.fill(h2);
        // eyes
        glow(g, -15, -172, 28, gl, 0.8);
        glow(g, 15, -172, 28, gl, 0.8);
        g.setColor(new Color(255, 244, 190));
        g.fill(new Ellipse2D.Double(-25, -180, 20, 15));
        g.fill(new Ellipse2D.Double(5, -180, 20, 15));
        g.setColor(new Color(16, 12, 26));
        g.fill(new Ellipse2D.Double(-15, -176, 5, 11));
        g.fill(new Ellipse2D.Double(15, -176, 5, 11));
        g.setColor(new Color(10, 10, 24));
        g.setStroke(new BasicStroke(4.5f, CAP, JOIN));
        g.draw(new Line2D.Double(-27, -186, -6, -178));
        g.draw(new Line2D.Double(27, -186, 6, -178));
        // mouth and fangs
        g.setColor(new Color(14, 10, 26));
        g.setStroke(new BasicStroke(4f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-22, -150, 0, -138, 22, -150));
        g.setColor(new Color(250, 244, 220));
        Path2D t1 = new Path2D.Double(); t1.moveTo(-14, -150); t1.lineTo(-10, -139); t1.lineTo(-6, -147); t1.closePath(); g.fill(t1);
        Path2D t2 = new Path2D.Double(); t2.moveTo(8, -147); t2.lineTo(12, -139); t2.lineTo(16, -150); t2.closePath(); g.fill(t2);
    }

    private static void drawBeast(Graphics2D g, Enemy e, double t) {
        Color a = e.a;
        Color b = e.b;
        Color gl = e.glow;
        // coiled base
        g.setColor(alpha(mix(a, new Color(8, 8, 22), 0.55), 1));
        g.fill(new Ellipse2D.Double(-86, -46, 172, 46));
        g.setColor(new Color(0, 0, 0, 40));
        g.fill(new Ellipse2D.Double(-70, -30, 140, 18));
        g.setPaint(vgrad(-80, -82, 80, -36, a, mix(a, new Color(10, 10, 26), 0.5)));
        g.fill(new Ellipse2D.Double(-76, -84, 152, 52));
        g.setColor(alpha(gl, 0.35));
        g.setStroke(new BasicStroke(2.5f));
        g.draw(new Arc2D.Double(-76, -84, 152, 52, 20, 140, Arc2D.OPEN));
        g.setPaint(vgrad(-64, -112, 64, -70, b, a));
        g.fill(new Ellipse2D.Double(-60, -114, 120, 48));
        g.setColor(alpha(mix(b, Color.WHITE, 0.35), 0.5));
        g.setStroke(new BasicStroke(3f, CAP, JOIN));
        for (int i = 0; i < 5; i++) {
            double x = -44 + i * 22;
            g.draw(new QuadCurve2D.Double(x, -104, x + 6, -94, x, -86));
        }
        // rising neck
        Path2D neck = new Path2D.Double();
        neck.moveTo(8, -98);
        neck.curveTo(56, -128, 54, -168, 8, -196);
        g.setColor(mix(a, new Color(8, 8, 22), 0.6));
        g.setStroke(new BasicStroke(48f, CAP, JOIN));
        g.draw(neck);
        g.setPaint(vgrad(-30, -196, 60, -100, b, a));
        g.setStroke(new BasicStroke(40f, CAP, JOIN));
        g.draw(neck);
        g.setColor(alpha(gl, 0.45));
        for (int i = 0; i < 4; i++) {
            double yy = -112 - i * 22;
            g.fill(new Ellipse2D.Double(30 + sin(i) * 8 - 5, yy - 5, 10, 10));
        }
        // cobra hood
        Path2D hood = new Path2D.Double();
        hood.moveTo(-46, -208); hood.curveTo(-70, -236, -46, -262, 0, -252); hood.curveTo(46, -262, 70, -236, 46, -208);
        hood.curveTo(28, -222, -28, -222, -46, -208); hood.closePath();
        paintPath(g, hood, vgrad(0, -260, 0, -204, b, mix(a, new Color(10, 10, 26), 0.35)), alpha(gl, 0.55), 3f);
        g.setColor(alpha(gl, 0.55));
        g.setStroke(new BasicStroke(3f, CAP, JOIN));
        g.draw(new Arc2D.Double(-34, -250, 68, 40, 30, 120, Arc2D.OPEN));
        // horns
        g.setColor(mix(b, Color.WHITE, 0.3));
        Path2D h1 = new Path2D.Double(); h1.moveTo(-18, -244); h1.lineTo(-34, -280); h1.lineTo(-6, -250); h1.closePath(); g.fill(h1);
        Path2D h2 = new Path2D.Double(); h2.moveTo(8, -250); h2.lineTo(30, -280); h2.lineTo(24, -242); h2.closePath(); g.fill(h2);
        // head, snout pointing at the hero
        Path2D head = new Path2D.Double();
        head.moveTo(30, -206); head.curveTo(26, -238, -22, -238, -54, -210); head.curveTo(-40, -190, -8, -182, 22, -188); head.closePath();
        paintPath(g, head, vgrad(0, -238, 0, -184, a, mix(a, new Color(10, 10, 26), 0.4)), new Color(8, 8, 22), 3.5f);
        Path2D jaw = new Path2D.Double();
        jaw.moveTo(-44, -202); jaw.curveTo(-28, -180, 0, -174, 24, -186); jaw.closePath();
        g.setColor(mix(a, new Color(14, 12, 28), 0.45));
        g.fill(jaw);
        g.setColor(new Color(24, 8, 24));
        Path2D mouth = new Path2D.Double();
        mouth.moveTo(-48, -204); mouth.curveTo(-30, -196, -8, -190, 14, -192); mouth.curveTo(-6, -184, -32, -186, -46, -196); mouth.closePath();
        g.fill(mouth);
        // fangs
        g.setColor(new Color(250, 244, 228));
        Path2D f1 = new Path2D.Double(); f1.moveTo(-38, -200); f1.lineTo(-34, -182); f1.lineTo(-28, -197); f1.closePath(); g.fill(f1);
        Path2D f2 = new Path2D.Double(); f2.moveTo(-20, -197); f2.lineTo(-16, -186); f2.lineTo(-11, -195); f2.closePath(); g.fill(f2);
        // forked tongue
        g.setColor(new Color(255, 90, 110));
        g.setStroke(new BasicStroke(4f, CAP, JOIN));
        Path2D tongue = new Path2D.Double();
        tongue.moveTo(-42, -194);
        tongue.curveTo(-62, -188 + sin(t * 6) * 4, -66, -202, -82, -196);
        g.draw(tongue);
        // eye
        glow(g, -6, -216, 26, gl, 0.9);
        g.setColor(mix(gl, Color.WHITE, 0.45));
        g.fill(new Ellipse2D.Double(-15, -222, 18, 11));
        g.setColor(new Color(12, 10, 24));
        g.fill(new Ellipse2D.Double(-9, -222, 4, 11));
        g.setColor(alpha(mix(a, new Color(8, 8, 22), 0.5), 0.9));
        g.setStroke(new BasicStroke(4f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-24, -226, 0, -238, 24, -228));
    }

    private static void drawWraith(Graphics2D g, Enemy e, double t) {
        Color a = e.a;
        Color b = e.b;
        Color gl = e.glow;
        // smoky tendrils below the robe
        g.setStroke(new BasicStroke(12f, CAP, JOIN));
        for (int i = 0; i < 4; i++) {
            double x = -42 + i * 28;
            g.setColor(alpha(mix(a, new Color(8, 8, 22), 0.45), 0.5));
            Path2D tp = new Path2D.Double();
            tp.moveTo(x, -70);
            tp.curveTo(x + sin(t * 2.2 + i) * 24, -44, x - sin(t * 1.7 + i) * 18, -22, x + sin(t * 2.6 + i) * 20, -2);
            g.draw(tp);
        }
        // tattered floating cloak
        Path2D body = new Path2D.Double();
        body.moveTo(0, -260); body.curveTo(-34, -260, -52, -226, -48, -196); body.curveTo(-74, -172, -92, -136, -100, -104);
        body.lineTo(-84, -112); body.curveTo(-84, -84, -74, -66, -62, -52); body.lineTo(-54, -76); body.lineTo(-40, -40);
        body.lineTo(-28, -72); body.lineTo(-12, -24); body.lineTo(0, -66); body.lineTo(14, -22); body.lineTo(28, -72);
        body.lineTo(42, -40); body.lineTo(54, -78); body.lineTo(64, -52); body.curveTo(78, -68, 86, -88, 86, -114);
        body.lineTo(100, -104); body.curveTo(92, -142, 72, -176, 48, -196); body.curveTo(52, -228, 34, -260, 0, -260); body.closePath();
        g.setColor(alpha(gl, 0.22));
        g.setStroke(new BasicStroke(10f, CAP, JOIN));
        g.draw(body);
        paintPath(g, body, vgrad(0, -260, 0, -22, mix(a, b, 0.22), mix(a, new Color(6, 6, 18), 0.72)), alpha(gl, 0.6), 3f);
        g.setColor(alpha(mix(a, Color.WHITE, 0.2), 0.25));
        g.setStroke(new BasicStroke(2.2f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-20, -190, -48, -120, -30, -70));
        g.draw(new QuadCurve2D.Double(20, -190, 48, -120, 30, -70));
        // burning core behind the chains
        glow(g, 0, -136, 62, gl, 0.65);
        g.setColor(new Color(8, 8, 20, 235));
        g.fill(new Ellipse2D.Double(-19, -155, 38, 38));
        g.setColor(alpha(gl, 0.9));
        g.setStroke(new BasicStroke(3f, CAP, JOIN));
        g.draw(new Ellipse2D.Double(-19, -155, 38, 38));
        drawStarIcon(g, 0, -136, 10, mix(gl, Color.WHITE, 0.5));
        g.setColor(alpha(new Color(190, 196, 216), 0.55));
        g.setStroke(new BasicStroke(3f, CAP, JOIN));
        for (int i = 0; i < 4; i++) {
            double x = -30 + i * 20;
            g.draw(new Ellipse2D.Double(x, -182 + (i % 2) * 5, 10, 13));
        }
        // arms with claws
        g.setColor(mix(a, new Color(40, 40, 70), 0.3));
        g.setStroke(new BasicStroke(16f, CAP, JOIN));
        g.draw(new Line2D.Double(-66, -160, -98, -124));
        g.draw(new Line2D.Double(66, -160, 96, -126));
        g.setColor(mix(a, Color.WHITE, 0.35));
        g.setStroke(new BasicStroke(5f, CAP, JOIN));
        for (int i = 0; i < 3; i++) {
            g.draw(new Line2D.Double(-96, -126 - i * 2, -114, -118 + i * 8));
            g.draw(new Line2D.Double(96, -128 - i * 2, 114, -120 + i * 8));
        }
        // hood opening and eyes
        g.setColor(new Color(5, 5, 14, 250));
        g.fill(new Ellipse2D.Double(-24, -226, 48, 56));
        glowEye(g, -9, -200, 11, gl, 1.1);
        glowEye(g, 9, -200, 11, gl, 1.1);
        g.setColor(alpha(gl, 0.75));
        g.setStroke(new BasicStroke(4.5f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-27, -204, -24, -240, 0, -250));
        g.draw(new QuadCurve2D.Double(0, -250, 24, -240, 27, -204));
        // drifting motes
        for (int i = 0; i < 4; i++) {
            double ang = t * 0.8 + i * 1.7;
            g.setColor(alpha(gl, 0.7));
            g.fill(new Ellipse2D.Double(-74 + cos(ang) * 16, -44 + sin(ang) * 16, 4, 4));
        }
    }

    private static void drawGolem(Graphics2D g, Enemy e, double t) {
        Color a = e.a;
        Color b = e.b;
        Color gl = e.glow;
        // legs and feet
        g.setPaint(vgrad(0, -86, 0, 0, mix(a, new Color(20, 20, 40), 0.4), mix(a, new Color(8, 8, 22), 0.7)));
        g.fill(new RoundRectangle2D.Double(-58, -88, 42, 88, 14, 14));
        g.fill(new RoundRectangle2D.Double(16, -88, 42, 88, 14, 14));
        g.setPaint(vgrad(0, -26, 0, 0, b, mix(a, new Color(8, 8, 22), 0.6)));
        g.fill(new RoundRectangle2D.Double(-66, -26, 52, 26, 12, 12));
        g.fill(new RoundRectangle2D.Double(14, -26, 52, 26, 12, 12));
        // hanging left arm and fist
        g.setPaint(vgrad(0, -190, 0, -130, b, mix(a, new Color(10, 10, 26), 0.55)));
        g.fill(new RoundRectangle2D.Double(-132, -190, 52, 56, 20, 20));
        g.setPaint(vgrad(0, -132, 0, -20, a, mix(a, new Color(8, 8, 22), 0.65)));
        g.fill(new RoundRectangle2D.Double(-140, -132, 46, 96, 20, 20));
        g.fill(new RoundRectangle2D.Double(-152, -70, 66, 62, 24, 24));
        // torso
        Path2D torso = new Path2D.Double();
        torso.moveTo(-78, -214); torso.lineTo(78, -214); torso.lineTo(68, -74); torso.curveTo(40, -58, -40, -58, -66, -74); torso.closePath();
        paintPath(g, torso, vgrad(0, -214, 0, -60, a, mix(a, new Color(8, 8, 22), 0.66)), new Color(8, 8, 20), 4f);
        g.setColor(alpha(b, 0.4));
        g.fill(new RoundRectangle2D.Double(-64, -208, 128, 22, 10, 10));
        // glowing cracks
        g.setColor(alpha(gl, 0.9));
        g.setStroke(new BasicStroke(4f, CAP, JOIN));
        Path2D cracks = new Path2D.Double();
        cracks.moveTo(-4, -154); cracks.lineTo(-26, -128); cracks.lineTo(-18, -108); cracks.lineTo(-40, -84);
        cracks.moveTo(4, -154); cracks.lineTo(26, -132); cracks.lineTo(20, -108); cracks.lineTo(42, -88);
        cracks.moveTo(0, -136); cracks.lineTo(2, -100); cracks.lineTo(-8, -78);
        g.draw(cracks);
        // chest core
        glow(g, 0, -148, 66, gl, 0.8);
        g.setPaint(new RadialGradientPaint(new Point2D.Float(0f, -148f), 25f, new float[] {0f, 0.5f, 1f},
            new Color[] {mix(gl, Color.WHITE, 0.65), gl, mix(gl, new Color(10, 10, 26), 0.5)}));
        g.fill(new Ellipse2D.Double(-23, -171, 46, 46));
        g.setColor(alpha(b, 0.9));
        g.setStroke(new BasicStroke(3.5f));
        g.draw(new Ellipse2D.Double(-23, -171, 46, 46));
        // shoulder boulders
        g.setPaint(vgrad(0, -230, 0, -160, b, mix(a, new Color(10, 10, 26), 0.5)));
        g.fill(new RoundRectangle2D.Double(-118, -222, 64, 64, 22, 22));
        g.fill(new RoundRectangle2D.Double(54, -222, 64, 64, 22, 22));
        g.setColor(alpha(gl, 0.35));
        g.setStroke(new BasicStroke(3f));
        g.draw(new RoundRectangle2D.Double(-118, -222, 64, 64, 22, 22));
        g.draw(new RoundRectangle2D.Double(54, -222, 64, 64, 22, 22));
        // head
        g.setPaint(vgrad(0, -278, 0, -212, b, mix(a, new Color(8, 8, 22), 0.55)));
        g.fill(new RoundRectangle2D.Double(-32, -278, 64, 64, 22, 22));
        g.setColor(alpha(gl, 0.9));
        g.setStroke(new BasicStroke(3f, CAP, JOIN));
        g.draw(new Line2D.Double(-22, -260, 22, -260));
        glow(g, -12, -250, 24, gl, 0.85);
        glow(g, 12, -250, 24, gl, 0.85);
        g.setColor(mix(gl, Color.WHITE, 0.65));
        g.fill(new RoundRectangle2D.Double(-19, -255, 13, 8, 4, 4));
        g.fill(new RoundRectangle2D.Double(6, -255, 13, 8, 4, 4));
        g.setColor(new Color(8, 8, 20, 200));
        g.fill(new RoundRectangle2D.Double(-16, -232, 32, 5, 2, 2));
        // raised right arm and fist
        Graphics2D ra = (Graphics2D) g.create();
        ra.translate(98, -156);
        ra.setPaint(vgrad(0, -40, 0, 72, b, mix(a, new Color(8, 8, 22), 0.6)));
        ra.fill(new RoundRectangle2D.Double(-24, -44, 48, 116, 20, 20));
        ra.setPaint(vgrad(0, -108, 0, -40, a, mix(a, new Color(8, 8, 22), 0.55)));
        ra.fill(new RoundRectangle2D.Double(-34, -108, 72, 68, 26, 26));
        ra.setColor(alpha(gl, 0.35));
        ra.setStroke(new BasicStroke(3f));
        ra.draw(new RoundRectangle2D.Double(-34, -108, 72, 68, 26, 26));
        ra.dispose();
    }

    private static void drawBoss(Graphics2D g, Enemy e, double t) {
        Color a = e.a;
        Color b = e.b;
        Color gl = e.glow;
        // halo behind the crown
        glow(g, 0, -300, 200, gl, 0.26);
        g.setStroke(new BasicStroke(3f));
        g.setColor(alpha(b, 0.55));
        g.draw(new Ellipse2D.Double(-104, -404, 208, 208));
        g.setStroke(new BasicStroke(2f, CAP, JOIN, 1f, new float[] {3f, 16f}, (float) (t * 14)));
        g.setColor(alpha(b, 0.9));
        g.draw(new Ellipse2D.Double(-118, -418, 236, 236));
        for (int i = 0; i < 12; i++) {
            double ang = i * Math.PI / 6 + t * 0.05;
            g.setColor(alpha(b, 0.35));
            g.setStroke(new BasicStroke(3f, CAP, JOIN));
            g.draw(new Line2D.Double(cos(ang) * 126, -300 + sin(ang) * 126, cos(ang) * 150, -300 + sin(ang) * 150));
        }
        // high collar wings
        Path2D colL = new Path2D.Double();
        colL.moveTo(-30, -300); colL.curveTo(-80, -310, -128, -366, -118, -408); colL.curveTo(-96, -372, -64, -346, -20, -334); colL.closePath();
        paintPath(g, colL, vgrad(-110, -408, -20, -300, mix(a, b, 0.25), mix(a, new Color(6, 6, 18), 0.5)), alpha(b, 0.6), 3f);
        Path2D colR = new Path2D.Double();
        colR.moveTo(30, -300); colR.curveTo(80, -310, 128, -366, 118, -408); colR.curveTo(96, -372, 64, -346, 20, -334); colR.closePath();
        paintPath(g, colR, vgrad(110, -408, 20, -300, mix(a, b, 0.25), mix(a, new Color(6, 6, 18), 0.5)), alpha(b, 0.6), 3f);
        // giant robe
        Path2D cloak = new Path2D.Double();
        cloak.moveTo(-62, -312); cloak.curveTo(-108, -280, -140, -160, -168, -44); cloak.curveTo(-138, -66, -118, -34, -92, -52);
        cloak.curveTo(-74, -24, -48, -20, -26, -48); cloak.curveTo(-10, -20, 10, -20, 26, -48); cloak.curveTo(48, -20, 74, -24, 92, -52);
        cloak.curveTo(118, -34, 138, -66, 168, -44); cloak.curveTo(140, -160, 108, -280, 62, -312); cloak.closePath();
        paintPath(g, cloak, vgrad(0, -312, 0, -24, a, new Color(8, 6, 20)), new Color(10, 8, 22), 4f);
        g.setColor(alpha(b, 0.8));
        g.setStroke(new BasicStroke(4f, CAP, JOIN));
        g.draw(cloak);
        Path2D panel = new Path2D.Double();
        panel.moveTo(-34, -302); panel.lineTo(34, -302); panel.curveTo(58, -220, 76, -130, 92, -56); panel.curveTo(60, -80, 34, -58, 14, -44);
        panel.curveTo(4, -70, -4, -70, -14, -44); panel.curveTo(-34, -58, -60, -80, -92, -56); panel.curveTo(-76, -130, -58, -220, -34, -302); panel.closePath();
        paintPath(g, panel, vgrad(0, -302, 0, -44, mix(a, b, 0.22), mix(a, new Color(8, 6, 20), 0.55)), alpha(b, 0.55), 3f);
        g.setColor(alpha(b, 0.5));
        g.setStroke(new BasicStroke(2.5f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-26, -290, -48, -170, -70, -72));
        g.draw(new QuadCurve2D.Double(26, -290, 48, -170, 70, -72));
        // chest sigil
        glow(g, 0, -224, 64, gl, 0.75);
        g.setColor(alpha(gl, 0.95));
        g.setStroke(new BasicStroke(3.5f));
        g.draw(new Ellipse2D.Double(-24, -248, 48, 48));
        g.draw(new Ellipse2D.Double(-34, -258, 68, 68));
        drawEyeShape(g, 0, -224, 22, alpha(b, 0.95), gl);
        // left floating arm and hand
        thick(g, 26f, vgrad(0, -270, 0, -190, mix(a, new Color(8, 6, 20), 0.25), a), new Line2D.Double(-78, -262, -122, -214));
        g.setColor(mix(b, new Color(30, 20, 30), 0.35));
        g.fill(new Ellipse2D.Double(-142, -226, 38, 30));
        g.setColor(b);
        g.setStroke(new BasicStroke(5f, CAP, JOIN));
        for (int i = 0; i < 3; i++) {
            g.draw(new Line2D.Double(-136 + i * 11, -204, -142 + i * 12, -184 + i * 4));
        }
        glow(g, -124, -204, 28, gl, 0.55);
        // right arm, scepter shaft and crystal
        thick(g, 26f, vgrad(0, -270, 0, -200, mix(a, new Color(8, 6, 20), 0.25), a), new Line2D.Double(78, -264, 124, -218));
        g.setPaint(vgrad(136, -344, 136, -86, b, new Color(110, 74, 40)));
        g.setStroke(new BasicStroke(10f, CAP, JOIN));
        g.draw(new Line2D.Double(136, -86, 136, -344));
        g.setColor(alpha(b, 0.75));
        g.setStroke(new BasicStroke(4f, CAP, JOIN));
        g.draw(new Arc2D.Double(104, -372, 64, 64, 30, 300, Arc2D.OPEN));
        glow(g, 136, -366, 64, gl, 0.85);
        Path2D crystal = new Path2D.Double();
        crystal.moveTo(136, -404); crystal.lineTo(158, -366); crystal.lineTo(136, -330); crystal.lineTo(114, -366); crystal.closePath();
        g.setPaint(vgrad(136, -404, 136, -330, mix(gl, Color.WHITE, 0.65), gl));
        g.fill(crystal);
        g.setColor(alpha(Color.WHITE, 0.6));
        g.setStroke(new BasicStroke(2.5f, CAP, JOIN));
        g.draw(crystal);
        g.draw(new Line2D.Double(136, -404, 136, -330));
        g.draw(new Line2D.Double(114, -366, 158, -366));
        g.setColor(mix(b, new Color(30, 20, 30), 0.3));
        g.fill(new Ellipse2D.Double(122, -232, 32, 28));
        // neck and porcelain mask
        g.setColor(mix(a, new Color(8, 6, 20), 0.2));
        g.fill(new RoundRectangle2D.Double(-15, -334, 30, 28, 8, 8));
        Path2D face = new Path2D.Double();
        face.moveTo(0, -346); face.curveTo(24, -346, 34, -330, 33, -306); face.curveTo(32, -280, 16, -262, 0, -256);
        face.curveTo(-16, -262, -32, -280, -33, -306); face.curveTo(-34, -330, -24, -346, 0, -346); face.closePath();
        paintPath(g, face, vgrad(0, -346, 0, -256, new Color(246, 228, 208), new Color(150, 126, 158)), new Color(56, 38, 66), 3.5f);
        g.setColor(new Color(60, 40, 70, 130));
        g.setStroke(new BasicStroke(2f, CAP, JOIN));
        g.draw(new Line2D.Double(-20, -334, -12, -318));
        g.draw(new Line2D.Double(-12, -318, -16, -308));
        g.draw(new Line2D.Double(24, -322, 16, -300));
        g.draw(new Line2D.Double(16, -300, 22, -286));
        glowEye(g, -12, -310, 12, gl, 1.2);
        glowEye(g, 12, -310, 12, gl, 1.2);
        glow(g, 0, -332, 18, gl, 0.9);
        Path2D eye3 = new Path2D.Double();
        eye3.moveTo(-9, -332); eye3.quadTo(0, -341, 9, -332); eye3.quadTo(0, -323, -9, -332); eye3.closePath();
        g.setColor(mix(gl, Color.WHITE, 0.6));
        g.fill(eye3);
        g.setColor(new Color(52, 32, 58));
        g.setStroke(new BasicStroke(3.5f, CAP, JOIN));
        g.draw(new QuadCurve2D.Double(-14, -280, 0, -272, 16, -282));
        // crown
        glow(g, 0, -382, 104, b, 0.35);
        drawCrown(g, 0, -378, 128, b, gl);
        // drifting motes
        for (int i = 0; i < 6; i++) {
            double ang = t * 0.7 + i * 1.05;
            double px = cos(ang) * (150 + i * 6);
            double py = -150 + sin(ang * 1.3 + i) * 90;
            g.setColor(alpha(mix(gl, Color.WHITE, 0.3), 0.55 + 0.35 * sin(t * 2 + i)));
            g.fill(new Ellipse2D.Double(px - 2, py - 2, 4, 4));
        }
    }

    static void drawStarIcon(Graphics2D g, double cx, double cy, double r, Color c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy);
        g2.scale(r / 12.0, r / 12.0);
        Path2D p = new Path2D.Double();
        p.moveTo(0, -12);
        p.quadTo(1.9, -1.9, 12, 0);
        p.quadTo(1.9, 1.9, 0, 12);
        p.quadTo(-1.9, 1.9, -12, 0);
        p.quadTo(-1.9, -1.9, 0, -12);
        p.closePath();
        g2.setColor(c);
        g2.fill(p);
        g2.dispose();
    }

    static void drawSwordIcon(Graphics2D g, double cx, double cy, double size, Color c, double angle) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy);
        g2.rotate(angle);
        g2.scale(size / 40.0, size / 40.0);
        Path2D blade = new Path2D.Double();
        blade.moveTo(-4.5, 8); blade.lineTo(-4.5, -24); blade.lineTo(0, -38); blade.lineTo(4.5, -24); blade.lineTo(4.5, 8); blade.closePath();
        g2.setPaint(vgrad(0, -38, 0, 8, mix(c, Color.WHITE, 0.5), c));
        g2.fill(blade);
        g2.setColor(c);
        g2.fill(new RoundRectangle2D.Double(-14, 7, 28, 6, 3, 3));
        g2.setColor(mix(c, new Color(30, 20, 26), 0.45));
        g2.fill(new RoundRectangle2D.Double(-3, 13, 6, 15, 3, 3));
        g2.setColor(mix(c, Color.WHITE, 0.3));
        g2.fill(new Ellipse2D.Double(-4.5, 25, 9, 9));
        g2.dispose();
    }

    static void drawShieldIcon(Graphics2D g, double cx, double cy, double size, Color c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy);
        g2.scale(size / 40.0, size / 40.0);
        Path2D p = new Path2D.Double();
        p.moveTo(0, -34); p.lineTo(27, -25); p.lineTo(26, 5); p.quadTo(20, 25, 0, 36); p.quadTo(-20, 25, -26, 5); p.lineTo(-27, -25); p.closePath();
        g2.setColor(alpha(c, 0.24));
        g2.fill(p);
        g2.setColor(c);
        g2.setStroke(new BasicStroke(4f, CAP, JOIN));
        g2.draw(p);
        g2.setStroke(new BasicStroke(2.6f, CAP, JOIN));
        g2.draw(new Line2D.Double(0, -22, 0, 24));
        g2.draw(new Line2D.Double(-16, -4, 16, -4));
        g2.dispose();
    }

    static void drawFlaskIcon(Graphics2D g, double cx, double cy, double size, Color c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy);
        g2.scale(size / 40.0, size / 40.0);
        Path2D flask = new Path2D.Double();
        flask.moveTo(-8, -33); flask.lineTo(8, -33); flask.lineTo(8, -16); flask.curveTo(18, -8, 29, 6, 25, 22);
        flask.curveTo(20, 37, -20, 37, -25, 22); flask.curveTo(-29, 6, -18, -8, -8, -16); flask.closePath();
        g2.setColor(alpha(c, 0.22));
        g2.fill(flask);
        g2.setColor(c);
        g2.setStroke(new BasicStroke(4f, CAP, JOIN));
        g2.draw(flask);
        Path2D liquid = new Path2D.Double();
        liquid.moveTo(-23, 14); liquid.quadTo(0, 8, 23, 14); liquid.curveTo(20, 34, -20, 34, -23, 14); liquid.closePath();
        g2.setColor(alpha(c, 0.7));
        g2.fill(liquid);
        g2.setColor(mix(c, new Color(50, 30, 30), 0.45));
        g2.fill(new RoundRectangle2D.Double(-9, -40, 18, 8, 4, 4));
        g2.dispose();
    }

    static void drawEyeShape(Graphics2D g, double cx, double cy, double w, Color line, Color iris) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy);
        g2.scale(w / 30.0, w / 30.0);
        Path2D eye = new Path2D.Double();
        eye.moveTo(-30, 0); eye.quadTo(0, -23, 30, 0); eye.quadTo(0, 23, -30, 0); eye.closePath();
        g2.setColor(alpha(iris, 0.2));
        g2.fill(eye);
        g2.setColor(line);
        g2.setStroke(new BasicStroke(4f, CAP, JOIN));
        g2.draw(eye);
        glow(g2, 0, 0, 24, iris, 0.55);
        g2.setColor(iris);
        g2.fill(new Ellipse2D.Double(-11, -11, 22, 22));
        g2.setColor(new Color(16, 10, 28));
        g2.fill(new Ellipse2D.Double(-3.5, -11, 7, 22));
        g2.setColor(new Color(255, 255, 255, 180));
        g2.fill(new Ellipse2D.Double(-7, -8, 5, 5));
        g2.dispose();
    }

    static void drawClassEmblem(Graphics2D g, int cls, double cx, double cy, double r, Color color) {
        HeroClass hc = GameData.CLASSES[cls];
        glow(g, cx, cy, r * 1.8, hc.glow, 0.35);
        g.setPaint(new RadialGradientPaint(new Point2D.Float((float) cx, (float) cy), (float) r * 1.15f,
            new float[] {0f, 1f}, new Color[] {mix(hc.dark, Color.WHITE, 0.12), new Color(10, 9, 22)}));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setColor(alpha(color, 0.95));
        g.setStroke(new BasicStroke((float) Math.max(1.6, r * 0.11)));
        g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setColor(alpha(color, 0.55));
        g.setStroke(new BasicStroke((float) Math.max(1, r * 0.045), CAP, JOIN, 10f, new float[] {3f, 5f}, 0f));
        g.draw(new Ellipse2D.Double(cx - r * 0.8, cy - r * 0.8, r * 1.6, r * 1.6));
        Color ic = mix(color, Color.WHITE, 0.55);
        if (cls == 0) {
            drawSwordIcon(g, cx, cy + r * 0.02, r * 0.9, ic, 0);
        } else if (cls == 1) {
            drawStarIcon(g, cx, cy, r * 0.7, ic);
            drawStarIcon(g, cx - r * 0.52, cy - r * 0.38, r * 0.2, alpha(ic, 0.8));
            drawStarIcon(g, cx + r * 0.5, cy + r * 0.36, r * 0.16, alpha(ic, 0.7));
        } else {
            drawSwordIcon(g, cx - r * 0.08, cy + r * 0.04, r * 0.62, ic, -0.62);
            drawSwordIcon(g, cx + r * 0.08, cy + r * 0.04, r * 0.62, mix(ic, hc.glow, 0.4), 0.62);
        }
    }

    static void drawRelicIcon(Graphics2D g, int icon, double cx, double cy, double size, Color color, double t) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy + sin(t * 1.8 + icon) * size * 0.025);
        g2.scale(size / 100.0, size / 100.0);
        glow(g2, 0, 0, 72, color, 0.38);
        Color light = mix(color, Color.WHITE, 0.55);
        Color dark = mix(color, new Color(26, 16, 38), 0.52);
        switch (icon) {
            case 0: { // fang
                Path2D f = new Path2D.Double();
                f.moveTo(-20, -38); f.curveTo(8, -40, 34, -20, 28, 12); f.curveTo(24, 32, 8, 42, -2, 44);
                f.curveTo(14, 26, 12, 4, 2, -10); f.curveTo(-6, -22, -16, -26, -20, -38); f.closePath();
                paintPath(g2, f, vgrad(0, -40, 0, 44, light, color), new Color(70, 30, 28), 3f);
                g2.setColor(alpha(GOLD_LIGHT, 0.8));
                g2.setStroke(new BasicStroke(3f, CAP, JOIN));
                g2.draw(new QuadCurve2D.Double(-6, -24, 16, -12, 14, 20));
                drawStarIcon(g2, -32, -26, 7, GOLD_LIGHT);
                break;
            }
            case 1: { // titan shards
                Path2D l = new Path2D.Double(); l.moveTo(-26, -2); l.lineTo(-36, -26); l.lineTo(-43, 0); l.lineTo(-32, 26); l.closePath();
                paintPath(g2, l, vgrad(0, -26, 0, 26, light, color), new Color(30, 44, 90), 2.5f);
                Path2D rr = new Path2D.Double(); rr.moveTo(26, 8); rr.lineTo(40, -16); rr.lineTo(42, 14); rr.lineTo(30, 36); rr.closePath();
                paintPath(g2, rr, vgrad(0, -16, 0, 36, light, color), new Color(30, 44, 90), 2.5f);
                Path2D m = new Path2D.Double(); m.moveTo(2, -47); m.lineTo(23, -12); m.lineTo(12, 32); m.lineTo(-6, 44); m.lineTo(-21, 10); m.closePath();
                paintPath(g2, m, vgrad(0, -47, 0, 44, mix(color, Color.WHITE, 0.75), color), new Color(30, 44, 90), 3f);
                g2.setColor(new Color(255, 255, 255, 150));
                g2.setStroke(new BasicStroke(2.5f, CAP, JOIN));
                g2.draw(new Line2D.Double(2, -40, 2, 34));
                g2.draw(new Line2D.Double(-14, 4, 16, -8));
                break;
            }
            case 2: { // hourglass
                g2.setColor(GOLD);
                g2.fill(new RoundRectangle2D.Double(-28, -42, 56, 9, 4, 4));
                g2.fill(new RoundRectangle2D.Double(-28, 33, 56, 9, 4, 4));
                g2.setStroke(new BasicStroke(5f, CAP, JOIN));
                g2.draw(new Line2D.Double(-24, -34, -24, 34));
                g2.draw(new Line2D.Double(24, -34, 24, 34));
                Path2D top = new Path2D.Double(); top.moveTo(-18, -33); top.lineTo(18, -33); top.lineTo(2, 0); top.lineTo(-2, 0); top.closePath();
                Path2D bot = new Path2D.Double(); bot.moveTo(-2, 0); bot.lineTo(2, 0); bot.lineTo(18, 33); bot.lineTo(-18, 33); bot.closePath();
                g2.setPaint(vgrad(0, -33, 0, 33, alpha(light, 0.5), alpha(color, 0.36)));
                g2.fill(top); g2.fill(bot);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2.5f, CAP, JOIN));
                g2.draw(top); g2.draw(bot);
                g2.setColor(light);
                g2.fill(new Ellipse2D.Double(-15, 21, 30, 9));
                g2.fill(new Path2D.Double() {{ moveTo(-11, -31); lineTo(11, -31); lineTo(2, -10); lineTo(-2, -10); closePath(); }});
                g2.setStroke(new BasicStroke(2f, CAP, JOIN));
                g2.draw(new Line2D.Double(0, 2, 0, 20));
                break;
            }
            case 3: { // crimson thorn
                g2.setColor(new Color(84, 34, 58));
                g2.setStroke(new BasicStroke(7f, CAP, JOIN));
                g2.draw(new QuadCurve2D.Double(-28, 40, -10, 24, 6, 8));
                g2.setColor(color);
                Path2D th1 = new Path2D.Double(); th1.moveTo(-18, 26); th1.lineTo(-34, 18); th1.lineTo(-20, 12); th1.closePath(); g2.fill(th1);
                Path2D th2 = new Path2D.Double(); th2.moveTo(-8, 14); th2.lineTo(-16, -2); th2.lineTo(-2, 6); th2.closePath(); g2.fill(th2);
                Path2D leaf = new Path2D.Double(); leaf.moveTo(-20, 34); leaf.curveTo(-34, 16, -40, 20, -42, 36); leaf.curveTo(-32, 42, -24, 42, -20, 34); leaf.closePath();
                g2.setColor(new Color(104, 196, 122)); g2.fill(leaf);
                g2.setPaint(vgrad(6, -44, 30, 12, light, color));
                g2.fill(new Ellipse2D.Double(2, -42, 44, 42));
                g2.fill(new Ellipse2D.Double(-8, -30, 34, 36));
                g2.fill(new Ellipse2D.Double(16, -24, 32, 34));
                g2.setPaint(vgrad(10, -30, 24, -6, light, dark));
                g2.fill(new Ellipse2D.Double(10, -30, 24, 24));
                g2.setColor(alpha(new Color(255, 220, 210), 0.65));
                g2.setStroke(new BasicStroke(3f, CAP, JOIN));
                g2.draw(new Arc2D.Double(13, -27, 18, 18, 20, 200, Arc2D.OPEN));
                break;
            }
            case 4: { // owl eye
                drawEyeShape(g2, 0, 0, 42, GOLD_LIGHT, color);
                g2.setColor(alpha(GOLD_LIGHT, 0.8));
                g2.setStroke(new BasicStroke(3.5f, CAP, JOIN));
                g2.draw(new Line2D.Double(-34, -10, -42, -20));
                g2.draw(new Line2D.Double(-36, 9, -46, 16));
                g2.draw(new Line2D.Double(34, -10, 42, -20));
                g2.draw(new Line2D.Double(36, 9, 46, 16));
                drawStarIcon(g2, 0, -38, 8, GOLD_LIGHT);
                break;
            }
            case 5: { // aegis bloom
                Path2D sh = new Path2D.Double();
                sh.moveTo(0, -42); sh.lineTo(34, -31); sh.lineTo(32, 5); sh.quadTo(24, 30, 0, 44); sh.quadTo(-24, 30, -32, 5); sh.lineTo(-34, -31); sh.closePath();
                paintPath(g2, sh, vgrad(0, -42, 0, 44, alpha(light, 0.38), alpha(color, 0.2)), color, 4.5f);
                for (int i = 0; i < 4; i++) {
                    Graphics2D p = (Graphics2D) g2.create();
                    p.rotate(i * Math.PI / 2);
                    p.setColor(alpha(light, 0.86));
                    p.fill(new Ellipse2D.Double(-7, -27, 14, 24));
                    p.dispose();
                }
                g2.setColor(GOLD_LIGHT);
                g2.fill(new Ellipse2D.Double(-6, -6, 12, 12));
                break;
            }
            case 6: { // phoenix feather
                Path2D f = new Path2D.Double();
                f.moveTo(-28, 40); f.curveTo(-34, 10, -14, -24, 26, -44); f.curveTo(28, -14, 16, 14, -6, 30); f.curveTo(-14, 36, -22, 40, -28, 40); f.closePath();
                paintPath(g2, f, vgrad(26, -44, -20, 38, light, color), new Color(110, 40, 34), 3f);
                g2.setColor(alpha(GOLD_LIGHT, 0.95));
                g2.setStroke(new BasicStroke(4f, CAP, JOIN));
                g2.draw(new QuadCurve2D.Double(-28, 40, -8, 8, 24, -40));
                g2.setStroke(new BasicStroke(2.4f, CAP, JOIN));
                for (int i = 0; i < 4; i++) {
                    double x = -12 + i * 9; double y = 14 - i * 9;
                    g2.draw(new Line2D.Double(x, y, x + 14, y - 2));
                }
                drawStarIcon(g2, -34, -28, 7, GOLD_LIGHT);
                break;
            }
            case 7: { // storm lens
                g2.setColor(alpha(color, 0.3));
                g2.fill(new Ellipse2D.Double(-34, -34, 68, 68));
                g2.setPaint(new RadialGradientPaint(new Point2D.Float(-10f, -12f), 44f, new float[] {0f, 0.5f, 1f},
                    new Color[] {mix(color, Color.WHITE, 0.75), color, mix(color, new Color(20, 40, 110), 0.5)}));
                g2.fill(new Ellipse2D.Double(-31, -31, 62, 62));
                g2.setColor(GOLD_LIGHT);
                g2.setStroke(new BasicStroke(4f, CAP, JOIN));
                g2.draw(new Ellipse2D.Double(-36, -36, 72, 72));
                Path2D bolt = new Path2D.Double();
                bolt.moveTo(5, -24); bolt.lineTo(-12, 3); bolt.lineTo(-1, 3); bolt.lineTo(-8, 26); bolt.lineTo(14, -6); bolt.lineTo(2, -6); bolt.lineTo(11, -24); bolt.closePath();
                g2.setColor(new Color(255, 242, 170));
                g2.fill(bolt);
                g2.setColor(new Color(255, 255, 255, 150));
                g2.fill(new Ellipse2D.Double(-20, -22, 12, 7));
                break;
            }
            default: { // leech sigil
                g2.setColor(alpha(color, 0.65));
                g2.setStroke(new BasicStroke(3f, CAP, JOIN, 1f, new float[] {5f, 8f}, (float) (t * 18)));
                g2.draw(new Ellipse2D.Double(-38, -38, 76, 76));
                Path2D drop = new Path2D.Double();
                drop.moveTo(0, -40); drop.curveTo(28, -6, 29, 22, 0, 40); drop.curveTo(-29, 22, -28, -6, 0, -40); drop.closePath();
                paintPath(g2, drop, vgrad(0, -40, 0, 40, light, color), new Color(84, 28, 88), 3f);
                g2.setColor(new Color(255, 255, 255, 130));
                g2.fill(new Ellipse2D.Double(-13, 2, 9, 18));
                g2.fill(new Ellipse2D.Double(-6, -14, 5, 7));
                break;
            }
        }
        g2.dispose();
    }

    static void drawGuardBubble(Graphics2D g, double cx, double cy, double r, double t, Color c) {
        glow(g, cx, cy, r * 1.35, c, 0.3);
        g.setColor(alpha(c, 0.10));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setColor(alpha(c, 0.8));
        g.setStroke(new BasicStroke(3.2f));
        g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setStroke(new BasicStroke(2f, CAP, JOIN, 1f, new float[] {14f, 18f}, (float) (t * 30)));
        g.setColor(alpha(mix(c, Color.WHITE, 0.5), 0.9));
        g.draw(new Ellipse2D.Double(cx - r - 9, cy - r - 9, (r + 9) * 2, (r + 9) * 2));
        drawShieldIcon(g, cx, cy - 4, r * 0.62, alpha(c, 0.85));
    }

    static void drawTreasure(Graphics2D g, int art, double cx, double cy, double scale, double t, Color glowColor) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy + sin(t * 1.6 + art) * 6 * scale);
        g2.scale(scale, scale);
        glow(g2, 0, 0, 165, glowColor, 0.46);
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fill(new Ellipse2D.Double(-72, 90, 144, 18));
        if (art == 0) {
            // the living grimoire
            Path2D cover = new Path2D.Double();
            cover.moveTo(-86, 8); cover.quadTo(0, -26, 86, 8); cover.lineTo(80, 50); cover.quadTo(0, 18, -80, 50); cover.closePath();
            paintPath(g2, cover, vgrad(0, -16, 0, 50, new Color(92, 62, 190), new Color(32, 20, 80)), alpha(GOLD, 0.8), 3.5f);
            Path2D lp = new Path2D.Double();
            lp.moveTo(-78, 2); lp.quadTo(-40, -22, 0, -8); lp.lineTo(0, 36); lp.quadTo(-38, 16, -72, 38); lp.closePath();
            Path2D rp = new Path2D.Double();
            rp.moveTo(78, 2); rp.quadTo(40, -22, 0, -8); rp.lineTo(0, 36); rp.quadTo(38, 16, 72, 38); rp.closePath();
            g2.setPaint(vgrad(0, -20, 0, 38, new Color(252, 246, 226), new Color(200, 184, 210)));
            g2.fill(lp); g2.fill(rp);
            g2.setColor(new Color(84, 62, 110, 150));
            g2.setStroke(new BasicStroke(2f, CAP, JOIN));
            for (int i = 0; i < 4; i++) {
                g2.draw(new QuadCurve2D.Double(-64, 4 + i * 7, -42, -2 + i * 7, -16, 2 + i * 7));
                g2.draw(new QuadCurve2D.Double(64, 4 + i * 7, 42, -2 + i * 7, 16, 2 + i * 7));
            }
            glow(g2, 0, 2, 32, new Color(150, 120, 255), 0.9);
            drawStarIcon(g2, 0, 2, 14 + 2 * sin(t * 3), new Color(255, 238, 180));
            g2.setColor(new Color(212, 62, 86));
            Path2D ribbon = new Path2D.Double();
            ribbon.moveTo(24, 22); ribbon.lineTo(38, 28); ribbon.lineTo(40, 64); ribbon.lineTo(32, 56); ribbon.lineTo(24, 62); ribbon.closePath();
            g2.fill(ribbon);
            // rising glyphs
            for (int i = 0; i < 3; i++) {
                double px = -34 + i * 34 + sin(t * 1.3 + i) * 8;
                double py = -38 - i * 9 + cos(t * 1.7 + i) * 6;
                drawStarIcon(g2, px, py, 5 + i, alpha(GOLD_LIGHT, 0.55 + 0.3 * sin(t * 2 + i)));
            }
        } else if (art == 1) {
            // the tideheart pearl
            Path2D wave = new Path2D.Double();
            wave.moveTo(-80, 26); wave.curveTo(-72, 74, -32, 94, 0, 94); wave.curveTo(32, 94, 72, 74, 80, 26);
            wave.curveTo(52, 52, 22, 56, 0, 46); wave.curveTo(-22, 56, -52, 52, -80, 26); wave.closePath();
            paintPath(g2, wave, vgrad(0, 26, 0, 94, new Color(66, 206, 200), new Color(12, 52, 96)), new Color(150, 240, 226, 200), 3.5f);
            g2.setColor(alpha(new Color(190, 250, 240), 0.45));
            g2.setStroke(new BasicStroke(2.6f, CAP, JOIN));
            for (int i = 0; i < 5; i++) {
                double x = -54 + i * 27;
                g2.draw(new QuadCurve2D.Double(x, 58, x + 8, 74, x + 2, 86));
            }
            g2.setColor(alpha(GOLD, 0.75));
            g2.setStroke(new BasicStroke(3f, CAP, JOIN));
            g2.draw(new Arc2D.Double(-80, 22, 160, 60, 200, 140, Arc2D.OPEN));
            glow(g2, 0, -8, 92, new Color(255, 196, 210), 0.65);
            g2.setPaint(new RadialGradientPaint(new Point2D.Float(-15f, -24f), 70f, new float[] {0f, 0.55f, 1f},
                new Color[] {new Color(255, 252, 246), new Color(250, 214, 224), new Color(170, 208, 222)}));
            g2.fill(new Ellipse2D.Double(-45, -53, 90, 90));
            g2.setColor(alpha(Color.WHITE, 0.72));
            g2.fill(new Ellipse2D.Double(-28, -36, 22, 14));
            g2.setColor(alpha(new Color(130, 190, 214), 0.55));
            g2.fill(new Arc2D.Double(-41, -49, 82, 82, 200, 70, Arc2D.OPEN));
            for (int i = 0; i < 4; i++) {
                double px = -60 + i * 38 + sin(t * 1.5 + i * 2) * 6;
                double py = -58 - (i % 2) * 16 + cos(t * 1.8 + i) * 5;
                g2.setColor(alpha(new Color(190, 250, 246), 0.7));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new Ellipse2D.Double(px - 5, py - 5, 10, 10));
            }
        } else if (art == 2) {
            // the bottled tempest
            glow(g2, 0, 10, 96, new Color(120, 214, 255), 0.45);
            g2.setColor(new Color(112, 74, 54));
            g2.fill(new RoundRectangle2D.Double(-17, -94, 34, 20, 7, 7));
            Path2D body = new Path2D.Double();
            body.moveTo(-18, -76); body.lineTo(18, -76); body.lineTo(18, -46);
            body.curveTo(48, -34, 68, -8, 64, 28); body.curveTo(60, 66, 28, 82, 0, 82); body.curveTo(-28, 82, -60, 66, -64, 28);
            body.curveTo(-68, -8, -48, -34, -18, -46); body.closePath();
            g2.setPaint(vgrad(0, -76, 0, 82, new Color(128, 218, 255, 58), new Color(48, 110, 206, 110)));
            g2.fill(body);
            g2.setColor(new Color(192, 240, 255, 190));
            g2.setStroke(new BasicStroke(3.5f, CAP, JOIN));
            g2.draw(body);
            Path2D neck = new Path2D.Double();
            neck.moveTo(-18, -76); neck.lineTo(-18, -46); neck.moveTo(18, -76); neck.lineTo(18, -46);
            g2.draw(neck);
            // storm cloud inside
            g2.setColor(new Color(40, 58, 124, 235));
            for (int i = 0; i < 4; i++) {
                g2.fill(new Ellipse2D.Double(-42 + i * 21, -4 + (i % 2) * 7, 36, 27));
            }
            g2.setColor(new Color(22, 28, 76, 220));
            g2.fill(new RoundRectangle2D.Double(-44, 8, 88, 15, 8, 8));
            glow(g2, 6, 26, 34, new Color(255, 232, 130), 0.8);
            Path2D bolt = new Path2D.Double();
            bolt.moveTo(10, -8); bolt.lineTo(-12, 26); bolt.lineTo(2, 26); bolt.lineTo(-6, 58); bolt.lineTo(22, 16); bolt.lineTo(8, 16); bolt.lineTo(18, -8); bolt.closePath();
            g2.setColor(new Color(255, 242, 160));
            g2.fill(bolt);
            g2.setColor(alpha(new Color(190, 250, 255), 0.8));
            g2.setStroke(new BasicStroke(4f, CAP, JOIN));
            for (int i = 0; i < 3; i++) {
                g2.draw(new Line2D.Double(-36 + i * 12, 42 + i * 5, -41 + i * 12, 58 + i * 5));
            }
            g2.setColor(new Color(255, 255, 255, 135));
            g2.setStroke(new BasicStroke(4f, CAP, JOIN));
            g2.draw(new QuadCurve2D.Double(-44, 0, -52, 22, -44, 46));
            // escaping sparks
            for (int i = 0; i < 3; i++) {
                double px = -22 + i * 24;
                double py = -104 - i * 7 + sin(t * 3 + i) * 4;
                drawStarIcon(g2, px, py, 6, alpha(GOLD_LIGHT, 0.8));
            }
        } else {
            // the frozen crown
            glow(g2, 0, 8, 104, new Color(130, 224, 255), 0.48);
            Path2D base = new Path2D.Double();
            base.moveTo(-52, 52); base.lineTo(-18, 34); base.lineTo(8, 44); base.lineTo(46, 32); base.lineTo(64, 58); base.lineTo(18, 82); base.lineTo(-26, 74); base.closePath();
            paintPath(g2, base, vgrad(0, 32, 0, 82, new Color(176, 230, 252, 190), new Color(36, 92, 150, 190)), new Color(214, 246, 255, 180), 3f);
            drawCrown(g2, 0, 2, 136, new Color(198, 238, 255), new Color(96, 214, 255));
            g2.setColor(alpha(Color.WHITE, 0.7));
            g2.setStroke(new BasicStroke(3f, CAP, JOIN));
            g2.draw(new Line2D.Double(-52, -26, -22, -10));
            g2.draw(new Line2D.Double(52, -26, 22, -10));
            g2.setColor(alpha(new Color(190, 240, 255), 0.8));
            for (int i = 0; i < 3; i++) {
                Path2D ic = new Path2D.Double();
                double x = -26 + i * 26;
                ic.moveTo(x - 5, 48); ic.lineTo(x, 68 + i * 3); ic.lineTo(x + 5, 48); ic.closePath();
                g2.fill(ic);
            }
            for (int i = 0; i < 5; i++) {
                double a = t * 0.6 + i * 1.26;
                double px = cos(a) * (74 + (i % 2) * 12);
                double py = -24 + sin(a * 1.3 + i) * 46;
                glint(g2, px, py, 6 + (i % 2) * 3, alpha(new Color(224, 248, 255), 0.85));
            }
        }
        // gentle sparkles around every treasure
        for (int i = 0; i < 6; i++) {
            double a = t * 0.7 + i * 1.1;
            double sx = 82 * cos(a + i) + (i % 2 == 0 ? 14 : -14);
            double sy = -34 + 54 * sin(a * 1.3 + i * 2);
            drawStarIcon(g2, sx, sy, 5 + 2 * sin(t * 3 + i), alpha(GOLD_LIGHT, 0.5 + 0.3 * sin(t * 2.4 + i)));
        }
        g2.dispose();
    }

    private static void glint(Graphics2D g, double x, double y, double r, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(2f, CAP, JOIN));
        g.draw(new Line2D.Double(x - r, y, x + r, y));
        g.draw(new Line2D.Double(x, y - r, x, y + r));
    }
}
