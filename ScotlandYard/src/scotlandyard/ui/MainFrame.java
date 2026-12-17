package scotlandyard.ui;

import scotlandyard.model.Board;
import scotlandyard.model.BoardFactory;
import scotlandyard.model.GameEngine;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.util.Random;

/**
 * Главное окно и ход игры.
 *
 * Детективами управляет человек: выбирает транспорт и кликает по остановке.
 * Мистер Икс ходит сам (MrXBrain) с небольшой задержкой, чтобы журнал
 * успевал обновиться.
 */
public class MainFrame extends JFrame {

    private static final int DETECTIVES = 3;
    private static final int MRX_DELAY_MS = 900;

    private final Random random = new Random();
    private final Timer mrXTimer;
    private final Board board;

    private GameEngine engine;
    private BoardView boardView;
    private SidePanel sidePanel;

    public MainFrame() {
        this(BoardFactory.create());
    }

    /**
     * Окно с заданным полем: чтобы сыграть на другой карте, достаточно
     * передать сюда свой Board - код окна менять не нужно.
     */
    public MainFrame(Board board) {
        super("Scotland Yard - Преступник и детективы");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 720);
        setLocationRelativeTo(null);
        this.board = board;

        mrXTimer = new Timer(MRX_DELAY_MS, event -> runMrXTurn());
        mrXTimer.setRepeats(false);

        startNewGame();
        setVisible(true);
    }

    private void startNewGame() {
        engine = GameEngine.newGame(board, DETECTIVES, random);

        boardView = new BoardView(engine);
        sidePanel = new SidePanel(engine, boardView);
        boardView.setOnMove(this::afterDetectiveMove);
        sidePanel.setOnNewGame(this::startNewGame);

        JPanel root = new JPanel(new BorderLayout(14, 0));
        root.setBackground(new Color(0xEEF1F7));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.add(boardView, BorderLayout.CENTER);
        root.add(sidePanel, BorderLayout.EAST);

        setContentPane(root);
        revalidate();
        repaint();

        sidePanel.refresh();
        mrXTimer.restart();
    }

    private void runMrXTurn() {
        if (engine.phase() != GameEngine.Phase.MRX) {
            return;
        }

        engine.performMrXTurn();
        passStuckDetectives();
        sidePanel.refresh();
        boardView.repaint();

        if (engine.phase() == GameEngine.Phase.MRX) {
            mrXTimer.restart();
        }
    }

    private void afterDetectiveMove() {
        passStuckDetectives();
        sidePanel.refresh();
        boardView.repaint();

        if (engine.phase() == GameEngine.Phase.MRX) {
            mrXTimer.restart();
        }
    }

    /** Пропускает детективов, которым некуда идти. */
    private void passStuckDetectives() {
        while (engine.skipStuckDetective()) {
            // каждый вызов передаёт ход следующему детективу
        }
    }
}
