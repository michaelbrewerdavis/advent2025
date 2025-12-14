import java.math.BigInteger;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class Day5 extends Day {

    record Range(BigInteger start, BigInteger end) {
        public boolean contains(BigInteger value) {
            return value.compareTo(start) >= 0 && value.compareTo(end) <= 0;
        }

        public boolean overlaps(Range other) {
            return (
                this.start.compareTo(other.end) <= 0 &&
                other.start.compareTo(this.end) <= 0
            );
        }

        public Range combine(Range other) {
            return new Range(
                this.start.min(other.start),
                this.end.max(other.end)
            );
        }

        public BigInteger size() {
            return end.subtract(start).add(BigInteger.ONE);
        }
    }

    record Input(List<Range> ranges, List<BigInteger> values) {}

    public Day5(int dayNumber, String extension) {
        super(dayNumber, extension);
    }

    @Override
    public void run1() {
        Input input = parseInput();
        long valid = input
            .values()
            .stream()
            .filter(value -> {
                return input
                    .ranges()
                    .stream()
                    .anyMatch(range -> range.contains(value));
            })
            .count();
        IO.println(valid);
    }

    @Override
    public void run2() {
        Input input = parseInput();
        Set<Range> validRanges = this.consolidateRanges(input.ranges());
        BigInteger total = validRanges
            .stream()
            .map(Range::size)
            .reduce(BigInteger.ZERO, BigInteger::add);
        IO.println(total);
    }

    private Set<Day5.Range> consolidateRanges(List<Day5.Range> ranges) {
        Set<Range> toAdd = new HashSet<>(ranges);
        Set<Range> consolidated = new HashSet<>();

        while (!toAdd.isEmpty()) {
            Range next = toAdd.iterator().next();
            toAdd.remove(next);
            Optional<Range> overlapping = consolidated
                .stream()
                .filter(r -> r.overlaps(next))
                .findFirst();
            if (overlapping.isPresent()) {
                consolidated.remove(overlapping.get());
                Range combined = next.combine(overlapping.get());
                toAdd.add(combined);
            } else {
                consolidated.add(next);
            }
            IO.println(next);
            IO.println(toAdd);
            IO.println(consolidated);
        }
        return consolidated;
    }

    private Input parseInput() {
        List<String> lines = this.getInput().toList();
        int splitIndex = lines.indexOf("");
        List<Range> ranges = lines
            .subList(0, splitIndex)
            .stream()
            .map(line -> {
                String[] parts = line.split("-");
                return new Range(
                    new BigInteger(parts[0]),
                    new BigInteger(parts[1])
                );
            })
            .toList();

        List<BigInteger> values = lines
            .subList(splitIndex + 1, lines.size())
            .stream()
            .map(BigInteger::new)
            .toList();

        return new Input(ranges, values);
    }
}
