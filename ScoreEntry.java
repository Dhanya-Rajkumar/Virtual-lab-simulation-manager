package virtuallab;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScoreEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    public final String experiment;
    public final int score;
    public final LocalDateTime timestamp;

    public ScoreEntry(String experiment, int score, LocalDateTime timestamp) {
        this.experiment = experiment;
        this.score = score;
        this.timestamp = timestamp;
    }

    public String formattedTimestamp() {
        return timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public String toString() {
        return experiment + " : " + score + " @ " + formattedTimestamp();
    }
}
