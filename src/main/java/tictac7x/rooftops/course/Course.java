package tictac7x.rooftops.course;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public abstract class Course {
    public final String id;
    public final int[] regions;
    public final Obstacle[] obstacles;
    public final MarkOfGrace[] marksOfGraces;

    private List<Obstacle> nextObstacle;
    private boolean isDoingObstacle = false;

    public Course(
        final String id,
        final int[] regions,
        final Obstacle[] obstacles,
        final MarkOfGrace[] marksOfGraces
    ) {
        this.id = id;
        this.regions = regions;
        this.obstacles = obstacles;
        this.marksOfGraces = marksOfGraces;
        this.nextObstacle = List.of(obstacles[0]);
    }

    public void startObstacle(Obstacle startedObstacle) {
        isDoingObstacle = true;

        for (int i = 0; i < obstacles.length; i++) {
            Obstacle obstacle = obstacles[i];

            if (obstacle.id != startedObstacle.id) continue;

            // Complete course on last obstacle without setting isDoingObstacle to false
            if (i == obstacles.length - 1) {
                nextObstacle = List.of(obstacles[0]);
                return;
            }

            // Assign multiple possible next obstacles
            if (obstacle.nextObstacles.isPresent()) {
                nextObstacle = Arrays.stream(obstacles)
                    .filter(o -> obstacle.nextObstacles.get().contains(o.id))
                    .collect(Collectors.toList());
            } else {
                // Assign next obstacle
                nextObstacle = List.of(obstacles[i + 1]);
            }

            return;
        }
    }

    public void completeObstacle() {
        isDoingObstacle = false;
    }

    public void completeCourse() {
        isDoingObstacle = false;
        nextObstacle = List.of(obstacles[0]);
    }

    public boolean isDoingObstacle() {
        return isDoingObstacle;
    }

    public boolean isNearRegion(int region) {
        for (int courseRegion : this.regions) {
            if (courseRegion == region) {
                return true;
            }
        }

        return false;
    }

    public void clearObstaclesTileObjects() {
        for (Obstacle obstacle : obstacles) {
            obstacle.clearTileObject();
        }
    }

    public List<Obstacle> getNextObstacles() {
        return nextObstacle;
    }
}
