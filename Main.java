import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Java Pathfinding Visualizer");

            GridPanel gridPanel = new GridPanel();

            String[] algorithms = {
                    "BFS",
                    "DFS",
                    "Dijkstra",
                    "A*",
                    "Greedy Best-First"
            };

            JComboBox<String> algorithmBox = new JComboBox<>(algorithms);
            JButton startButton = new JButton("Start");
            JButton clearPathButton = new JButton("Clear Path");
            JButton clearAllButton = new JButton("Clear All");
            JSlider speedSlider = new JSlider(1, 40, 12);

            speedSlider.setPreferredSize(new Dimension(120, 35));
            speedSlider.setToolTipText("Animation speed");

            JPanel pathControls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));

            pathControls.add(new JLabel("Algorithm:"));
            pathControls.add(algorithmBox);
            pathControls.add(startButton);
            pathControls.add(clearPathButton);
            pathControls.add(clearAllButton);
            pathControls.add(new JLabel("Speed:"));
            pathControls.add(speedSlider);

            startButton.addActionListener(e -> {
                String selectedAlgorithm =
                        (String) algorithmBox.getSelectedItem();

                if (selectedAlgorithm != null) {
                    gridPanel.runAlgorithm(selectedAlgorithm);
                }
            });

            clearPathButton.addActionListener(
                    e -> gridPanel.clearPath()
            );

            clearAllButton.addActionListener(
                    e -> gridPanel.clearAll()
            );

            speedSlider.addChangeListener(
                    e -> gridPanel.setAnimationDelay(
                            41 - speedSlider.getValue()
                    )
            );

            JPanel pathfindingMode =
                    new JPanel(new BorderLayout());

            pathfindingMode.add(
                    pathControls,
                    BorderLayout.NORTH
            );

            pathfindingMode.add(
                    gridPanel,
                    BorderLayout.CENTER
            );

            JTabbedPane tabs =
                    new JTabbedPane();

            tabs.addTab(
                    "Pathfinding",
                    pathfindingMode
            );

            tabs.addTab(
                    "Competition",
                    new CompetitionPanel()
            );

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE
            );

            frame.setContentPane(tabs);

            frame.pack();

            frame.setLocationRelativeTo(null);

            frame.setResizable(false);

            frame.setVisible(true);
        });
    }
}