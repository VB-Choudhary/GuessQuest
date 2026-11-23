package tools;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;

/**
 * Pure Java2D Icon & Logo Generator.
 * Creates high-DPI application branding assets and a valid binary multi-resolution Windows .ico file.
 * Zero external dependencies.
 */
public class IconGenerator {

    private static final Color COLOR_BG_DEEP     = new Color(0x0F, 0x2A, 0x3D);
    private static final Color COLOR_BG_SURFACE  = new Color(0x17, 0x3B, 0x54);
    private static final Color COLOR_LIME        = new Color(0xB6, 0xF2, 0x3C);
    private static final Color COLOR_LIME_GLOW   = new Color(0xB6, 0xF2, 0x3C, 60);
    private static final Color COLOR_COMPASS     = new Color(0x8E, 0xAF, 0xCE, 140);
    private static final Color COLOR_WHITE       = new Color(0xF5, 0xFA, 0xFF);
    private static final Color COLOR_GOLD_ACCENT = new Color(0xFF, 0xD1, 0x5C);

    public static void main(String[] args) {
        try {
            Path outputDir = Paths.get("resources", "icons");
            Files.createDirectories(outputDir);
            System.out.println("[IconGenerator] Generating GuessQuest brand assets in: " + outputDir.toAbsolutePath());

            int[] sizes = {16, 32, 48, 64, 128, 256};
            byte[][] pngByteArrays = new byte[sizes.length][];

            for (int i = 0; i < sizes.length; i++) {
                int size = sizes[i];
                BufferedImage img = renderIcon(size);
                Path pngPath = outputDir.resolve("icon-" + size + ".png");
                ImageIO.write(img, "PNG", pngPath.toFile());

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(img, "PNG", baos);
                pngByteArrays[i] = baos.toByteArray();
                System.out.println("  -> Created icon-" + size + ".png (" + size + "x" + size + ")");
            }

            // Create valid multi-resolution Windows .ico file
            Path icoPath = outputDir.resolve("guessquest.ico");
            writeWindowsIco(icoPath, sizes, pngByteArrays);
            System.out.println("  -> Created binary Windows icon: guessquest.ico");

            // Generate wide branding logo banner (440x120)
            BufferedImage logo = renderBannerLogo(440, 120);
            Path logoPath = outputDir.resolve("logo.png");
            ImageIO.write(logo, "PNG", logoPath.toFile());
            System.out.println("  -> Created brand logo banner: logo.png (440x120)");

            // Also mirror brand assets to resources/branding for packaging
            Path brandingDir = Paths.get("resources", "branding");
            Files.createDirectories(brandingDir);
            Files.copy(icoPath, brandingDir.resolve("guessquest.ico"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(logoPath, brandingDir.resolve("logo.png"), StandardCopyOption.REPLACE_EXISTING);
            for (int size : sizes) {
                Path src = outputDir.resolve("icon-" + size + ".png");
                Files.copy(src, brandingDir.resolve("icon-" + size + ".png"), StandardCopyOption.REPLACE_EXISTING);
            }
            System.out.println("  -> Mirrored all brand assets to: resources/branding");

            System.out.println("[IconGenerator] All visual assets generated successfully.");
        } catch (Exception ex) {
            System.err.println("[IconGenerator ERROR] Failed to generate visual assets: " + ex.getMessage());
            ex.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Renders a single square icon at the given pixel resolution.
     */
    public static BufferedImage renderIcon(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();

        // Enable ultra-high quality rendering hints
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        float pad = size * 0.05f;
        float bodySize = size - (2 * pad);
        float cornerRadius = bodySize * 0.28f;

        // 1. Outer Glow (for icons >= 32px)
        if (size >= 32) {
            float glowPad = pad * 0.4f;
            RoundRectangle2D glowRect = new RoundRectangle2D.Float(
                    glowPad, glowPad, size - (2 * glowPad), size - (2 * glowPad),
                    cornerRadius * 1.15f, cornerRadius * 1.15f);
            g2.setColor(new Color(0xB6, 0xF2, 0x3C, 25));
            g2.setStroke(new BasicStroke(Math.max(1.5f, size * 0.04f)));
            g2.draw(glowRect);
        }

        // 2. Base Squircle with Gradient
        RoundRectangle2D body = new RoundRectangle2D.Float(pad, pad, bodySize, bodySize, cornerRadius, cornerRadius);
        GradientPaint bgGradient = new GradientPaint(
                pad, pad, COLOR_BG_SURFACE,
                pad + bodySize, pad + bodySize, COLOR_BG_DEEP);
        g2.setPaint(bgGradient);
        g2.fill(body);

        // 3. Neon Lime Border Ring
        float strokeW = Math.max(1.2f, size * 0.045f);
        g2.setStroke(new BasicStroke(strokeW));
        g2.setColor(COLOR_LIME);
        g2.draw(body);

        // 4. Subtle Inner Compass Rose / Treasure Map Grid (sizes >= 32)
        float cx = size / 2.0f;
        float cy = size / 2.0f;
        if (size >= 32) {
            g2.setColor(COLOR_COMPASS);
            g2.setStroke(new BasicStroke(Math.max(0.75f, size * 0.015f)));

            float compassRadius = bodySize * 0.38f;
            g2.draw(new Ellipse2D.Float(cx - compassRadius, cy - compassRadius, compassRadius * 2, compassRadius * 2));

            // Compass cross hairs (cardinal ticks)
            float tickLen = size * 0.08f;
            g2.drawLine((int) cx, (int) (cy - compassRadius), (int) cx, (int) (cy - compassRadius + tickLen));
            g2.drawLine((int) cx, (int) (cy + compassRadius), (int) cx, (int) (cy + compassRadius - tickLen));
            g2.drawLine((int) (cx - compassRadius), (int) cy, (int) (cx - compassRadius + tickLen), (int) cy);
            g2.drawLine((int) (cx + compassRadius), (int) cy, (int) (cx + compassRadius - tickLen), (int) cy);

            // Small treasure star in top-right corner
            if (size >= 48) {
                drawStar(g2, pad + bodySize * 0.82f, pad + bodySize * 0.20f, size * 0.045f, COLOR_GOLD_ACCENT);
            }
        }

        // 5. Central Glowing Question Mark "?"
        float fontSize = bodySize * 0.62f;
        Font font = new Font(Font.SANS_SERIF, Font.BOLD, Math.round(fontSize));
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        String symbol = "?";
        int textWidth = fm.stringWidth(symbol);
        int textHeight = fm.getAscent() - fm.getDescent();

        float tx = cx - (textWidth / 2.0f);
        // Visual optical center adjustment
        float ty = cy + (textHeight / 2.0f) * 0.95f;

        // Subtle drop shadow / back glow
        g2.setColor(COLOR_LIME_GLOW);
        if (size >= 32) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx != 0 || dy != 0) {
                        g2.drawString(symbol, tx + dx * (size * 0.02f), ty + dy * (size * 0.02f));
                    }
                }
            }
        }

        // Foreground quest glyph
        g2.setColor(COLOR_LIME);
        g2.drawString(symbol, tx, ty);

        g2.dispose();
        return image;
    }

    /**
     * Renders a small decorative 4-point star for map/quest flavor.
     */
    private static void drawStar(Graphics2D g2, float x, float y, float r, Color color) {
        Path2D star = new Path2D.Float();
        star.moveTo(x, y - r);
        star.quadTo(x, y, x + r, y);
        star.quadTo(x, y, x, y + r);
        star.quadTo(x, y, x - r, y);
        star.quadTo(x, y, x, y - r);
        star.closePath();

        g2.setColor(color);
        g2.fill(star);
    }

    /**
     * Renders the wide header logo banner (440x120).
     */
    public static BufferedImage renderBannerLogo(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // 1. Draw 76x76 emblem on left side
        int emblemSize = 76;
        int emblemX = 16;
        int emblemY = (height - emblemSize) / 2;
        BufferedImage icon = renderIcon(emblemSize);
        g2.drawImage(icon, emblemX, emblemY, null);

        // 2. Main Title Typography: "GuessQuest"
        int textX = emblemX + emblemSize + 18;
        Font titleFont = new Font("Segoe UI", Font.BOLD, 36);
        g2.setFont(titleFont);

        // Draw "Guess" in Pure White
        g2.setColor(COLOR_WHITE);
        String guessStr = "Guess";
        g2.drawString(guessStr, textX, 58);

        FontMetrics fmTitle = g2.getFontMetrics(titleFont);
        int guessWidth = fmTitle.stringWidth(guessStr);

        // Draw "Quest" in Neon Lime
        g2.setColor(COLOR_LIME);
        g2.drawString("Quest", textX + guessWidth, 58);

        // 3. Subtitle / Tagline
        Font subFont = new Font("Segoe UI Semibold", Font.PLAIN, 12);
        g2.setFont(subFont);
        g2.setColor(new Color(0x8E, 0xAF, 0xCE));
        g2.drawString("MULTIPLAYER NUMBER & WORD QUEST", textX, 80);

        // 4. Subtle glowing underline accent
        g2.setColor(new Color(0xB6, 0xF2, 0x3C, 120));
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(textX, 90, textX + 160, 90);

        g2.dispose();
        return image;
    }

    /**
     * Writes a standard Microsoft Windows .ico binary file containing multiple PNG images.
     * Specification:
     * - ICONDIR header: 6 bytes (idReserved=0, idType=1, idCount=N)
     * - ICONDIRENTRY list: N x 16 bytes
     * - Image payloads: Raw PNG byte streams
     * All multi-byte integers are Little-Endian.
     */
    private static void writeWindowsIco(Path outputPath, int[] sizes, byte[][] pngData) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(outputPath.toFile());
             BufferedOutputStream bos = new BufferedOutputStream(fos)) {

            int count = sizes.length;

            // 1. ICONDIR Header (6 bytes)
            writeWordLE(bos, 0);     // Reserved (must be 0)
            writeWordLE(bos, 1);     // Image type: 1 = ICO
            writeWordLE(bos, count); // Number of images

            // Calculate starting offset for image data.
            // Header is 6 bytes + (count * 16 bytes directory entry)
            int currentOffset = 6 + (count * 16);

            // 2. Write ICONDIRENTRY for each image
            for (int i = 0; i < count; i++) {
                int size = sizes[i];
                int width = (size >= 256) ? 0 : size;
                int height = (size >= 256) ? 0 : size;
                int dataLen = pngData[i].length;

                bos.write(width);           // bWidth
                bos.write(height);          // bHeight
                bos.write(0);               // bColorCount (0 if >= 256 colors)
                bos.write(0);               // bReserved (must be 0)
                writeWordLE(bos, 1);        // wPlanes (Color planes = 1)
                writeWordLE(bos, 32);       // wBitCount (32-bit ARGB)
                writeDwordLE(bos, dataLen); // dwBytesInRes
                writeDwordLE(bos, currentOffset); // dwImageOffset

                currentOffset += dataLen;
            }

            // 3. Write raw image byte streams
            for (int i = 0; i < count; i++) {
                bos.write(pngData[i]);
            }

            bos.flush();
        }
    }

    private static void writeWordLE(OutputStream out, int value) throws IOException {
        out.write(value & 0xFF);
        out.write((value >> 8) & 0xFF);
    }

    private static void writeDwordLE(OutputStream out, int value) throws IOException {
        out.write(value & 0xFF);
        out.write((value >> 8) & 0xFF);
        out.write((value >> 16) & 0xFF);
        out.write((value >> 24) & 0xFF);
    }
}
