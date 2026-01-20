package tn.isg.economics.dashboard.command;

import java.util.ArrayDeque;
import java.util.Deque;

/** Manages undo/redo stacks. */
public class CommandManager {
    private final Deque<Command> undo = new ArrayDeque<>();
    private final Deque<Command> redo = new ArrayDeque<>();

    public void run(Command command) {
        command.execute();
        undo.push(command);
        redo.clear();
    }

    public void undo() {
        if (undo.isEmpty()) return;
        Command c = undo.pop();
        c.undo();
        redo.push(c);
    }

    public void redo() {
        if (redo.isEmpty()) return;
        Command c = redo.pop();
        c.execute();
        undo.push(c);
    }
}
