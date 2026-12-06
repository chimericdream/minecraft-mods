import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Draws the UV templates for the pillager skins. Run it from this folder with {@code java MakeUvTemplates.java}.
 *
 * <p>It writes four files:
 * <ul>
 *   <li>{@code pillager-base-template.png} and {@code pillager-overlay-template.png}: 1536 px wide, with every
 *       face labeled and a legend. Use these as a reference.</li>
 *   <li>{@code pillager-base-template-64.png} and {@code pillager-overlay-template-64.png}: 64 x 64 px, with a
 *       color for each kind of face and no text. Use these as a layer under or over your own skin.</li>
 * </ul>
 *
 * <p>The boxes below must match the boxes in {@code IllagerModel} (base) and {@code PillagerOverlayModel}
 * (overlay). Change both when you change one.
 */
public class MakeUvTemplates {
    private static final int SCALE = 16;
    private static final int LEGEND_WIDTH = 512;

    // A box in the model: where its texture starts (u, v), and its size in pixels (w wide, h high, d deep).
    private record Box(int id, String name, String note, int u, int v, int w, int h, int d) {
    }

    // Order of the faces in the unfolded box, as the player sees the character from the front.
    private static final String[] FACES = {"top", "bottom", "right", "front", "left", "back"};
    private static final Color[] COLORS = {
        new Color(0x8E, 0xCA, 0xE6), // top
        new Color(0x21, 0x9E, 0xBC), // bottom
        new Color(0xFF, 0xB7, 0x03), // right side of the character
        new Color(0x90, 0xBE, 0x6D), // front
        new Color(0xF9, 0x84, 0x4A), // left side of the character
        new Color(0xCD, 0xB4, 0xDB)  // back
    };

    private static final List<Box> BASE = List.of(
        new Box(1, "head", "", 0, 0, 8, 10, 8),
        new Box(2, "nose", "", 24, 0, 2, 4, 2),
        new Box(3, "hat", "hidden on a normal pillager; the overlay hat replaces it", 32, 0, 8, 12, 8),
        new Box(4, "legs", "right leg; the left leg uses the same pixels, mirrored", 0, 22, 4, 12, 4),
        new Box(5, "body", "", 16, 20, 8, 12, 6),
        new Box(6, "shoulder", "crossed arms; both shoulders use these pixels", 44, 22, 4, 8, 4),
        new Box(7, "arms bar", "crossed arms", 40, 38, 8, 4, 4),
        new Box(8, "right arm", "the left arm uses the same pixels, mirrored", 40, 46, 4, 12, 4),
        new Box(9, "long coat", "grows 0.5 px; leave it clear if the skin has no long coat", 0, 38, 8, 20, 6)
    );

    private static final List<Box> OVERLAY = List.of(
        new Box(1, "hat", "grows 0.3 px", 0, 0, 8, 10, 8),
        new Box(2, "jacket", "grows 0.6 px, over the long coat", 32, 0, 8, 12, 6),
        new Box(3, "right sleeve", "grows 0.1 px", 0, 18, 4, 12, 4),
        new Box(4, "left sleeve", "grows 0.1 px", 16, 18, 4, 12, 4),
        new Box(5, "right trousers", "grows 0.1 px", 32, 18, 4, 12, 4),
        new Box(6, "left trousers", "grows 0.1 px", 48, 18, 4, 12, 4),
        new Box(7, "quiver", "quarrelwright only", 0, 34, 4, 10, 3),
        new Box(8, "arrows", "quarrelwright only", 16, 34, 3, 6, 1)
    );

    public static void main(String[] args) throws IOException {
        write("pillager-base-template", BASE, "Pillager base skin (vanilla layout)");
        write("pillager-overlay-template", OVERLAY, "Pillager merchant overlay");
        System.out.println("Done.");
    }

    private static void write(String name, List<Box> boxes, String title) throws IOException {
        ImageIO.write(small(boxes), "png", new File(name + "-64.png"));
        ImageIO.write(large(boxes, title), "png", new File(name + ".png"));
    }

    // The rectangle of one face, in texture pixels: {x, y, width, height}.
    private static int[] face(Box b, int index) {
        return switch (index) {
            case 0 -> new int[] {b.u + b.d, b.v, b.w, b.d};
            case 1 -> new int[] {b.u + b.d + b.w, b.v, b.w, b.d};
            case 2 -> new int[] {b.u, b.v + b.d, b.d, b.h};
            case 3 -> new int[] {b.u + b.d, b.v + b.d, b.w, b.h};
            case 4 -> new int[] {b.u + b.d + b.w, b.v + b.d, b.d, b.h};
            default -> new int[] {b.u + 2 * b.d + b.w, b.v + b.d, b.w, b.h};
        };
    }

    private static BufferedImage small(List<Box> boxes) {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        for (Box b : boxes) {
            for (int i = 0; i < FACES.length; i++) {
                int[] r = face(b, i);
                for (int x = r[0]; x < r[0] + r[2]; x++) {
                    for (int y = r[1]; y < r[1] + r[3]; y++) {
                        image.setRGB(x, y, COLORS[i].getRGB());
                    }
                }
            }
        }
        return image;
    }

    private static BufferedImage large(List<Box> boxes, String title) {
        int size = 64 * SCALE;
        BufferedImage image = new BufferedImage(size + LEGEND_WIDTH, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(new Color(0x2B, 0x2D, 0x31));
        g.fillRect(0, 0, size + LEGEND_WIDTH, size);

        // The texture area, with a pixel grid.
        g.setColor(new Color(0x3A, 0x3D, 0x42));
        g.fillRect(0, 0, size, size);
        g.setColor(new Color(0x45, 0x48, 0x4E));
        for (int i = 0; i <= 64; i++) {
            g.drawLine(i * SCALE, 0, i * SCALE, size);
            g.drawLine(0, i * SCALE, size, i * SCALE);
        }

        for (Box b : boxes) {
            for (int i = 0; i < FACES.length; i++) {
                int[] r = face(b, i);
                int x = r[0] * SCALE;
                int y = r[1] * SCALE;
                int w = r[2] * SCALE;
                int h = r[3] * SCALE;
                g.setColor(COLORS[i]);
                g.fillRect(x, y, w, h);
                g.setColor(new Color(0x20, 0x20, 0x20));
                g.setStroke(new BasicStroke(2));
                g.drawRect(x, y, w, h);

                // Face name, and the number of the box.
                String label = FACES[i].toUpperCase() + "  " + b.id;
                int fontSize = Math.max(9, Math.min(20, w / 5));
                g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
                FontMetrics fm = g.getFontMetrics();
                if (fm.stringWidth(label) > w - 4) {
                    label = String.valueOf(b.id);
                }
                g.setColor(new Color(0x10, 0x10, 0x10));
                g.drawString(label, x + (w - fm.stringWidth(label)) / 2, y + (h + fm.getAscent() - fm.getDescent()) / 2);
            }
        }

        // The legend.
        int lx = size + 24;
        int ly = 48;
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 26));
        g.drawString(title, lx, ly);
        ly += 22;
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.setColor(new Color(0xBB, 0xBB, 0xBB));
        g.drawString("Texture size 64 x 64. One grid square is one pixel.", lx, ly += 28);

        ly += 20;
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        for (int i = 0; i < FACES.length; i++) {
            g.setColor(COLORS[i]);
            g.fillRect(lx, ly - 14, 22, 22);
            g.setColor(Color.WHITE);
            g.drawString(FACES[i] + (i == 2 ? " (right side of the character)" : i == 4 ? " (left side of the character)" : ""), lx + 34, ly + 3);
            ly += 30;
        }

        ly += 24;
        for (Box b : boxes) {
            g.setFont(new Font("SansSerif", Font.BOLD, 17));
            g.setColor(Color.WHITE);
            g.drawString(b.id + "  " + b.name + "   " + (2 * (b.d + b.w)) + " x " + (b.d + b.h) + " px at (" + b.u + ", " + b.v + ")", lx, ly);
            ly += 22;
            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g.setColor(new Color(0xBB, 0xBB, 0xBB));
            g.drawString("box " + b.w + " x " + b.h + " x " + b.d + (b.note.isEmpty() ? "" : "; " + b.note), lx, ly);
            ly += 30;
        }

        g.dispose();
        return image;
    }
}
