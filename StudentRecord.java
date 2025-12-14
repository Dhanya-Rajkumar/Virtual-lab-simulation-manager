package virtuallab;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentRecord implements Serializable {
    private static final long serialVersionUID = 2L;
    public String username;
    public Map<String, Integer> bestScores = new HashMap<>();
    public List<ScoreEntry> history = new ArrayList<>();

    public StudentRecord(String username) {
        this.username = username;
    }

    /**
     * Add an entry to history and update best score for the experiment.
     */
    public void addEntry(ScoreEntry e) {
        history.add(e);
        bestScores.put(e.experiment, Math.max(bestScores.getOrDefault(e.experiment, 0), e.score));
    }
}
