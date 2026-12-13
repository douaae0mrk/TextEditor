package  com.texteditor.history;
import com.texteditor.editor.Editor;
public class DeleteCommand implements Command {
    private enum State {CREATED, EXECUTED, UNDONE}
    private final Editor editor;
    private final int start;
    private final int end;
    private String deletedText;
    private int previousCursorPosition;
    private int previousSelectionStart;
    private int previousSelectionEnd;
    private State state;
    public DeleteCommand(Editor editor, int start, int end){
        if (editor == null ){
            throw new IllegalArgumentException("Editor cannot be null");
        }
        if(start < 0 || end<= start  || end > editor.getLength() ){
            throw new IllegalArgumentException("Invalid deletion range") ;
        }
        this.editor= editor ;
        this.start= start ;
        this.end= end;
        state = State.CREATED;
    }
    @Override
    public void execute(){
        if(state == State.CREATED){
            if(end <= editor.getLength()){
                previousCursorPosition= editor.getCursorPosition();
                previousSelectionEnd= editor.getSelectionEnd();
                previousSelectionStart= editor.getSelectionStart();
                deletedText  = editor.getText().substring(start, end);
                editor.deleteText(start,end);
                state= State.EXECUTED;
            }else{
                throw new IllegalArgumentException("Invalid deletion range");
            }
        }else{
            throw new IllegalStateException("Command has already been executed");
        }
    }
    @Override
    public void undo(){
        if(state == State.EXECUTED){
            editor.replaceText(start,start,deletedText);
            if(previousSelectionStart!=previousSelectionEnd) {
                editor.selectText(previousSelectionStart,previousSelectionEnd);
                editor.setCursorPosition(previousCursorPosition);

            }else {
                editor.setCursorPosition(previousCursorPosition);
                editor.clearSelection();
            }
            state= State.UNDONE;
        }else {
            throw new IllegalStateException("Command is not in executed state");
    }}

    @Override
    public void redo(){
        if(state == State.UNDONE){
                editor.deleteText(start,end);
                state= State.EXECUTED;
        }else{
            throw new IllegalStateException("Command is not in undone state");
        }
    }
}

