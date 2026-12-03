package tictac7x.rooftops.course;

import net.runelite.api.TileObject;
import net.runelite.api.coords.WorldPoint;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Obstacle {
    public final int id;
    public final List<WorldPoint> locations;
    private Optional<TileObject> tileObject = Optional.empty();

    public Optional<List<Integer>> nextObstacles = Optional.empty();
    public Optional<Integer> minLevel = Optional.empty();
    public Optional<Integer> maxLevel = Optional.empty();
    public Optional<Integer> animationId = Optional.empty();

    public Obstacle(int id, int plane, int[][] locations) {
        this.id = id;
        this.locations = new ArrayList<>();
        for (int[] location : locations) {
            this.locations.add(new WorldPoint(location[0], location[1], plane));
        }
    }

    public void checkAndSetTileObject(TileObject tileObject) {
        if (tileObject.getId() == id) {
            this.tileObject = Optional.of(tileObject);
        }
    }

    public void clearTileObject() {
        tileObject = Optional.empty();
    }

    public Optional<TileObject> getTileObject() {
        return tileObject;
    }

    public Obstacle nextObstacle(int... ids) {
        nextObstacles = Optional.of(Arrays.stream(ids).boxed().collect(Collectors.toList()));
        return this;
    }

    public Obstacle minLevel(int level) {
        this.minLevel = Optional.of(level);
        return this;
    }

    public Obstacle maxLevel(int level) {
        this.maxLevel = Optional.of(level);
        return this;
    }

    public Obstacle animationId(int animationId) {
        this.animationId = Optional.of(animationId);
        return this;
    }
}
