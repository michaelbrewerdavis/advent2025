
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

class Day1 extends Day {

    public record Move(String direction, int amount) {

    }

    public Day1(int dayNumber, String extension) {
        super(dayNumber, extension);
    }

    @Override
    public void run1() {
        try {
            int position = 50;
            int zeroCount = 0;
            for (Move move : this.parseInput().toList()) {

                switch (move.direction()) {
                    case "L" ->
                        position -= move.amount();
                    case "R" ->
                        position += move.amount();
                }
                position = ((position % 100) + 100) % 100;

                if (position == 0) {
                    zeroCount++;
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
            int position = 50;
            int zeroCount = 0;
            for (Move move : this.parseInput().toList()) {

                switch (move.direction()) {
                    case "L" ->
                        position -= move.amount();
                    case "R" ->
                        position += move.amount();
                }
                int rawPosition = position;
                int passes;
                if (rawPosition >= 0) {
                    passes = (rawPosition / 100);
                } else {
                    passes = Math.abs(rawPosition) / 100 + 1;
                }
                position = ((position % 100) + 100) % 100;

                zeroCount += Math.abs(passes);
                if (position == 0) {
                    // zeroCount--;
                }
                // 7697 too high
                // 6506 too low
                IO.println("Move: " + move.direction() + move.amount() + " Raw: " + rawPosition + " Position: " + position + " Passes: " + passes + " Total: " + zeroCount);
            }
            IO.println(zeroCount);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    Stream<Move> parseInput() throws IOException {
        return this.getInput().map(line -> {
            String direction = line.substring(0, 1);
            int amount = Integer.parseInt(line.substring(1));
            return new Move(direction, amount);
        });
    }

}
