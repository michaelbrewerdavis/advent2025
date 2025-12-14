import java.math.BigInteger;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Day9 extends Day {

    record Tile(BigInteger x, BigInteger y) {}

    record Segment(Tile a, Tile b) {}

    record Square(Tile a, Tile b) {
        BigInteger size() {
            return a.x
                .subtract(b.x)
                .abs()
                .add(BigInteger.ONE)
                .multiply(a.y.subtract(b.y).abs().add(BigInteger.ONE));
        }

        boolean contains(Tile t) {
            return this.containsX(t) && this.containsY(t);
        }

        boolean containsX(Tile t) {
            return this.compareX(t) == 0;
        }

        boolean containsY(Tile t) {
            return this.compareY(t) == 0;
        }

        int compareX(Tile t) {
            if (t.x.compareTo(a.x.min(b.x)) < 0) {
                return -1;
            }
            if (t.x.compareTo(a.x.max(b.x)) > 0) {
                return 1;
            }
            return 0;
        }

        int compareY(Tile t) {
            if (t.y.compareTo(a.y.min(b.y)) < 0) {
                return -1;
            }
            if (t.y.compareTo(a.y.max(b.y)) > 0) {
                return 1;
            }
            return 0;
        }
    }

    public Day9(int dayNumber, String extension) {
        super(dayNumber, extension);
    }

    @Override
    public void run1() {
        List<Tile> tiles = parseInput();

        BigInteger largestSize = tiles
            .stream()
            .map(tile -> {
                return tiles
                    .stream()
                    .map(otherTile -> new Square(tile, otherTile))
                    .map(Square::size)
                    .max(BigInteger::compareTo)
                    .get();
            })
            .max(BigInteger::compareTo)
            .get();
        IO.println(largestSize);
    }

    @Override
    public void run2() {
        List<Tile> tiles = parseInput();
        List<Tile> collapsed = this.collapse(tiles);
        this.printShape(collapsed);

        Square s = this.getLargestSize(tiles);
        IO.println(s);
        IO.println(s.size());
    }

    private Square getLargestSize(List<Tile> tiles) {
        Comparator<Square> isSquareBigger = (a, b) ->
            a.size().compareTo(b.size());

        Square largestSizeSquare = tiles
            .stream()
            .map(tile -> {
                return tiles
                    .stream()
                    .filter(otherTile -> otherTile != tile)
                    .map(otherTile -> new Square(tile, otherTile))
                    .filter(square -> this.isValid(square, tiles))
                    .max(isSquareBigger)
                    .get();
            })
            .max(isSquareBigger)
            .get();
        return largestSizeSquare;
    }

    private Stream<Segment> allSegments(List<Tile> tiles) {
        return IntStream.range(0, tiles.size()).mapToObj(i ->
            new Segment(tiles.get(i), tiles.get((i + 1) % tiles.size()))
        );
    }

    private void printShape(List<Tile> tiles) {
        BigInteger max = tiles
            .stream()
            .map(t -> t.x.max(t.y))
            .max(BigInteger::compareTo)
            .get();
        List<List<String>> board = Stream.generate(() ->
            Stream.generate(() -> ".")
                .limit(max.intValue() + 2)
                .collect(Collectors.toList())
        )
            .limit(max.intValue() + 2)
            .collect(Collectors.toList());

        this.allSegments(tiles).forEach(s -> {
            for (
                int i = s.a.x.min(s.b.x).intValue();
                i <= s.a.x.max(s.b.x).intValue();
                ++i
            ) {
                for (
                    int j = s.a.y.min(s.b.y).intValue();
                    j <= s.a.y.max(s.b.y).intValue();
                    ++j
                ) {
                    board.get(j).set(i, "X");
                }
            }
        });

        for (List<String> row : board) {
            IO.println(String.join("", row));
        }
    }

    private List<Tile> collapse(List<Tile> tiles) {
        List<Tile> sortedByX = tiles
            .stream()
            .sorted((lhs, rhs) -> lhs.x.compareTo(rhs.x))
            .toList();
        Map<BigInteger, BigInteger> xValues = new HashMap<>();
        for (int i = 0; i < sortedByX.size(); ++i) {
            Tile t = sortedByX.get(i);
            xValues.put(t.x, BigInteger.valueOf(i));
        }
        List<Tile> sortedByY = tiles
            .stream()
            .sorted((lhs, rhs) -> lhs.y.compareTo(rhs.y))
            .toList();
        Map<BigInteger, BigInteger> yValues = new HashMap<>();
        for (int i = 0; i < sortedByY.size(); ++i) {
            Tile t = sortedByY.get(i);
            yValues.put(t.y, BigInteger.valueOf(i));
        }
        return tiles
            .stream()
            .map(t -> new Tile(xValues.get(t.x), yValues.get(t.y)))
            .toList();
    }

    private boolean isValid(Square square, List<Tile> tiles) {
        return this.allSegments(tiles).allMatch(segment -> {
            return segmentIsValid(square, segment);
        });
    }

    private boolean segmentIsValid(Square square, Segment segment) {
        if (
            segment.a == square.a ||
            segment.a == square.b ||
            segment.b == square.a ||
            segment.b == square.b
        ) {
            return true;
        }
        // crosses from inside to outside
        if (square.contains(segment.a) != square.contains(segment.b)) {
            return false;
        }
        // entirely inside
        if (square.contains(segment.a) && square.contains(segment.b)) {
            return false;
        }
        // crosses across square from outside to outside
        if (segment.a.x.equals(segment.b.x)) {
            if (
                square.containsX(segment.a) &&
                square.compareY(segment.a) != square.compareY(segment.b)
            ) {
                return false;
            }
        }
        if (segment.a.y.equals(segment.b.y)) {
            if (
                square.containsY(segment.a) &&
                square.compareX(segment.a) != square.compareX(segment.b)
            ) {
                return false;
            }
        }
        return true;
    }

    private List<Tile> parseInput() {
        return this.getInput()
            .map(line -> {
                String[] coords = line.split(",");
                return new Tile(
                    new BigInteger(coords[0]),
                    new BigInteger(coords[1])
                );
            })
            .toList();
    }
}
