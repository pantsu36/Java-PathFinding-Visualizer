import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class CompetitionPanel
        extends JPanel
        implements MouseListener, MouseMotionListener {

    private static final int OUTSIDE = -2;
    private static final int WALL = -1;
    private static final int NEUTRAL = 0;

    private static final int ROWS = 25;
    private static final int COLS = 40;
    private static final int CELL_SIZE = 25;

    private final int[][] board =
            new int[ROWS][COLS];

    private final int[][] directions = {
            {1, 0},
            {-1, 0},
            {0, 1},
            {0, -1}
    };

    private final String[] algorithmNames = {
            "BFS",
            "DFS",
            "Dijkstra",
            "A*",
            "Greedy Best-First"
    };

    private final Color[] playerColors = {
            new Color(65, 105, 225),
            new Color(220, 70, 70),
            new Color(46, 160, 90),
            new Color(160, 90, 210),
            new Color(235, 150, 45)
    };

    private final JComboBox<String> arenaBox =
            new JComboBox<>(
                    new String[]{
                            "Square 1v1",
                            "Pentagon 5-way"
                    }
            );

    @SuppressWarnings("unchecked")
    private final JComboBox<String>[] algorithmBoxes =
            (JComboBox<String>[])
                    new JComboBox<?>[5];

    private final JLabel[] playerLabels =
            new JLabel[5];

    private final JLabel[] scoreLabels =
            new JLabel[5];

    private final Point[] startPositions =
            new Point[5];

    private final JButton startButton =
            new JButton("Start Competition");

    private final JButton resetButton =
            new JButton("Reset Territory");

    private final JButton clearWallsButton =
            new JButton("Clear Walls");

    private final JSlider speedSlider =
            new JSlider(1, 40, 18);

    private final JLabel statusLabel =
            new JLabel(
                    "Drag the player markers to choose starting positions."
            );

    private final ArenaCanvas canvas =
            new ArenaCanvas();

    private Polygon pentagon;

    private List<CompetitorState> competitors =
            new ArrayList<>();

    private Timer competitionTimer;

    private int competitorCount = 2;
    private int animationDelay = 23;
    private int draggingPlayer = -1;

    private boolean erasing;
    private boolean running;
    private boolean territoryExists;

    private long roundNumber;

    public CompetitionPanel() {

        setLayout(
                new BorderLayout()
        );

        JPanel topRow =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                7
                        )
                );

        topRow.add(
                new JLabel("Arena:")
        );

        topRow.add(arenaBox);

        topRow.add(startButton);

        topRow.add(resetButton);

        topRow.add(clearWallsButton);

        topRow.add(
                new JLabel("Speed:")
        );

        speedSlider.setPreferredSize(
                new Dimension(
                        120,
                        35
                )
        );

        topRow.add(speedSlider);

        JPanel playerRow =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                8,
                                5
                        )
                );

        for (int i = 0; i < 5; i++) {

            int playerIndex = i;

            playerLabels[i] =
                    new JLabel(
                            "P" + (i + 1) + ":"
                    );

            playerLabels[i].setForeground(
                    playerColors[i].darker()
            );

            algorithmBoxes[i] =
                    new JComboBox<>(
                            algorithmNames
                    );

            algorithmBoxes[i].setSelectedIndex(i);

            algorithmBoxes[i].setPreferredSize(
                    new Dimension(
                            135,
                            28
                    )
            );

            scoreLabels[i] =
                    new JLabel("0");

            scoreLabels[i].setPreferredSize(
                    new Dimension(
                            28,
                            28
                    )
            );

            scoreLabels[i].setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            playerRow.add(
                    playerLabels[i]
            );

            playerRow.add(
                    algorithmBoxes[i]
            );

            playerRow.add(
                    scoreLabels[i]
            );

            algorithmBoxes[i].addActionListener(
                    e -> {

                        if (
                                territoryExists &&
                                !running &&
                                playerIndex < competitorCount
                        ) {

                            resetTerritory();
                        }
                    }
            );
        }

        JPanel controls =
                new JPanel();

        controls.setLayout(
                new BoxLayout(
                        controls,
                        BoxLayout.Y_AXIS
                )
        );

        controls.add(topRow);

        controls.add(playerRow);

        JPanel bottom =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                8,
                                6
                        )
                );

        bottom.add(statusLabel);

        add(
                controls,
                BorderLayout.NORTH
        );

        add(
                canvas,
                BorderLayout.CENTER
        );

        add(
                bottom,
                BorderLayout.SOUTH
        );

        canvas.addMouseListener(this);

        canvas.addMouseMotionListener(this);

        arenaBox.addActionListener(
                e -> configureArena()
        );

        startButton.addActionListener(
                e -> startCompetition()
        );

        resetButton.addActionListener(
                e -> resetTerritory()
        );

        clearWallsButton.addActionListener(
                e -> clearWalls()
        );

        speedSlider.addChangeListener(
                e -> {

                    animationDelay =
                            Math.max(
                                    1,
                                    41 - speedSlider.getValue()
                            );

                    if (competitionTimer != null) {

                        competitionTimer.setDelay(
                                animationDelay
                        );
                    }
                }
        );

        configureArena();
    }

    private class ArenaCanvas
            extends JPanel {

        ArenaCanvas() {

            setPreferredSize(
                    new Dimension(
                            COLS * CELL_SIZE,
                            ROWS * CELL_SIZE
                    )
            );

            setBackground(
                    new Color(
                            238,
                            238,
                            238
                    )
            );
        }

        @Override
        protected void paintComponent(
                Graphics g
        ) {

            super.paintComponent(g);

            for (
                    int row = 0;
                    row < ROWS;
                    row++
            ) {

                for (
                        int col = 0;
                        col < COLS;
                        col++
                ) {

                    int x =
                            col * CELL_SIZE;

                    int y =
                            row * CELL_SIZE;

                    int value =
                            board[row][col];

                    if (value == OUTSIDE) {

                        g.setColor(
                                new Color(
                                        230,
                                        230,
                                        230
                                )
                        );

                        g.fillRect(
                                x,
                                y,
                                CELL_SIZE,
                                CELL_SIZE
                        );

                        continue;
                    }

                    if (value == WALL) {

                        g.setColor(
                                new Color(
                                        45,
                                        45,
                                        45
                                )
                        );

                    } else if (
                            value > 0 &&
                            value <= 5
                    ) {

                        g.setColor(
                                playerColors[
                                        value - 1
                                        ]
                        );

                    } else {

                        g.setColor(
                                Color.WHITE
                        );
                    }

                    g.fillRect(
                            x,
                            y,
                            CELL_SIZE,
                            CELL_SIZE
                    );

                    g.setColor(
                            new Color(
                                    215,
                                    215,
                                    215
                            )
                    );

                    g.drawRect(
                            x,
                            y,
                            CELL_SIZE,
                            CELL_SIZE
                    );
                }
            }

            Graphics2D g2 =
                    (Graphics2D)
                            g.create();

            g2.setStroke(
                    new BasicStroke(3f)
            );

            g2.setColor(
                    new Color(
                            70,
                            70,
                            70
                    )
            );

            if (competitorCount == 5) {

                g2.drawPolygon(
                        pentagon
                );

            } else {

                g2.drawRect(
                        1,
                        1,
                        COLS * CELL_SIZE - 3,
                        ROWS * CELL_SIZE - 3
                );
            }

            for (
                    int i = 0;
                    i < competitorCount;
                    i++
            ) {

                Point p =
                        startPositions[i];

                if (p == null) {
                    continue;
                }

                int x =
                        p.x * CELL_SIZE;

                int y =
                        p.y * CELL_SIZE;

                g2.setColor(
                        Color.WHITE
                );

                g2.fillOval(
                        x + 4,
                        y + 4,
                        CELL_SIZE - 8,
                        CELL_SIZE - 8
                );

                g2.setColor(
                        playerColors[i].darker()
                );

                g2.setStroke(
                        new BasicStroke(3f)
                );

                g2.drawOval(
                        x + 4,
                        y + 4,
                        CELL_SIZE - 8,
                        CELL_SIZE - 8
                );

                g2.setFont(
                        g2.getFont()
                                .deriveFont(
                                        Font.BOLD,
                                        11f
                                )
                );

                String text =
                        Integer.toString(
                                i + 1
                        );

                FontMetrics fm =
                        g2.getFontMetrics();

                int textX =
                        x +
                        (
                                CELL_SIZE -
                                fm.stringWidth(text)
                        ) / 2;

                int textY =
                        y +
                        (
                                CELL_SIZE +
                                fm.getAscent() -
                                fm.getDescent()
                        ) / 2;

                g2.drawString(
                        text,
                        textX,
                        textY
                );
            }

            g2.dispose();
        }
    }

    private void configureArena() {

        stopCompetition();

        territoryExists = false;

        roundNumber = 0;

        competitorCount =
                arenaBox.getSelectedIndex() == 0
                        ? 2
                        : 5;

        createPentagon();

        for (
                int row = 0;
                row < ROWS;
                row++
        ) {

            for (
                    int col = 0;
                    col < COLS;
                    col++
            ) {

                if (competitorCount == 5) {

                    int centerX =
                            col * CELL_SIZE +
                            CELL_SIZE / 2;

                    int centerY =
                            row * CELL_SIZE +
                            CELL_SIZE / 2;

                    board[row][col] =
                            pentagon.contains(
                                    centerX,
                                    centerY
                            )
                                    ? NEUTRAL
                                    : OUTSIDE;

                } else {

                    board[row][col] =
                            NEUTRAL;
                }
            }
        }

        if (competitorCount == 2) {

            startPositions[0] =
                    new Point(
                            6,
                            12
                    );

            startPositions[1] =
                    new Point(
                            33,
                            12
                    );

        } else {

            startPositions[0] =
                    new Point(
                            20,
                            3
                    );

            startPositions[1] =
                    new Point(
                            34,
                            10
                    );

            startPositions[2] =
                    new Point(
                            29,
                            21
                    );

            startPositions[3] =
                    new Point(
                            10,
                            21
                    );

            startPositions[4] =
                    new Point(
                            5,
                            10
                    );
        }

        for (
                int i = 0;
                i < 5;
                i++
        ) {

            boolean visible =
                    i < competitorCount;

            playerLabels[i]
                    .setVisible(
                            visible
                    );

            algorithmBoxes[i]
                    .setVisible(
                            visible
                    );

            scoreLabels[i]
                    .setVisible(
                            visible
                    );

            scoreLabels[i]
                    .setText("0");
        }

        if (competitorCount == 2) {

            statusLabel.setText(
                    "Square 1v1: choose two algorithms and drag markers 1 and 2."
            );

        } else {

            statusLabel.setText(
                    "Pentagon 5-way: choose five algorithms and drag markers 1 through 5."
            );
        }

        revalidate();

        canvas.repaint();
    }

    private void createPentagon() {

        int width =
                COLS * CELL_SIZE;

        int height =
                ROWS * CELL_SIZE;

        int[] x = {
                width / 2,
                width - 45,
                width - 205,
                205,
                45
        };

        int[] y = {
                20,
                215,
                height - 28,
                height - 28,
                215
        };

        pentagon =
                new Polygon(
                        x,
                        y,
                        5
                );
    }

    private void startCompetition() {

        if (running) {
            return;
        }

        resetTerritory();

        for (
                int i = 0;
                i < competitorCount;
                i++
        ) {

            Point start =
                    startPositions[i];

            if (
                    start == null ||
                    !isUsableCell(
                            start.x,
                            start.y
                    )
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "Every player must start on an open cell inside the arena.",
                        "Invalid Starting Position",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            for (
                    int j = i + 1;
                    j < competitorCount;
                    j++
            ) {

                if (
                        start.equals(
                                startPositions[j]
                        )
                ) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Two players cannot share the same starting square.",
                            "Invalid Starting Position",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }
            }
        }

        competitors =
                new ArrayList<>();

        Point target =
                findArenaCenterCell();

        for (
                int i = 0;
                i < competitorCount;
                i++
        ) {

            board[
                    startPositions[i].y
                    ][
                    startPositions[i].x
                    ] =
                    i + 1;

            String algorithm =
                    (String)
                            algorithmBoxes[i]
                                    .getSelectedItem();

            CompetitorState competitor =
                    new CompetitorState(
                            i + 1,
                            algorithm,
                            startPositions[i],
                            target
                    );

            competitors.add(
                    competitor
            );

            competitor.initialize();
        }

        territoryExists = true;

        running = true;

        roundNumber = 0;

        statusLabel.setText(
                "Competition running..."
        );

        updateScores();

        canvas.repaint();

        competitionTimer =
                new Timer(
                        animationDelay,
                        e -> competitionStep()
                );

        competitionTimer.start();
    }

    private void competitionStep() {

        Map<
                Point,
                List<Proposal>
                > proposalsByCell =
                new HashMap<>();

        boolean anyFrontier =
                false;

        for (
                CompetitorState competitor
                        : competitors
        ) {

            FrontierNode candidate =
                    competitor.nextCandidate();

            if (candidate != null) {

                anyFrontier = true;

                Point key =
                        new Point(
                                candidate.point
                        );

                proposalsByCell
                        .computeIfAbsent(
                                key,
                                ignored ->
                                        new ArrayList<>()
                        )
                        .add(
                                new Proposal(
                                        competitor,
                                        candidate
                                )
                        );
            }
        }

        if (!anyFrontier) {

            finishCompetition();

            return;
        }

        boolean anyClaim =
                false;

        for (
                Map.Entry<
                        Point,
                        List<Proposal>
                        > entry
                        : proposalsByCell.entrySet()
        ) {

            Point cell =
                    entry.getKey();

            List<Proposal> proposals =
                    entry.getValue();

            if (
                    board[
                            cell.y
                            ][
                            cell.x
                            ] != NEUTRAL
            ) {

                continue;
            }

            Proposal winner;

            if (
                    proposals.size() == 1
            ) {

                winner =
                        proposals.get(0);

            } else {

                int offset =
                        (int)
                                (
                                        (
                                                roundNumber +
                                                cell.x +
                                                cell.y
                                        )
                                        % competitorCount
                                );

                winner =
                        proposals
                                .stream()
                                .min(
                                        Comparator
                                                .comparingInt(
                                                        p ->
                                                                cyclicRank(
                                                                        p.competitor.id - 1,
                                                                        offset
                                                                )
                                                )
                                )
                                .orElse(
                                        proposals.get(0)
                                );
            }

            board[
                    cell.y
                    ][
                    cell.x
                    ] =
                    winner.competitor.id;

            winner.competitor
                    .afterClaim(
                            winner.node
                    );

            anyClaim = true;
        }

        roundNumber++;

        updateScores();

        canvas.repaint();

        if (
                !anyClaim &&
                competitors
                        .stream()
                        .allMatch(
                                CompetitorState::isEmpty
                        )
        ) {

            finishCompetition();
        }
    }

    private int cyclicRank(
            int playerIndex,
            int offset
    ) {

        return Math.floorMod(
                playerIndex - offset,
                competitorCount
        );
    }

    private void finishCompetition() {

        stopCompetition();

        updateScores();

        int[] scores =
                calculateScores();

        int bestScore =
                -1;

        List<Integer> winners =
                new ArrayList<>();

        for (
                int i = 0;
                i < competitorCount;
                i++
        ) {

            if (
                    scores[i] >
                    bestScore
            ) {

                bestScore =
                        scores[i];

                winners.clear();

                winners.add(i);

            } else if (
                    scores[i] ==
                    bestScore
            ) {

                winners.add(i);
            }
        }

        if (
                winners.size() == 1
        ) {

            int winner =
                    winners.get(0);

            String algorithm =
                    (String)
                            algorithmBoxes[
                                    winner
                                    ]
                                    .getSelectedItem();

            statusLabel.setText(
                    "Winner: P" +
                    (winner + 1) +
                    " - " +
                    algorithm +
                    " with " +
                    bestScore +
                    " squares."
            );

        } else {

            StringBuilder tie =
                    new StringBuilder(
                            "Tie between "
                    );

            for (
                    int i = 0;
                    i < winners.size();
                    i++
            ) {

                if (i > 0) {

                    tie.append(
                            i == winners.size() - 1
                                    ? " and "
                                    : ", "
                    );
                }

                tie.append("P")
                        .append(
                                winners.get(i) + 1
                        );
            }

            tie.append(" with ")
                    .append(bestScore)
                    .append(
                            " squares each."
                    );

            statusLabel.setText(
                    tie.toString()
            );
        }
    }

    private void stopCompetition() {

        if (
                competitionTimer != null
        ) {

            competitionTimer.stop();

            competitionTimer = null;
        }

        running = false;
    }

    private void resetTerritory() {

        stopCompetition();

        for (
                int row = 0;
                row < ROWS;
                row++
        ) {

            for (
                    int col = 0;
                    col < COLS;
                    col++
            ) {

                if (
                        board[row][col] > 0
                ) {

                    board[row][col] =
                            NEUTRAL;
                }
            }
        }

        territoryExists = false;

        competitors.clear();

        roundNumber = 0;

        updateScores();

        statusLabel.setText(
                "Territory reset. Drag markers or press Start Competition."
        );

        canvas.repaint();
    }

    private void clearWalls() {

        stopCompetition();

        for (
                int row = 0;
                row < ROWS;
                row++
        ) {

            for (
                    int col = 0;
                    col < COLS;
                    col++
            ) {

                if (
                        board[row][col] == WALL ||
                        board[row][col] > 0
                ) {

                    board[row][col] =
                            NEUTRAL;
                }
            }
        }

        territoryExists = false;

        competitors.clear();

        roundNumber = 0;

        updateScores();

        statusLabel.setText(
                "Walls and territory cleared."
        );

        canvas.repaint();
    }

    private int[] calculateScores() {

        int[] scores =
                new int[5];

        for (
                int row = 0;
                row < ROWS;
                row++
        ) {

            for (
                    int col = 0;
                    col < COLS;
                    col++
            ) {

                int owner =
                        board[row][col];

                if (
                        owner > 0 &&
                        owner <= 5
                ) {

                    scores[
                            owner - 1
                            ]++;
                }
            }
        }

        return scores;
    }

    private void updateScores() {

        int[] scores =
                calculateScores();

        for (
                int i = 0;
                i < 5;
                i++
        ) {

            scoreLabels[i]
                    .setText(
                            Integer.toString(
                                    scores[i]
                            )
                    );
        }
    }

    private Point findArenaCenterCell() {

        Point preferred =
                new Point(
                        COLS / 2,
                        ROWS / 2
                );

        if (
                isUsableCell(
                        preferred.x,
                        preferred.y
                )
        ) {

            return preferred;
        }

        for (
                int radius = 1;
                radius <
                Math.max(
                        ROWS,
                        COLS
                );
                radius++
        ) {

            for (
                    int y =
                            preferred.y -
                            radius;
                    y <=
                            preferred.y +
                            radius;
                    y++
            ) {

                for (
                        int x =
                                preferred.x -
                                radius;
                        x <=
                                preferred.x +
                                radius;
                        x++
                ) {

                    if (
                            isUsableCell(
                                    x,
                                    y
                            )
                    ) {

                        return new Point(
                                x,
                                y
                        );
                    }
                }
            }
        }

        return preferred;
    }

    private boolean isUsableCell(
            int x,
            int y
    ) {

        return
                x >= 0 &&
                x < COLS &&
                y >= 0 &&
                y < ROWS &&
                board[y][x] != OUTSIDE &&
                board[y][x] != WALL;
    }

    private boolean isNeutralCell(
            int x,
            int y
    ) {

        return
                isUsableCell(
                        x,
                        y
                ) &&
                board[y][x] ==
                NEUTRAL;
    }

    private Point getCell(
            MouseEvent e
    ) {

        int col =
                e.getX() /
                CELL_SIZE;

        int row =
                e.getY() /
                CELL_SIZE;

        if (
                col < 0 ||
                col >= COLS ||
                row < 0 ||
                row >= ROWS
        ) {

            return null;
        }

        return new Point(
                col,
                row
        );
    }

    private int playerAt(
            Point cell
    ) {

        for (
                int i = 0;
                i < competitorCount;
                i++
        ) {

            if (
                    startPositions[i] != null &&
                    startPositions[i]
                            .equals(cell)
            ) {

                return i;
            }
        }

        return -1;
    }

    private boolean occupiedByAnotherStart(
            Point cell,
            int ignoredPlayer
    ) {

        for (
                int i = 0;
                i < competitorCount;
                i++
        ) {

            if (
                    i != ignoredPlayer &&
                    startPositions[i] != null &&
                    startPositions[i]
                            .equals(cell)
            ) {

                return true;
            }
        }

        return false;
    }

    private void prepareForEdit() {

        if (territoryExists) {

            resetTerritory();
        }
    }

    private void editWall(
            Point cell
    ) {

        if (
                cell == null ||
                board[cell.y][cell.x] ==
                OUTSIDE ||
                playerAt(cell) >= 0
        ) {

            return;
        }

        prepareForEdit();

        board[
                cell.y
                ][
                cell.x
                ] =
                erasing
                        ? NEUTRAL
                        : WALL;

        canvas.repaint();
    }

    @Override
    public void mousePressed(
            MouseEvent e
    ) {

        if (running) {
            return;
        }

        Point cell =
                getCell(e);

        if (
                cell == null ||
                board[cell.y][cell.x] ==
                OUTSIDE
        ) {

            return;
        }

        int player =
                playerAt(cell);

        if (
                player >= 0 &&
                SwingUtilities
                        .isLeftMouseButton(e)
        ) {

            prepareForEdit();

            draggingPlayer =
                    player;

            return;
        }

        erasing =
                SwingUtilities
                        .isRightMouseButton(e);

        editWall(cell);
    }

    @Override
    public void mouseDragged(
            MouseEvent e
    ) {

        if (running) {
            return;
        }

        Point cell =
                getCell(e);

        if (cell == null) {
            return;
        }

        if (
                draggingPlayer >= 0
        ) {

            if (
                    isNeutralCell(
                            cell.x,
                            cell.y
                    ) &&
                    !occupiedByAnotherStart(
                            cell,
                            draggingPlayer
                    )
            ) {

                startPositions[
                        draggingPlayer
                        ] =
                        cell;

                canvas.repaint();
            }

            return;
        }

        editWall(cell);
    }

    @Override
    public void mouseReleased(
            MouseEvent e
    ) {

        draggingPlayer =
                -1;

        erasing =
                false;
    }

    @Override
    public void mouseClicked(
            MouseEvent e
    ) {
    }

    @Override
    public void mouseMoved(
            MouseEvent e
    ) {
    }

    @Override
    public void mouseEntered(
            MouseEvent e
    ) {
    }

    @Override
    public void mouseExited(
            MouseEvent e
    ) {
    }

    private class CompetitorState {

        private final int id;

        private final String algorithm;

        private final Point start;

        private final Point target;

        private final boolean[][] seen =
                new boolean[
                        ROWS
                        ][
                        COLS
                        ];

        private final Deque<FrontierNode> deque =
                new ArrayDeque<>();

        private final PriorityQueue<FrontierNode>
                priorityQueue;

        private long sequence;

        CompetitorState(
                int id,
                String algorithm,
                Point start,
                Point target
        ) {

            this.id =
                    id;

            this.algorithm =
                    algorithm == null
                            ? "BFS"
                            : algorithm;

            this.start =
                    new Point(start);

            this.target =
                    new Point(target);

            this.priorityQueue =
                    new PriorityQueue<>(
                            Comparator
                                    .comparingDouble(
                                            (
                                                    FrontierNode node
                                            ) ->
                                                    node.priority
                                    )
                                    .thenComparingLong(
                                            node ->
                                                    node.sequence
                                    )
                    );
        }

        void initialize() {

            seen[
                    start.y
                    ][
                    start.x
                    ] =
                    true;

            addNeighbors(
                    new FrontierNode(
                            start,
                            0,
                            0,
                            sequence++
                    )
            );
        }

        FrontierNode nextCandidate() {

            while (true) {

                FrontierNode node =
                        pop();

                if (node == null) {
                    return null;
                }

                if (
                        isNeutralCell(
                                node.point.x,
                                node.point.y
                        )
                ) {

                    return node;
                }
            }
        }

        void afterClaim(
                FrontierNode node
        ) {

            addNeighbors(node);
        }

        boolean isEmpty() {

            if (usesPriorityQueue()) {

                return
                        priorityQueue
                                .isEmpty();
            }

            return
                    deque.isEmpty();
        }

        private void addNeighbors(
                FrontierNode parent
        ) {

            for (
                    int[] direction
                            : directions
            ) {

                int nextX =
                        parent.point.x +
                        direction[0];

                int nextY =
                        parent.point.y +
                        direction[1];

                if (
                        nextX < 0 ||
                        nextX >= COLS ||
                        nextY < 0 ||
                        nextY >= ROWS
                ) {

                    continue;
                }

                if (
                        seen[nextY][nextX] ||
                        board[nextY][nextX] ==
                        OUTSIDE ||
                        board[nextY][nextX] ==
                        WALL
                ) {

                    continue;
                }

                seen[nextY][nextX] =
                        true;

                Point next =
                        new Point(
                                nextX,
                                nextY
                        );

                int distance =
                        parent.distance +
                        1;

                double priority =
                        calculatePriority(
                                next,
                                distance
                        );

                FrontierNode node =
                        new FrontierNode(
                                next,
                                distance,
                                priority,
                                sequence++
                        );

                push(node);
            }
        }

        private double calculatePriority(
                Point point,
                int distance
        ) {

            return switch (
                    algorithm
            ) {

                case "Dijkstra" ->
                        distance;

                case "A*" ->
                        distance +
                        heuristic(
                                point,
                                target
                        );

                case "Greedy Best-First" ->
                        heuristic(
                                point,
                                target
                        );

                default ->
                        distance;
            };
        }

        private void push(
                FrontierNode node
        ) {

            if (usesPriorityQueue()) {

                priorityQueue.add(
                        node
                );

            } else if (
                    algorithm.equals(
                            "DFS"
                    )
            ) {

                deque.push(
                        node
                );

            } else {

                deque.addLast(
                        node
                );
            }
        }

        private FrontierNode pop() {

            if (usesPriorityQueue()) {

                return
                        priorityQueue.poll();
            }

            if (deque.isEmpty()) {

                return null;
            }

            if (
                    algorithm.equals(
                            "DFS"
                    )
            ) {

                return deque.pop();
            }

            return
                    deque.pollFirst();
        }

        private boolean usesPriorityQueue() {

            return
                    algorithm.equals(
                            "Dijkstra"
                    ) ||
                    algorithm.equals(
                            "A*"
                    ) ||
                    algorithm.equals(
                            "Greedy Best-First"
                    );
        }
    }

    private double heuristic(
            Point a,
            Point b
    ) {

        return
                Math.abs(
                        a.x - b.x
                ) +
                Math.abs(
                        a.y - b.y
                );
    }

    private static class FrontierNode {

        private final Point point;

        private final int distance;

        private final double priority;

        private final long sequence;

        FrontierNode(
                Point point,
                int distance,
                double priority,
                long sequence
        ) {

            this.point =
                    new Point(point);

            this.distance =
                    distance;

            this.priority =
                    priority;

            this.sequence =
                    sequence;
        }
    }

    private class Proposal {

        private final CompetitorState competitor;

        private final FrontierNode node;

        Proposal(
                CompetitorState competitor,
                FrontierNode node
        ) {

            this.competitor =
                    competitor;

            this.node =
                    node;
        }
    }
}