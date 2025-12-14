import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

class Day3 extends Day {

    public Day3(int dayNumber, String extension) {
        super(dayNumber, extension);
    }

    @Override
    public void run1() {
        try {
            int sum = this.parseInput()
                .map(digits -> {
                    int max = Collections.max(
                        digits.subList(0, digits.size() - 1)
                    );
                    int location = digits.indexOf(max);
                    int second = Collections.max(
                        digits.subList(location + 1, digits.size())
                    );
                    return max * 10 + second;
                })
                .reduce(0, Integer::sum);
            IO.println("Sum: " + sum);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run2() {
        try {
            BigInteger sum = this.parseInput()
                .map(digits -> {
                    List<Integer> remainder = digits;
                    BigInteger value = BigInteger.ZERO;
                    for (int i = 12; i > 0; i--) {
                        int max = Collections.max(
                            remainder.subList(0, remainder.size() - i + 1)
                        );
                        int index = remainder.indexOf(max);
                        value = value
                            .multiply(BigInteger.TEN)
                            .add(BigInteger.valueOf(max));
                        remainder = remainder.subList(
                            index + 1,
                            remainder.size()
                        );
                        IO.println(
                            max + "//" + index + "//" + value + "//" + remainder
                        );
                    }
                    return value;
                })
                .reduce(BigInteger.ZERO, BigInteger::add);
            IO.println("Sum: " + sum);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Stream<List<Integer>> parseInput() throws IOException {
        return this.getInput().map(line -> {
            return line
                .chars()
                .map(c -> c - '0')
                .boxed()
                .toList();
        });
    }
}
