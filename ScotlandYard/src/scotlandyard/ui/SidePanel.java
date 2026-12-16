package scotlandyard.ui;

import scotlandyard.model.Detective;
import scotlandyard.model.GameEngine;
import scotlandyard.model.JournalEntry;
import scotlandyard.model.MrX;
import scotlandyard.model.Transport;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/** Правая панель: раунд, билеты детектива и журнал Мистера Икс. */
public class SidePanel extends JPanel {

    private final GameEngine engine;
    private final BoardView boardView;

    private final JLabel roundLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();
    private final JLabel mrxLabel = new JLabel();
    private final JTextArea journalArea = new JTextArea(14, 28);

    private final JToggleButton taxiButton = new JToggleButton();
    private final JToggleButton busButton = new JToggleButton();
    private final JToggleButton metroButton = new JToggleButton();

    private final JButton newGameButton = new JButton("Новая игра");

    private final JToggleButton[] transportButtons = {taxiButton, busButton, metroButton};
    private final Transport[] transports = {Transport.TAXI, Transport.BUS, Transport.UNDERGROUND};

    private Runnable onNewGame = () -> { };

    public SidePanel(GameEngine engine, BoardView boardView) {
        this.engine = engine;
        this.boardView = boardView;

        setLayout(new BorderLayout(0, 10));
        setBackground(new Color(0xEEF1F7));
        setBorder(new EmptyBorder(4, 12, 4, 4));
        setPreferredSize(new Dimension(380, 600));

        roundLabel.setFont(new Font("Arial", Font.BOLD, 15));
        statusLabel.setFont(new Font("Arial", Font.BOLD, 13));
        mrxLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        mrxLabel.setForeground(new Color(0x55606E));

        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < transportButtons.length; i++) {
            JToggleButton button = transportButtons[i];
            Transport transport = transports[i];

            button.setFocusable(false);
            button.setFont(new Font("Arial", Font.PLAIN, 13));
            button.addActionListener(event -> boardView.setSelected(transport));
            group.add(button);
        }

        JPanel tickets = new JPanel(new GridLayout(3, 1, 0, 6));
        tickets.setOpaque(false);
        for (JToggleButton button : transportButtons) {
            tickets.add(button);
        }

        JPanel top = new JPanel(new GridLayout(0, 1, 0, 6));
        top.setOpaque(false);
        top.add(roundLabel);
        top.add(statusLabel);
        top.add(new JLabel("Билеты текущего детектива:"));
        top.add(tickets);
        top.add(mrxLabel);

        journalArea.setEditable(false);
        journalArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane journal = new JScrollPane(journalArea);
        journal.setBorder(BorderFactory.createTitledBorder("Журнал Мистера Икс"));

        newGameButton.setFocusable(false);
        newGameButton.addActionListener(event -> onNewGame.run());

        add(top, BorderLayout.NORTH);
        add(journal, BorderLayout.CENTER);
        add(newGameButton, BorderLayout.SOUTH);
    }

    public void setOnNewGame(Runnable onNewGame) {
        this.onNewGame = onNewGame;
    }

    /** Обновляет все подписи по текущему состоянию движка. */
    public void refresh() {
        roundLabel.setText("Раунд " + engine.round() + " из " + GameEngine.TOTAL_ROUNDS);

        Detective detective = engine.currentDetective();

        if (engine.isOver()) {
            statusLabel.setText(engine.resultText());
            statusLabel.setForeground(new Color(0xC0392B));
            disableTickets();
        } else if (engine.phase() == GameEngine.Phase.MRX) {
            statusLabel.setText("Мистер Икс делает ход...");
            statusLabel.setForeground(new Color(0x55606E));
            disableTickets();
        } else if (detective != null) {
            statusLabel.setText("Ход: " + detective.getName());
            statusLabel.setForeground(new Color(0x2F6FED));
            updateTickets(detective);
        }

        updateJournal();
        updateMrXInfo();
    }

    private void disableTickets() {
        for (JToggleButton button : transportButtons) {
            button.setEnabled(false);
        }
        boardView.setSelected(null);
    }

    private void updateTickets(Detective detective) {
        for (int i = 0; i < transportButtons.length; i++) {
            Transport transport = transports[i];
            JToggleButton button = transportButtons[i];

            button.setText(transport.title() + " (" + detective.tickets(transport) + ")");
            button.setEnabled(detective.hasTicket(transport)
                    && !engine.legalTargets(detective, transport).isEmpty());
        }

        boolean currentIsUsable = false;
        for (int i = 0; i < transportButtons.length; i++) {
            if (transportButtons[i].isSelected() && transportButtons[i].isEnabled()) {
                currentIsUsable = true;
                boardView.setSelected(transports[i]);
            }
        }

        if (!currentIsUsable) {
            boardView.setSelected(null);
            for (int i = 0; i < transportButtons.length; i++) {
                if (transportButtons[i].isEnabled()) {
                    transportButtons[i].setSelected(true);
                    boardView.setSelected(transports[i]);
                    return;
                }
            }
        }
    }

    private void updateJournal() {
        StringBuilder text = new StringBuilder();

        for (JournalEntry entry : engine.mrX().journal()) {
            text.append("Ход ").append(entry.round()).append(": ").append(entry.transport().title());
            if (entry.black()) {
                text.append(" (чёрный)");
            }
            if (entry.reveal()) {
                text.append(" → остановка ").append(entry.station().number());
            }
            text.append('\n');
        }

        if (text.length() == 0) {
            text.append("Пока ходов нет");
        }

        journalArea.setText(text.toString());
        journalArea.setCaretPosition(journalArea.getDocument().getLength());
    }

    private void updateMrXInfo() {
        MrX mrX = engine.mrX();
        mrxLabel.setText(String.format(
                "Мистер Икс: такси %d, автобус %d, метро %d, чёрных %d, двойных %d",
                mrX.tickets(Transport.TAXI), mrX.tickets(Transport.BUS), mrX.tickets(Transport.UNDERGROUND),
                mrX.blackTickets(), mrX.doubleCards()));
    }
}
