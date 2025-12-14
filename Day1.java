import java.io.IOException;
import java.math.BigInteger;
import java.util.stream.Stream;

class Day1 extends Day {

    public static final BigInteger B100 = BigInteger.valueOf(100);

    public record Move(String direction, BigInteger amount) {}

    public Day1(int dayNumber, String extension) {
        super(dayNumber, extension);
    }

    @Override
    public void run1() {
        try {
            BigInteger position = BigInteger.valueOf(50);
            BigInteger zeroCount = BigInteger.ZERO;
            for (Move move : this.parseInput().toList()) {
                MoveResult r = this.move(position, move);

                position = r.position;

                if (position.equals(BigInteger.ZERO)) {
                    zeroCount = zeroCount.add(BigInteger.ONE);
                }
            }
            IO.println(zeroCount);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run2() {
        try {
            BigInteger position = BigInteger.valueOf(50);
            BigInteger zeroCount = BigInteger.ZERO;
            for (Move move : this.parseInput().toList()) {
                MoveResult r = this.move(position, move);

                position = r.position;
                zeroCount = zeroCount.add(r.passes);
            }
            IO.println(zeroCount);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    record MoveResult(BigInteger position, BigInteger passes) {}

    private MoveResult move(BigInteger position, Move m) {
        BigInteger rawPosition;
        switch (m.direction()) {
            case "L" -> rawPosition = position.subtract(m.amount());
            case "R" -> rawPosition = position.add(m.amount());
            default -> throw new RuntimeException();
        }
        BigInteger finalPosition = rawPosition.mod(B100).add(B100).mod(B100);

        BigInteger passes = rawPosition.abs().divide(B100);
        if (
            !position.equals(BigInteger.ZERO) &&
            rawPosition.compareTo(BigInteger.ZERO) <= 0
        ) {
            passes = passes.add(BigInteger.ONE);
        }

        return new MoveResult(finalPosition, passes);
    }

    Stream<Move> parseInput() throws IOException {
        return this.getInput().map(line -> {
            String direction = line.substring(0, 1);
            int amount = Integer.parseInt(line.substring(1));
            return new Move(direction, BigInteger.valueOf(amount));
        });
    }
}
