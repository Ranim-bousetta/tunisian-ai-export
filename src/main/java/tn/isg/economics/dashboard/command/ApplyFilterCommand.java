package tn.isg.economics.dashboard.command;

/** Applies a filter and can restore previous filter (undo). */
public class ApplyFilterCommand implements Command {
    private final String name;
    private final Runnable apply;
    private final Runnable restore;

    public ApplyFilterCommand(String name, Runnable apply, Runnable restore) {
        this.name = name;
        this.apply = apply;
        this.restore = restore;
    }

    @Override public void execute() { apply.run(); }
    @Override public void undo() { restore.run(); }
    @Override public String name() { return name; }
}
