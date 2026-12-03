package tictac7x.rooftops.course;

import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Tile;
import net.runelite.api.TileObject;
import net.runelite.api.events.*;
import net.runelite.api.gameval.ItemID;
import tictac7x.rooftops.TicTac7xRooftopsConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CoursesManager {
    private final Client client;
    private final TicTac7xRooftopsConfig config;
    private final Course[] courses;

    private final List<Tile> marksOfGraces = new ArrayList<>();
    private final List<Integer> menuOptionsClicked = new ArrayList<>();
    private Optional<Course> course = Optional.empty();
    private boolean nonBusyObstacleStarted = false;

    public CoursesManager(Client client, TicTac7xRooftopsConfig config, Course[] courses) {
        this.client = client;
        this.config = config;
        this.courses = courses;
    }

    public void onTileObjectSpawned(Optional<TileObject> tileObject) {
        if (!tileObject.isPresent() || !detectCourse() || !course.isPresent()) return;

        for (Obstacle obstacle : course.get().obstacles) {
            obstacle.checkAndSetTileObject(tileObject.get());
        }
    }

    public void onGameStateChanged(GameStateChanged event) {
        // Clear previous obstacles objects (since they will spawn again).
        if (event.getGameState() == GameState.LOADING) {
            if (course.isPresent()) course.get().clearObstaclesTileObjects();
            marksOfGraces.clear();
            course = Optional.empty();
        }
    }

    public void onHitsplatApplied(HitsplatApplied event) {
        if (course.isPresent() && event.getActor() == client.getLocalPlayer()) {
            completeCourse();
        }
    }

    public void onItemSpawned(ItemSpawned event) {
        if (event.getItem().getId() == ItemID.GRACE) {
            marksOfGraces.add(event.getTile());
        }
    }

    public void onItemDespawned(ItemDespawned event) {
        if (event.getItem().getId() == ItemID.GRACE) {
            marksOfGraces.remove(event.getTile());
        }
    }

    public Optional<Course> getCourse() {
        return course;
    }

    public List<Tile> getMarksOfGraces() {
        return marksOfGraces;
    }

    public boolean isStoppingObstacle(int obstacleId) {
        if (!course.isPresent() || !config.showMarkOfGraceStop()) return false;

        for (Tile tile : marksOfGraces) {
            for (MarkOfGrace mark : course.get().marksOfGraces) {
                if (
                    mark.obstacleId == obstacleId &&
                    mark.x == tile.getWorldLocation().getX() &&
                    mark.y == tile.getWorldLocation().getY()
                ) {
                    return true;
                }
            }
        }

        return false;
    }

    private void completeObstacle() {
        if (!course.isPresent()) return;
        course.get().completeObstacle();
    }

    private boolean detectCourse() {
        int[] regions = client.getTopLevelWorldView().getMapRegions();

        for (Course course : courses) {
            for (int region : regions) {
                if (course.isNearRegion(region)) {
                    if (this.course.isPresent() && course == this.course.get()) return true;

                    // New course found, complete previous.
                    completeCourse();
                    this.course = Optional.of(course);
                    return true;
                }
            }
        }

        this.course = Optional.empty();
        return false;
    }

    public void completeCourse() {
        if (course.isPresent()) {
            course.get().completeCourse();
        }
    }

    public void onMenuOptionClicked(MenuOptionClicked event) {
        if (!course.isPresent()) return;

        for (Obstacle obstacle : course.get().obstacles) {
            if (event.getId() == obstacle.id) {
                menuOptionsClicked.add(event.getId());
            }
        }
    }

    public void setBusy(boolean busy) {
        if (!course.isPresent()) return;

        // Complete obstacle
        if (!busy && course.get().isDoingObstacle()) {
            course.get().completeObstacle();
            menuOptionsClicked.clear();
            return;
        }

        // Start obstacle
        for (int i = menuOptionsClicked.size() - 1; i >= 0; i--) {
            int menuOptionId = menuOptionsClicked.get(i);

            for (Obstacle obstacle : course.get().obstacles) {
                if (obstacle.id == menuOptionId) {
                    course.get().startObstacle(obstacle);
                    return;
                }
            }
        }
    }

    // This is only used for Ape Atoll rope swing, since only that obstacle does not set BUSY varbit...
    public void onAnimationChanged(int animationId) {
        if (!course.isPresent()) return;

        for (Obstacle obstacle : course.get().obstacles) {
            if (
                obstacle.animationId.isPresent() && animationId == obstacle.animationId.get() &&
                menuOptionsClicked.contains(obstacle.id)
            ) {
                course.get().startObstacle(obstacle);
                course.get().completeObstacle();
                menuOptionsClicked.clear();
                return;
            }
        }
    }
}
