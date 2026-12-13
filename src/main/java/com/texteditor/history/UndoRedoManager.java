package  com.texteditor.history;
import java.util.Deque;
import java.util.ArrayDeque;
public class UndoRedoManager {
    private final Deque<Command> undoStack;
    private final Deque<Command> redoStack;
    public UndoRedoManager(){
        undoStack = new ArrayDeque<>();
        redoStack = new ArrayDeque<>();
    }
    public void execute(Command command){
        if(command== null){
            throw new IllegalArgumentException("Command cannot be null");
        }
        command.execute();
            undoStack.push(command);
            redoStack.clear();
    }
    public void undo(){
        if(canUndo()){
            Command command = undoStack.peek();
            command.undo();
            undoStack.pop() ;
            redoStack.push(command);
        }
    }
    public void redo(){
        if(canRedo()){
            Command command = redoStack.peek();
            command.redo();
            redoStack.pop();
            undoStack.push(command);
        }
    }
    public boolean canUndo(){
        return !undoStack.isEmpty();
    }
    public boolean canRedo(){
        return !redoStack.isEmpty();
    }
    public int getUndoCount(){
        return undoStack.size() ;
    }
    public int getRedoCount() {
        return redoStack.size();
    }
    public void clear(){
        undoStack.clear();
        redoStack.clear();
    }
}