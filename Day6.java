import java.math.BigInteger;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Day6 extends Day {

    record Input(List<List<String>> data, List<String> operations) {}

    record Input1(List<List<BigInteger>> data, List<String> operations) {}

    record Operation(List<BigInteger> args, String operation) {
        public BigInteger result() {
            switch (operation) {
                case "+" -> {
                    return args
                        .stream()
                        .reduce(BigInteger.ZERO, BigInteger::add);
                }
                case "*" -> {
                    return args
                        .stream()
                        .reduce(BigInteger.ONE, BigInteger::multiply);
                }
                default -> throw new IllegalArgumentException(
                    "Unknown operation: " + operation
                );
            }
        }
    }

    public Day6(int dayNumber, String extension) {
        super(dayNumber, extension);
    }

    @Override
    public void run1() {
        Input input = parseInput();
        Input1 input1 = convertToInput1(input);

        BigInteger result = this.regroup1(input1)
            .map(Operation::result)
            .reduce(BigInteger.ZERO, BigInteger::add);
        IO.println(result);
    }

    private Input1 convertToInput1(Input input) {
        return new Input1(
            input
                .data()
                .stream()
                .map(l -> {
                    return l
                        .stream()
                        .map(s -> s.strip())
                        .map(BigInteger::new)
                        .toList();
                })
                .toList(),
            input.operations()
        );
    }

    private Stream<Operation> regroup1(Input1 input) {
        return IntStream.range(0, input.operations().size()).mapToObj(i -> {
            String operation = input.operations().get(i);
            List<BigInteger> args = input
                .data()
                .stream()
                .map(row -> row.get(i))
                .toList();
            return new Operation(args, operation);
        });
    }

    @Override
    public void run2() {
        Input input = parseInput();
        List<Operation> operations = this.regroup2(input);
        BigInteger result = operations
            .stream()
            .map(Operation::result)
            .reduce(BigInteger.ZERO, BigInteger::add);

        IO.println(result);
    }

    private List<Operation> regroup2(Input input) {
        return IntStream.range(0, input.operations().size())
            .mapToObj(i -> {
                String operation = input.operations().get(i);
                List<BigInteger> args = this.transpose(
                    input
                        .data()
                        .stream()
                        .map(row -> row.get(i))
                        .toList()
                );
                return new Operation(args, operation);
            })
            .toList();
    }

    private List<BigInteger> transpose(List<String> rows) {
        return IntStream.range(0, rows.get(0).length())
            .mapToObj(i -> {
                StringBuilder sb = new StringBuilder();
                for (String row : rows) {
                    sb.append(row.charAt(i));
                }
                String num = sb.toString().strip();
                if (num.isEmpty()) {
                    return null;
                } else {
                    return new BigInteger(num);
                }
            })
            .filter(s -> s != null)
            .toList();
    }

    private Input parseInput() {
        List<String> lines = this.getInput().toList();
        List<MatchResult> fullOperations = Pattern.compile("[+*]\\s+")
            .matcher(lines.get(lines.size() - 1))
            .results()
            .toList();

        List<String> operations = fullOperations
            .stream()
            .map(r -> r.group())
            .map(s -> s.strip())
            .toList();
        List<List<String>> data = lines
            .subList(0, lines.size() - 1)
            .stream()
            .map(line -> {
                return fullOperations
                    .stream()
                    .map(r -> {
                        int start = r.start();
                        int end = r.end();
                        return line.substring(start, end);
                    })
                    .toList();
            })
            .toList();
        return new Input(data, operations);
    }
}
