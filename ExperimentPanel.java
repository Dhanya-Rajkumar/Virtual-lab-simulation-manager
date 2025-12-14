package virtuallab;

import javax.swing.*;

/**
 * Base for each experiment panel so we can add shared helpers later.
 */
public abstract class ExperimentPanel extends JPanel {
    protected final User user;
    protected final String experimentName;

    public ExperimentPanel(User user, String name) {
        this.user = user;
        this.experimentName = name;
    }
}
