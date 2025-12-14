import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

class Day {

    protected int dayNumber;
    protected String extension;

    public Day(int dayNumber, String extension) {
        this.dayNumber = dayNumber;
        this.extension = extension;
    }

    public void run1() {}

    public void run2() {}

    protected Stream<String> getInput() {
        try {
            return Files.readAllLines(
                Paths.get("day" + this.dayNumber + "." + this.extension)
            ).stream();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
