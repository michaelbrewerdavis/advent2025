import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;

class Day2 extends Day {

    record Range(BigInteger min, BigInteger max) {}

    public Day2(int dayNumber, String extension) {
        super(dayNumber, extension);
    }

    @Override
    public void run1() {
        try {
            int invalidCount = 0;
            BigInteger sum = BigInteger.ZERO;

            for (Range range : this.parseInput()) {
                for (
                    BigInteger i = range.min();
                    i.compareTo(range.max()) <= 0;
                    i = i.add(BigInteger.ONE)
                ) {
                    String str = i.toString();
                    if (str.length() % 2 == 0) {
                        String first = str.substring(0, str.length() / 2);
                        String second = str.substring(str.length() / 2);
                        if (first.equals(second)) {
                            invalidCount++;
                            sum = sum.add(i);
                        }
                    }
                }
            }
            IO.println(invalidCount);
            IO.println(sum);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run2() {
        try {
            int invalidCount = 0;
            BigInteger sum = BigInteger.ZERO;

            for (Range range : this.parseInput()) {
                for (
                    BigInteger i = range.min();
                    i.compareTo(range.max()) <= 0;
                    i = i.add(BigInteger.ONE)
                ) {
                    String str = i.toString();
                    for (int j = 1; j <= str.length() / 2; j++) {
                        if (str.length() % j == 0) {
                            String candidate = str
                                .substring(0, j)
                                .repeat(str.length() / j);
                            if (candidate.equals(str)) {
                                invalidCount++;
                                sum = sum.add(i);
                                break;
                            }
                        }
                    }
                }
            }
            IO.println(invalidCount);
            IO.println(sum);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Range> parseInput() throws IOException {
        return Arrays.stream(this.getInput().toList().get(0).split(","))
            .map(rangeStr -> {
                String[] parts = rangeStr.split("-");
                return new Range(
                    new BigInteger(parts[0]),
                    new BigInteger(parts[1])
                );
            })
            .toList();
    }
}
