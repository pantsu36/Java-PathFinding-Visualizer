import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

public class GridPanel extends JPanel implements MouseListener, MouseMotionListener {

    private static final int EMPTY = 0;
    private static final int WALL = 1;
    private static final int VISITED = 2;
    private static final int PATH = 3;

    private static final int ROWS = 25;
    private static final int COLS = 40;
    private static final int CELL_SIZE = 25;

    private final int[][] grid = new int[ROWS][COLS];

    private final int[][] directions = {
            {1, 0},
            {-1, 0},
            {0, 1},
            {0, -1}
    };

    private Point start = new Point(5, 12);
    private Point end = new Point(34, 12);

    private boolean draggingStart;
    private boolean draggingEnd;
    private boolean erasing;
    private boolean animating;

    private Timer animationTimer;

    private int animationDelay = 29;

    public GridPanel() {
        setPreferredSize(
                new Dimension(
                        COLS * CELL_SIZE,
                        ROWS * CELL_SIZE
                )
        );

        setBackground(Color.WHITE);

        addMouseListener(this);
        addMouseMotionListener(this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {

                int x = col * CELL_SIZE;
                int y = row * CELL_SIZE;

                if (grid[row][col] == WALL) {
                    g.setColor(new Color(45, 45, 45));
                    g.fillRect(
                            x,
                            y,
                            CELL_SIZE,
                            CELL_SIZE
                    );
                }

                else if (grid[row][col] == VISITED) {
                    g.setColor(new Color(102, 194, 255));
                    g.fillRect(
                            x,
                            y,
                            CELL_SIZE,
                            CELL_SIZE
                    );
                }

                else if (grid[row][col] == PATH) {
                    g.setColor(new Color(255, 214, 64));
                    g.fillRect(
                            x,
                            y,
                            CELL_SIZE,
                            CELL_SIZE
                    );
                }

                if (col == start.x && row == start.y) {
                    g.setColor(new Color(55, 105, 255));

                    g.fillRect(
                            x,
                            y,
                            CELL_SIZE,
                            CELL_SIZE
                    );
                }

                if (col == end.x && row == end.y) {
                    g.setColor(new Color(239, 68, 68));

                    g.fillRect(
                            x,
                            y,
                            CELL_SIZE,
                            CELL_SIZE
                    );
                }

                g.setColor(new Color(215, 215, 215));

                g.drawRect(
                        x,
                        y,
                        CELL_SIZE,
                        CELL_SIZE
                );
            }
        }
    }

    public void runAlgorithm(String algorithm) {

        if (animating) {
            return;
        }

        clearSearchMarks();

        SearchResult result = switch (algorithm) {

            case "DFS" ->
                    runDFS();

            case "Dijkstra" ->
                    runDijkstra();

            case "A*" ->
                    runAStar();

            case "Greedy Best-First" ->
                    runGreedyBestFirst();

            default ->
                    runBFS();
        };

        animate(result);
    }

    public void setAnimationDelay(int delay) {

        animationDelay = Math.max(
                1,
                delay
        );

        if (animationTimer != null) {
            animationTimer.setDelay(animationDelay);
        }
    }

    public void clearPath() {

        stopAnimation();

        clearSearchMarks();

        repaint();
    }

    public void clearAll() {

        stopAnimation();

        for (int row = 0; row < ROWS; row++) {
            Arrays.fill(
                    grid[row],
                    EMPTY
            );
        }

        start = new Point(5, 12);
        end = new Point(34, 12);

        repaint();
    }

    private void clearSearchMarks() {

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLS; col++) {

                if (
                        grid[row][col] == VISITED ||
                        grid[row][col] == PATH
                ) {
                    grid[row][col] = EMPTY;
                }
            }
        }
    }

    private SearchResult runBFS() {

        boolean[][] visited =
                new boolean[ROWS][COLS];

        Point[][] previous =
                new Point[ROWS][COLS];

        Queue<Point> queue =
                new ArrayDeque<>();

        List<Point> visitOrder =
                new ArrayList<>();

        queue.add(
                new Point(start)
        );

        visited[start.y][start.x] = true;

        while (!queue.isEmpty()) {

            Point current =
                    queue.poll();

            if (
                    !current.equals(start) &&
                    !current.equals(end)
            ) {
                visitOrder.add(current);
            }

            if (current.equals(end)) {
                break;
            }

            for (int[] direction : directions) {

                int nextX =
                        current.x + direction[0];

                int nextY =
                        current.y + direction[1];

                if (
                        isWalkable(nextX, nextY) &&
                        !visited[nextY][nextX]
                ) {

                    visited[nextY][nextX] = true;

                    Point next =
                            new Point(
                                    nextX,
                                    nextY
                            );

                    previous[nextY][nextX] =
                            current;

                    queue.add(next);
                }
            }
        }

        return new SearchResult(
                visitOrder,
                buildPath(previous)
        );
    }

    private SearchResult runDFS() {

        boolean[][] visited =
                new boolean[ROWS][COLS];

        Point[][] previous =
                new Point[ROWS][COLS];

        Deque<Point> stack =
                new ArrayDeque<>();

        List<Point> visitOrder =
                new ArrayList<>();

        stack.push(
                new Point(start)
        );

        while (!stack.isEmpty()) {

            Point current =
                    stack.pop();

            if (visited[current.y][current.x]) {
                continue;
            }

            visited[current.y][current.x] = true;

            if (
                    !current.equals(start) &&
                    !current.equals(end)
            ) {
                visitOrder.add(current);
            }

            if (current.equals(end)) {
                break;
            }

            for (
                    int i = directions.length - 1;
                    i >= 0;
                    i--
            ) {

                int nextX =
                        current.x + directions[i][0];

                int nextY =
                        current.y + directions[i][1];

                if (
                        isWalkable(nextX, nextY) &&
                        !visited[nextY][nextX]
                ) {

                    Point next =
                            new Point(
                                    nextX,
                                    nextY
                            );

                    if (
                            previous[nextY][nextX] == null &&
                            !next.equals(start)
                    ) {
                        previous[nextY][nextX] =
                                current;
                    }

                    stack.push(next);
                }
            }
        }

        return new SearchResult(
                visitOrder,
                buildPath(previous)
        );
    }

    private SearchResult runDijkstra() {

        double[][] distance =
                new double[ROWS][COLS];

        boolean[][] visited =
                new boolean[ROWS][COLS];

        Point[][] previous =
                new Point[ROWS][COLS];

        List<Point> visitOrder =
                new ArrayList<>();

        for (double[] row : distance) {

            Arrays.fill(
                    row,
                    Double.POSITIVE_INFINITY
            );
        }

        PriorityQueue<Node> queue =
                new PriorityQueue<>(
                        Comparator.comparingDouble(
                                node -> node.priority
                        )
                );

        distance[start.y][start.x] = 0;

        queue.add(
                new Node(
                        new Point(start),
                        0
                )
        );

        while (!queue.isEmpty()) {

            Node node =
                    queue.poll();

            Point current =
                    node.point;

            if (visited[current.y][current.x]) {
                continue;
            }

            visited[current.y][current.x] = true;

            if (
                    !current.equals(start) &&
                    !current.equals(end)
            ) {
                visitOrder.add(current);
            }

            if (current.equals(end)) {
                break;
            }

            for (int[] direction : directions) {

                int nextX =
                        current.x + direction[0];

                int nextY =
                        current.y + direction[1];

                if (!isWalkable(nextX, nextY)) {
                    continue;
                }

                double nextDistance =
                        distance[current.y][current.x]
                                + 1;

                if (
                        nextDistance <
                        distance[nextY][nextX]
                ) {

                    distance[nextY][nextX] =
                            nextDistance;

                    Point next =
                            new Point(
                                    nextX,
                                    nextY
                            );

                    previous[nextY][nextX] =
                            current;

                    queue.add(
                            new Node(
                                    next,
                                    nextDistance
                            )
                    );
                }
            }
        }

        return new SearchResult(
                visitOrder,
                buildPath(previous)
        );
    }

    private SearchResult runAStar() {

        double[][] gScore =
                new double[ROWS][COLS];

        boolean[][] closed =
                new boolean[ROWS][COLS];

        Point[][] previous =
                new Point[ROWS][COLS];

        List<Point> visitOrder =
                new ArrayList<>();

        for (double[] row : gScore) {

            Arrays.fill(
                    row,
                    Double.POSITIVE_INFINITY
            );
        }

        PriorityQueue<Node> open =
                new PriorityQueue<>(
                        Comparator.comparingDouble(
                                node -> node.priority
                        )
                );

        gScore[start.y][start.x] = 0;

        open.add(
                new Node(
                        new Point(start),
                        heuristic(start, end)
                )
        );

        while (!open.isEmpty()) {

            Node node =
                    open.poll();

            Point current =
                    node.point;

            if (closed[current.y][current.x]) {
                continue;
            }

            closed[current.y][current.x] = true;

            if (
                    !current.equals(start) &&
                    !current.equals(end)
            ) {
                visitOrder.add(current);
            }

            if (current.equals(end)) {
                break;
            }

            for (int[] direction : directions) {

                int nextX =
                        current.x + direction[0];

                int nextY =
                        current.y + direction[1];

                if (
                        !isWalkable(nextX, nextY) ||
                        closed[nextY][nextX]
                ) {
                    continue;
                }

                double tentativeG =
                        gScore[current.y][current.x]
                                + 1;

                if (
                        tentativeG <
                        gScore[nextY][nextX]
                ) {

                    gScore[nextY][nextX] =
                            tentativeG;

                    Point next =
                            new Point(
                                    nextX,
                                    nextY
                            );

                    previous[nextY][nextX] =
                            current;

                    double fScore =
                            tentativeG +
                            heuristic(next, end);

                    open.add(
                            new Node(
                                    next,
                                    fScore
                            )
                    );
                }
            }
        }

        return new SearchResult(
                visitOrder,
                buildPath(previous)
        );
    }

    private SearchResult runGreedyBestFirst() {

        boolean[][] visited =
                new boolean[ROWS][COLS];

        Point[][] previous =
                new Point[ROWS][COLS];

        List<Point> visitOrder =
                new ArrayList<>();

        PriorityQueue<Node> queue =
                new PriorityQueue<>(
                        Comparator.comparingDouble(
                                node -> node.priority
                        )
                );

        queue.add(
                new Node(
                        new Point(start),
                        heuristic(start, end)
                )
        );

        while (!queue.isEmpty()) {

            Node node =
                    queue.poll();

            Point current =
                    node.point;

            if (visited[current.y][current.x]) {
                continue;
            }

            visited[current.y][current.x] = true;

            if (
                    !current.equals(start) &&
                    !current.equals(end)
            ) {
                visitOrder.add(current);
            }

            if (current.equals(end)) {
                break;
            }

            for (int[] direction : directions) {

                int nextX =
                        current.x + direction[0];

                int nextY =
                        current.y + direction[1];

                if (
                        isWalkable(nextX, nextY) &&
                        !visited[nextY][nextX]
                ) {

                    Point next =
                            new Point(
                                    nextX,
                                    nextY
                            );

                    if (
                            previous[nextY][nextX] == null &&
                            !next.equals(start)
                    ) {
                        previous[nextY][nextX] =
                                current;
                    }

                    queue.add(
                            new Node(
                                    next,
                                    heuristic(next, end)
                            )
                    );
                }
            }
        }

        return new SearchResult(
                visitOrder,
                buildPath(previous)
        );
    }

    private double heuristic(
            Point a,
            Point b
    ) {

        return Math.abs(a.x - b.x)
                + Math.abs(a.y - b.y);
    }

    private boolean isWalkable(
            int x,
            int y
    ) {

        return
                x >= 0 &&
                x < COLS &&
                y >= 0 &&
                y < ROWS &&
                grid[y][x] != WALL;
    }

    private List<Point> buildPath(
            Point[][] previous
    ) {

        List<Point> path =
                new ArrayList<>();

        if (start.equals(end)) {
            return path;
        }

        if (
                previous[end.y][end.x] == null
        ) {
            return path;
        }

        Point current =
                new Point(end);

        while (!current.equals(start)) {

            if (!current.equals(end)) {
                path.add(
                        new Point(current)
                );
            }

            current =
                    previous[current.y][current.x];

            if (current == null) {

                path.clear();

                return path;
            }
        }

        java.util.Collections.reverse(path);

        return path;
    }

    private void animate(
            SearchResult result
    ) {

        animating = true;

        List<Point> visited =
                result.visited;

        List<Point> path =
                result.path;

        int[] visitedIndex = {0};
        int[] pathIndex = {0};

        animationTimer =
                new Timer(
                        animationDelay,
                        e -> {

                            if (
                                    visitedIndex[0] <
                                    visited.size()
                            ) {

                                Point point =
                                        visited.get(
                                                visitedIndex[0]++
                                        );

                                if (
                                        !point.equals(start) &&
                                        !point.equals(end) &&
                                        grid[point.y][point.x] != WALL
                                ) {
                                    grid[point.y][point.x] =
                                            VISITED;
                                }

                                repaint();

                                return;
                            }

                            if (
                                    pathIndex[0] <
                                    path.size()
                            ) {

                                Point point =
                                        path.get(
                                                pathIndex[0]++
                                        );

                                if (
                                        !point.equals(start) &&
                                        !point.equals(end)
                                ) {
                                    grid[point.y][point.x] =
                                            PATH;
                                }

                                repaint();

                                return;
                            }

                            stopAnimation();

                            if (
                                    path.isEmpty() &&
                                    !start.equals(end)
                            ) {

                                JOptionPane.showMessageDialog(
                                        this,
                                        "No path could be found.",
                                        "Pathfinding Result",
                                        JOptionPane.INFORMATION_MESSAGE
                                );
                            }
                        }
                );

        animationTimer.start();
    }

    private void stopAnimation() {

        if (animationTimer != null) {

            animationTimer.stop();

            animationTimer = null;
        }

        animating = false;
    }

    private Point getCell(
            MouseEvent e
    ) {

        int col =
                e.getX() / CELL_SIZE;

        int row =
                e.getY() / CELL_SIZE;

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

    private void editCell(
            Point cell
    ) {

        if (
                cell == null ||
                cell.equals(start) ||
                cell.equals(end)
        ) {
            return;
        }

        grid[cell.y][cell.x] =
                erasing
                        ? EMPTY
                        : WALL;

        repaint();
    }

    @Override
    public void mousePressed(
            MouseEvent e
    ) {

        if (animating) {
            return;
        }

        Point cell =
                getCell(e);

        if (cell == null) {
            return;
        }

        if (
                cell.equals(start) &&
                SwingUtilities.isLeftMouseButton(e)
        ) {

            draggingStart = true;

            return;
        }

        if (
                cell.equals(end) &&
                SwingUtilities.isLeftMouseButton(e)
        ) {

            draggingEnd = true;

            return;
        }

        erasing =
                SwingUtilities.isRightMouseButton(e);

        editCell(cell);
    }

    @Override
    public void mouseDragged(
            MouseEvent e
    ) {

        if (animating) {
            return;
        }

        Point cell =
                getCell(e);

        if (cell == null) {
            return;
        }

        if (draggingStart) {

            if (
                    !cell.equals(end) &&
                    grid[cell.y][cell.x] != WALL
            ) {

                start = cell;

                clearSearchMarks();

                repaint();
            }

            return;
        }

        if (draggingEnd) {

            if (
                    !cell.equals(start) &&
                    grid[cell.y][cell.x] != WALL
            ) {

                end = cell;

                clearSearchMarks();

                repaint();
            }

            return;
        }

        editCell(cell);
    }

    @Override
    public void mouseReleased(
            MouseEvent e
    ) {

        draggingStart = false;
        draggingEnd = false;
        erasing = false;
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

    private static class Node {

        private final Point point;
        private final double priority;

        private Node(
                Point point,
                double priority
        ) {

            this.point = point;
            this.priority = priority;
        }
    }

    private static class SearchResult {

        private final List<Point> visited;
        private final List<Point> path;

        private SearchResult(
                List<Point> visited,
                List<Point> path
        ) {

            this.visited = visited;
            this.path = path;
        }
    }
}