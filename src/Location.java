import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Location {
    private final int row;
    private final int col;
    private final String name;
    private final String description;
    private final Map<Direction, Location> exits;
    private final List<Item> items;
    private Problem problem;
    private boolean visited;
    private int regionId;

    public Location(int row, int col, String name, String description) {
        this.row = row;
        this.col = col;
        this.name = name;
        this.description = description;
        this.exits = new EnumMap<>(Direction.class);
        this.items = new ArrayList<>();
        this.visited = false;
        this.regionId = 0;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Map<Direction, Location> getExits() {
        return exits;
    }

    public void setExit(Direction direction, Location neighbor) {
        exits.put(direction, neighbor);
    }

    public Location getExit(Direction direction) {
        return exits.get(direction);
    }

    public List<Item> getItems() {
        return items;
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public Item findItem(String query) {
        for (Item item : items) {
            if (item.matches(query)) {
                return item;
            }
        }
        return null;
    }

    public boolean removeItem(Item item) {
        return items.remove(item);
    }

    public void clearItems() {
        items.clear();
    }

    public Problem getProblem() {
        return problem;
    }

    public void setProblem(Problem problem) {
        this.problem = problem;
    }

    public boolean isDirectionBlocked(Direction direction) {
        return problem != null
                && !problem.isSolved()
                && problem.getGatedDirection() == direction;
    }

    public boolean isVisited() {
        return visited;
    }

    public void markVisited() {
        this.visited = true;
    }

    public void setVisited(boolean visited) {
        this.visited = visited;
    }

    public int getRegionId() {
        return regionId;
    }

    public void setRegionId(int regionId) {
        this.regionId = regionId;
    }
}
