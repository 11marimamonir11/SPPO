package client.gui;

import common.model.HumanBeing;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class VisualizationPanel extends JPanel {
    private List<HumanBeing> elements = new ArrayList<>();
    private final Map<String, Color> ownerColors = new ConcurrentHashMap<>();
    private final Map<Integer, Double> scaleAnimationFactors = new ConcurrentHashMap<>();
    private Consumer<HumanBeing> clickCallback;

    // Pulse animation variable
    private double pulseAngle = 0.0;

    public VisualizationPanel() {
        setBackground(Color.DARK_GRAY);

        // High-Performance Animation Timer (approx 60 FPS)
        javax.swing.Timer timer = new javax.swing.Timer(16, e -> {
            // 1. Advance entry pop-in animations
            for (Integer id : scaleAnimationFactors.keySet()) {
                double factor = scaleAnimationFactors.get(id);
                if (factor < 1.0) {
                    scaleAnimationFactors.put(id, Math.min(1.0, factor + 0.05));
                }
            }

            // 2. Advance continuous breathing (pulsating) angle
            pulseAngle += 0.05;
            if (pulseAngle > 2 * Math.PI) {
                pulseAngle -= 2 * Math.PI;
            }

            repaint(); // Always repaint to keep continuous breathing moving
        });
        timer.start();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (clickCallback == null) return;
                HumanBeing clicked = findClickedObject(e.getX(), e.getY());
                if (clicked != null) {
                    clickCallback.accept(clicked);
                }
            }
        });
    }

    // Force restart the entry animation when the user opens the tab
    public void triggerEntryAnimation() {
        for (Integer id : scaleAnimationFactors.keySet()) {
            scaleAnimationFactors.put(id, 0.0);
        }
        repaint();
    }

    // Use hb.owner() instead of hb.name()
    public void setElements(List<HumanBeing> elements) {
        this.elements = elements;
        for (HumanBeing hb : elements) {
            // Now colors are assigned per USER, not per OBJECT name
            ownerColors.computeIfAbsent(hb.owner(), k -> generateDistinctColor());
            scaleAnimationFactors.computeIfAbsent(hb.id(), id -> 0.0);
        }
        repaint();
    }

    public void setOnClickCallback(Consumer<HumanBeing> callback) {
        this.clickCallback = callback;
    }

    private Color generateDistinctColor() {
        // Uses golden ratio spacing to distribute colors evenly across the wheel
        float goldenRatioConjugate = 0.618033988749895f;
        float hue = (ownerColors.size() * goldenRatioConjugate) % 1.0f;

        // Saturation at 0.8 and Brightness at 0.9 yields vibrant, clear colors
        return Color.getHSBColor(hue, 0.8f, 0.9f);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;

        // Continuous breathing scale factor (gently pulsates size by +/- 10%)
        double breathingFactor = 1.0 + 0.10 * Math.sin(pulseAngle);

        for (HumanBeing hb : elements) {
            Color color = ownerColors.getOrDefault(hb.owner(), Color.LIGHT_GRAY);
            double entryFactor = scaleAnimationFactors.getOrDefault(hb.id(), 1.0);

            // Positioning relative to center
            int x = centerX + hb.coordinates().x();
            int y = centerY - hb.coordinates().y();

            // Total size combines base size, entry growth, and breathing pulse
            int baseSize = Math.max(25, Math.min(80, (int) Math.abs(hb.impactSpeed())));
            int animatedSize = (int) (baseSize * entryFactor * breathingFactor);

            g2.setColor(color);
            g2.fillOval(x - animatedSize / 2, y - animatedSize / 2, animatedSize, animatedSize);
            g2.setColor(Color.WHITE);
            g2.drawOval(x - animatedSize / 2, y - animatedSize / 2, animatedSize, animatedSize);

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString(hb.name() + " (ID:" + hb.id() + ") [" + hb.owner() + "]", x - animatedSize / 2, y + animatedSize / 2 + 13);
        }
    }

    private HumanBeing findClickedObject(int mouseX, int mouseY) {
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        double breathingFactor = 1.0 + 0.10 * Math.sin(pulseAngle);

        for (HumanBeing hb : elements) {
            int x = centerX + hb.coordinates().x();
            int y = centerY - hb.coordinates().y();
            int baseSize = Math.max(25, Math.min(80, (int) Math.abs(hb.impactSpeed())));
            int size = (int) (baseSize * breathingFactor);

            if (mouseX >= (x - size / 2) && mouseX <= (x + size / 2) &&
                    mouseY >= (y - size / 2) && mouseY <= (y + size / 2)) {
                return hb;
            }
        }
        return null;
    }
}
