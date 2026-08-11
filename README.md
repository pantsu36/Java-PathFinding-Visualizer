# Java Pathfinding Visualizer

A Java-based visualizer designed to demonstrate and compare several pathfinding algorithms through an interactive graphical interface.

The project includes two main modes:

* Pathfinding Mode
* Competition Mode

## Features

### Pathfinding Mode

Users can create a custom grid and visualize how different algorithms search for a path between a starting point and a destination.

Included algorithms:

* Breadth-First Search (BFS)
* Depth-First Search (DFS)
* Dijkstra's Algorithm
* A* Search
* Greedy Best-First Search

The user can:

* Draw walls by clicking and dragging
* Erase walls using right-click
* Move the starting point
* Move the destination
* Adjust the animation speed
* Clear only the generated path
* Clear the entire grid
* Watch each algorithm explore the grid
* View the final path found by the selected algorithm

If no path exists between the starting point and destination, the program displays a message informing the user.

## Competition Mode

Competition Mode allows pathfinding algorithms to compete against each other by attempting to claim the largest number of available grid squares.

Two arena types are included:

### Square 1v1

Two selected algorithms compete inside a rectangular arena.

Users can:

* Select the algorithm used by each player
* Move both starting positions
* Add walls and obstacles
* Adjust the competition speed
* Watch both algorithms expand simultaneously
* Compare their territory scores
* View the final winner

### Pentagon 5-Way

Five algorithms compete simultaneously inside a pentagon-shaped arena.

Each competitor can use a different algorithm, although duplicate algorithms can also be selected.

Players expand from their selected starting positions and attempt to claim as much territory as possible.

The program continuously tracks the number of squares controlled by each competitor and announces the winner once no more territory can be claimed.

## Algorithms

### BFS

Breadth-First Search explores the grid level by level.

On an unweighted grid, BFS guarantees the shortest path between the starting point and destination.

### DFS

Depth-First Search explores one direction as far as possible before returning and exploring alternative routes.

DFS does not guarantee the shortest path.

### Dijkstra's Algorithm

Dijkstra's Algorithm determines the shortest path by continuously selecting the currently lowest-cost available node.

Since the normal grid uses equal movement costs, its behavior can sometimes appear similar to BFS.

### A*

A* combines the distance already traveled with an estimated distance to the destination.

This allows it to prioritize areas that are more likely to lead toward the target.

### Greedy Best-First Search

Greedy Best-First Search mainly prioritizes the estimated distance to the destination.

It can reach the destination quickly in some situations but does not always produce the shortest possible route.

## Technologies Used

* Java
* Java Swing
* Java AWT
* Object-Oriented Programming
* Queues
* Stacks
* Priority Queues
* Arrays
* ArrayLists
* Mouse Event Handling
* Timers and GUI Animation

## Project Structure

```text
Java-Pathfinding-Visualizer/
├── Main.java
├── GridPanel.java
├── CompetitionPanel.java
└── README.md
```

`Main.java` creates the application window, controls, and different program modes.

`GridPanel.java` contains the normal pathfinding grid, pathfinding algorithms, mouse controls, and search animations.

`CompetitionPanel.java` contains the territory competition system, square and pentagon arenas, player configuration, scoring system, and competition logic.

## Controls

### Pathfinding

* Left-click and drag: Draw walls
* Right-click and drag: Remove walls
* Drag blue square: Move starting position
* Drag red square: Move destination
* Start: Run selected algorithm
* Clear Path: Remove search results while keeping walls
* Clear All: Reset the entire grid
* Speed slider: Change animation speed

### Competition

* Select arena: Switch between Square 1v1 and Pentagon 5-Way
* Algorithm dropdowns: Select an algorithm for each competitor
* Drag numbered markers: Change player starting positions
* Left-click and drag: Add walls
* Right-click and drag: Remove walls
* Start Competition: Begin the territory race
* Reset Territory: Remove claimed territory while preserving walls
* Clear Walls: Remove walls and claimed territory
* Speed slider: Change competition speed

## Purpose

This project was created as an introduction to Java development and graphical programming.

It expanded on previous programming experience by introducing Java syntax, Java Swing, event-driven programming, object-oriented structures, graphical interfaces, animation, pathfinding algorithms, priority queues, and algorithm comparison.

The project also demonstrates how different search algorithms behave visually when solving the same problem or competing within the same environment.
