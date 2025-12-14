import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

class Day4 extends Day {

    record Position(int row, int col) {}

    public Day4(int dayNumber, String extension) {
        super(dayNumber, extension);
    }

    @Override
    public void run1() {
        List<List<String>> input = parseInput();
        List<List<Integer>> neighbors = countNeighbors(input);

        int accessible = 0;
        for (int i = 0; i < neighbors.size(); i++) {
            for (int j = 0; j < neighbors.get(i).size(); j++) {
                if (
                    input.get(i).get(j).equals("@") &&
                    neighbors.get(i).get(j) < 4
                ) {
                    accessible++;
                }
            }
        }
        IO.println(neighbors);
        IO.println(accessible);
    }

    private Stream<Position> getAdjacentPositions(
        List<List<String>> input,
        Position pos
    ) {
        List<Position> positions = new ArrayList<>();
        boolean allowUp = pos.row() > 0;
        boolean allowDown = pos.row() < input.size() - 1;
        boolean allowLeft = pos.col() > 0;
        boolean allowRight = pos.col() < input.get(pos.row()).size() - 1;
        if (allowUp && allowLeft) {
            positions.add(new Position(pos.row() - 1, pos.col() - 1));
        }
        if (allowUp) {
            positions.add(new Position(pos.row() - 1, pos.col()));
        }
        if (allowUp && allowRight) {
            positions.add(new Position(pos.row() - 1, pos.col() + 1));
        }
        if (allowLeft) {
            positions.add(new Position(pos.row(), pos.col() - 1));
        }
        if (allowRight) {
            positions.add(new Position(pos.row(), pos.col() + 1));
        }
        if (allowDown && allowLeft) {
            positions.add(new Position(pos.row() + 1, pos.col() - 1));
        }
        if (allowDown) {
            positions.add(new Position(pos.row() + 1, pos.col()));
        }
        if (allowDown && allowRight) {
            positions.add(new Position(pos.row() + 1, pos.col() + 1));
        }
        return positions.stream();
    }

    private List<List<Integer>> countNeighbors(List<List<String>> input) {
        List<List<Integer>> neighbors = Stream.generate(() ->
            Stream.generate(() -> 0)
                .limit(input.get(0).size())
                .collect(Collectors.toList())
        )
            .limit(input.size())
            .collect(Collectors.toList());

        for (int i = 0; i < input.size(); i++) {
            for (int j = 0; j < input.get(i).size(); j++) {
                String cell = input.get(i).get(j);
                if (cell.equals("@")) {
                    getAdjacentPositions(input, new Position(i, j)).forEach(
                        adj -> {
                            neighbors
                                .get(adj.row())
                                .set(
                                    adj.col(),
                                    neighbors.get(adj.row()).get(adj.col()) + 1
                                );
                        }
                    );
                }
            }
        }
        return neighbors;
    }

    @Override
    public void run2() {
        List<List<String>> input = parseInput();
        List<List<Integer>> neighbors = countNeighbors(input);

        Set<Position> toRemove = new HashSet<>();

        for (int i = 0; i < neighbors.size(); i++) {
            for (int j = 0; j < neighbors.get(i).size(); j++) {
                if (
                    input.get(i).get(j).equals("@") &&
                    neighbors.get(i).get(j) < 4
                ) {
                    toRemove.add(new Position(i, j));
                }
            }
        }
        int removed = 0;
        while (!toRemove.isEmpty()) {
            removed++;
            Position positionToRemove = toRemove.iterator().next();
            toRemove.remove(positionToRemove);

            Stream<Position> newRemovals = this.remove(
                input,
                neighbors,
                positionToRemove
            );
            toRemove.addAll(newRemovals.toList());
        }
        IO.println(neighbors);
        IO.println(removed);
    }

    private Stream<Position> remove(
        List<List<String>> input,
        List<List<Integer>> neighbors,
        Position positionToRemove
    ) {
        input.get(positionToRemove.row()).set(positionToRemove.col(), "x");
        return getAdjacentPositions(input, positionToRemove)
            .map(adj -> {
                int oldCount = neighbors.get(adj.row()).get(adj.col());
                int newCount = oldCount - 1;
                neighbors.get(adj.row()).set(adj.col(), newCount);
                if (
                    input.get(adj.row()).get(adj.col()).equals("@") &&
                    newCount < 4
                ) {
                    return adj;
                } else {
                    return null;
                }
            })
            .filter(pos -> pos != null);
    }

    List<List<String>> parseInput() {
        Stream<String> lines = this.getInput();
        return lines
            .map(line -> {
                return new ArrayList<>(List.of(line.split("")));
            })
            .collect(Collectors.toList());
    }
}
