package tn.isg.economics.dashboard.command;

/** Command pattern: undo/redo. */
public interface Command {
    void execute();
    void undo();
    String name();
}
