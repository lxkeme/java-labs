package scotlandyard.ui;

import scotlandyard.model.Board;
import scotlandyard.model.Detective;
import scotlandyard.model.GameEngine;
import scotlandyard.model.Station;
import scotlandyard.model.Transport;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Игровое поле: связи между остановками, фишки и подсветка доступных ходов.
 *
 * Панель ничего не решает сама - по клику она лишь просит движок
 * сделать ход, а движок проверяет правила.
 */
public class BoardView extends JPanel {

    private static final int RADIUS = 16;
    private static final int CLICK_RADIUS = 24;

    private static final Color TAXI_COLOR = new Color(0xC3CAD6);
    private static final Color BUS_COLOR = new Color(0x0E9AA7);
    private static final Color UNDERGROUND_COLOR = new Color(0xE8871E);
    private static final Color FERRY_COLOR = new Color(0x2E6BE6);
    private static final Color TARGET_COLOR = new Color(0x22A06B);

    private static final Color[] DETECTIVE_COLORS = {
            new Color(0xD94343), new Color(0x2F6FED),
            new Color(0x2FA84F), new Color(0x8B4FD9)
    };

    private final GameEngine engine;
    private Transport selected;
    private Runnable onMove = () -> { };

    public BoardView(GameEngine engine) {
        this.engine = engine;
        setBackground(new Color(0xF8FAFD));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                click(event.getX(), event.getY());
            }
        });
    }

    public void setSelected(Transport transport) {
        this.selected = transport;
        repaint();
    }

    public void setOnMove(Runnable onMove) {
        this.onMove = onMove;
    }

    private void click(int x, int y) {
        if (selected == null || engine.phase() != GameEngine.Phase.DETECTIVES) {
            return;
        }
        Station station = stationAt(x, y);
        if (station != null && engine.moveDetective(selected, station)) {
            onMove.run();
        }
    }

    private Station stationAt(int x, int y) {
        Station best = null;
        double bestDistance = CLICK_RADIUS;

        for (Station station : engine.board().allStations()) {
            double distance = Math.hypot(station.x() - x, station.y() - y);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = station;
            }
        }
        return best;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);

        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawLinks(g);
        drawTargets(g);
        drawStations(g);
        drawPlayers(g);
        drawLegend(g);

        g.dispose();
    }

    /** Рисует связь между остановками, каждую пару ровно один раз. */
    private void drawLinks(Graphics2D g) {
        Board board = engine.board();
        Set<String> drawn = new HashSet<>();

        for (Station station : board.allStations()) {
            for (Transport transport : Transport.values()) {
                for (Station neighbour : station.neighbours(transport)) {
                    String key = Math.min(station.number(), neighbour.number()) + "-"
                            + Math.max(station.number(), neighbour.number()) + "-" + transport;
                    if (!drawn.add(key)) {
                        continue;
                    }
                    styleFor(g, transport);
                    g.drawLine(station.x(), station.y(), neighbour.x(), neighbour.y());
                }
            }
        }
    }

    private void styleFor(Graphics2D g, Transport transport) {
        switch (transport) {
            case TAXI -> {
                g.setColor(TAXI_COLOR);
                g.setStroke(new BasicStroke(1.2f));
            }
            case BUS -> {
                g.setColor(BUS_COLOR);
                g.setStroke(new BasicStroke(2.4f));
            }
            case UNDERGROUND -> {
                g.setColor(UNDERGROUND_COLOR);
                g.setStroke(new BasicStroke(3f));
            }
            case FERRY -> {
                g.setColor(FERRY_COLOR);
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        1f, new float[]{6f, 6f}, 0f));
            }
        }
    }

    /** Подсвечивает остановки, куда может пойти текущий детектив выбранным транспортом. */
    private void drawTargets(Graphics2D g) {
        if (engine.phase() != GameEngine.Phase.DETECTIVES || selected == null) {
            return;
        }
        Detective detective = engine.currentDetective();
        if (detective == null) {
            return;
        }

        List<Station> targets = engine.legalTargets(detective, selected);
        g.setColor(TARGET_COLOR);
        g.setStroke(new BasicStroke(2.5f));
        for (Station station : targets) {
            g.drawOval(station.x() - RADIUS - 5, station.y() - RADIUS - 5,
                    (RADIUS + 5) * 2, (RADIUS + 5) * 2);
        }
    }

    private void drawStations(Graphics2D g) {
        g.setFont(new Font("Arial", Font.BOLD, 10));

        for (Station station : engine.board().allStations()) {
            g.setColor(Color.WHITE);
            g.fillOval(station.x() - RADIUS, station.y() - RADIUS, RADIUS * 2, RADIUS * 2);
            g.setColor(new Color(0x33404F));
            g.setStroke(new BasicStroke(1.4f));
            g.drawOval(station.x() - RADIUS, station.y() - RADIUS, RADIUS * 2, RADIUS * 2);

            String number = String.valueOf(station.number());
            FontMetrics fm = g.getFontMetrics();
            g.setColor(new Color(0x33404F));
            g.drawString(number, station.x() - fm.stringWidth(number) / 2, station.y() + 4);
        }
    }

    private void drawPlayers(Graphics2D g) {
        for (Detective detective : engine.detectives()) {
            Station station = detective.getStation();
            g.setColor(DETECTIVE_COLORS[detective.colourIndex() % DETECTIVE_COLORS.length]);
            g.fillOval(station.x() - 9, station.y() - 9, 18, 18);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(1.5f));
            g.drawOval(station.x() - 9, station.y() - 9, 18, 18);
        }

        // Мистер Икс виден только в ходы раскрытия и в конце партии
        if (engine.mrX().isVisible()) {
            Station station = engine.mrX().getStation();
            g.setColor(Color.BLACK);
            g.fillOval(station.x() - 10, station.y() - 10, 20, 20);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 12));
            g.drawString("X", station.x() - 4, station.y() + 5);
        }
    }

    private void drawLegend(Graphics2D g) {
        int y = getHeight() - 18;
        int x = 20;

        x = legend(g, x, y, TAXI_COLOR, 1.2f, "такси");
        x = legend(g, x, y, BUS_COLOR, 2.4f, "автобус");
        x = legend(g, x, y, UNDERGROUND_COLOR, 3f, "метро");

        g.setColor(FERRY_COLOR);
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1f, new float[]{6f, 6f}, 0f));
        g.drawLine(x, y, x + 30, y);
        g.setColor(new Color(0x33404F));
        g.setFont(new Font("Arial", Font.PLAIN, 11));
        g.drawString("паром (только Мистер Икс)", x + 36, y + 4);
    }

    private int legend(Graphics2D g, int x, int y, Color color, float width, String text) {
        g.setColor(color);
        g.setStroke(new BasicStroke(width));
        g.drawLine(x, y, x + 30, y);

        g.setColor(new Color(0x33404F));
        g.setFont(new Font("Arial", Font.PLAIN, 11));
        g.drawString(text, x + 36, y + 4);

        return x + 36 + g.getFontMetrics().stringWidth(text) + 22;
    }
}
