import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

public class Day8 extends Day {

    record Position(int x, int y, int z) {
        @Override
        public String toString() {
            return x + "," + y + "," + z;
        }
    }

    static class Pair {

        private Position a;
        private Position b;
        private BigDecimal distance;

        public Pair(Position a, Position b) {
            this.a = a;
            this.b = b;
            var deltaX = BigDecimal.valueOf(a.x).subtract(
                BigDecimal.valueOf(b.x)
            );
            var deltaY = BigDecimal.valueOf(a.y).subtract(
                BigDecimal.valueOf(b.y)
            );
            var deltaZ = BigDecimal.valueOf(a.z).subtract(
                BigDecimal.valueOf(b.z)
            );

            this.distance = deltaX
                .multiply(deltaX)
                .add(deltaY.multiply(deltaY))
                .add(deltaZ.multiply(deltaZ))
                .sqrt(new MathContext(10));
        }

        public Position getA() {
            return this.a;
        }

        public Position getB() {
            return this.b;
        }

        public BigDecimal distance() {
            return this.distance;
        }

        @Override
        public String toString() {
            return "Pair : " + this.a + " : " + this.b + " : " + this.distance;
        }
    }

    static Comparator<Pair> comp = (a, b) ->
        a.distance().subtract(b.distance()).signum();

    public Day8(int dayNumber, String extension) {
        super(dayNumber, extension);
    }

    @Override
    public void run1() {
        List<Position> positions = this.parseInput();
        PriorityQueue<Pair> queue = buildDistanceQueue(positions);
        List<Set<Position>> groups = getInitialGroups(positions);

        int count;
        if (positions.size() < 30) {
            count = 10;
        } else {
            count = 1000;
        }
        for (int i = 0; i < count; ++i) {
            consolidateStep(queue, groups);
        }

        groups.sort((gg1, gg2) -> gg2.size() - gg1.size());
        int result = groups
            .stream()
            .limit(3)
            .map(g -> g.size())
            .reduce((a, b) -> a * b)
            .get();
        IO.println(result);
    }

    @Override
    public void run2() {
        List<Position> positions = this.parseInput();
        PriorityQueue<Pair> queue = buildDistanceQueue(positions);
        List<Set<Position>> groups = getInitialGroups(positions);

        IO.println(groups.size());
        Pair joined = queue.peek();
        while (groups.size() > 1) {
            joined = this.consolidateStep(queue, groups);
            IO.println(joined);
        }

        IO.println(
            BigInteger.valueOf(joined.getA().x).multiply(
                BigInteger.valueOf(joined.getB().x)
            )
        );
    }

    private PriorityQueue<Pair> buildDistanceQueue(List<Position> positions) {
        PriorityQueue<Pair> queue = new PriorityQueue<>(comp);

        for (int i = 0; i < positions.size(); ++i) {
            for (int j = i + 1; j < positions.size(); ++j) {
                Pair p = new Pair(positions.get(i), positions.get(j));
                queue.add(p);
            }
        }
        return queue;
    }

    private List<Set<Position>> getInitialGroups(List<Position> positions) {
        List<Set<Position>> groups = new ArrayList<>();
        for (int i = 0; i < positions.size(); ++i) {
            groups.add(new HashSet<>(Set.of(positions.get(i))));
        }
        return groups;
    }

    private Pair consolidateStep(
        PriorityQueue<Pair> queue,
        List<Set<Position>> groups
    ) {
        Pair p = queue.remove();

        Set<Position> g1 = groups
            .stream()
            .filter(s -> s.contains(p.getA()))
            .findFirst()
            .get();
        Set<Position> g2 = groups
            .stream()
            .filter(s -> s.contains(p.getB()))
            .findFirst()
            .get();

        if (g1 == g2) {
            // do nothing
        } else {
            g1.addAll(g2);
            groups.remove(g2);
        }
        return p;
    }

    private List<Position> parseInput() {
        return this.getInput()
            .map(line -> line.split(","))
            .map((String[] strs) ->
                Arrays.stream(strs)
                    .map(x -> Integer.parseInt(x))
                    .mapToInt(Integer::intValue)
                    .toArray()
            )
            .map(xyz -> new Position(xyz[0], xyz[1], xyz[2]))
            .toList();
    }
}
