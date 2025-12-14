import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day7 extends Day {

    public Day7(int dayNumber, String extension) {
        super(dayNumber, extension);
    }

    @Override
    public void run1() {
        var board = this.parseInput();
        this.printBoard(board);
        int startPos = board.get(0).indexOf("S");
        List<Collection<Integer>> positions = new ArrayList<>();
        positions.add(Set.of(startPos));
        var splits = 0;
        for (int i = 1; i < board.size(); ++i) {
            var oldPositions = positions.get(i - 1);
            Set<Integer> newPositions = new HashSet<>();

            for (int pos : oldPositions) {
                String value = board.get(i).get(pos);
                if (value.equals(".")) {
                    newPositions.add(pos);
                } else {
                    ++splits;
                    newPositions.add(pos - 1);
                    newPositions.add(pos + 1);
                }
            }
            positions.add(newPositions);
        }

        printBoard(positions);
        IO.println(splits);
    }

    @Override
    public void run2() {
        var board = parseInput();
        var topPos = board.get(0).indexOf("S");
        List<List<BigInteger>> counts = Stream.generate(() ->
            Stream.generate(() -> BigInteger.ZERO)
                .limit(board.get(0).size())
                .collect(Collectors.toList())
        )
            .limit(board.size())
            .collect(Collectors.toList());

        for (int i = 0; i < board.get(0).size(); ++i) {
            counts.get(board.size() - 1).set(i, BigInteger.ONE);
        }

        for (int i = board.size() - 1; i >= 1; --i) {
            var row = counts.get(i);
            var rowAbove = counts.get(i - 1);
            for (int j = 0; j < row.size(); ++j) {
                if (board.get(i).get(j).equals("^")) {
                    rowAbove.set(j, row.get(j - 1).add(row.get(j + 1)));
                } else {
                    rowAbove.set(j, row.get(j));
                }
            }
        }
        this.printBoard(counts);
        IO.println(counts.get(0).get(topPos));
    }

    private List<List<String>> parseInput() {
        return this.getInput()
            .map(line -> Arrays.asList(line.split("")))
            .toList();
    }

    private <
        R extends Collection<S>,
        S extends Collection<T>,
        T
    > void printBoard(R board) {
        board
            .stream()
            .forEach(line ->
                IO.println(
                    String.join(
                        " ",
                        line.stream().map(Object::toString).toList()
                    )
                )
            );
    }
}
