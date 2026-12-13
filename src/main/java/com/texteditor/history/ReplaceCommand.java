package com.texteditor.history;

import com.texteditor.editor.Editor;

public class ReplaceCommand implements Command {
    private enum State {CREATED, EXECUTED, UNDONE}
    private final Editor editor;
    private final int start;
    private final int end;
    private final String newText;
    private String oldText;
    private int previousCursorPosition;
    private int previousSelectionStart;
    private int previousSelectionEnd;
    private State state;
    public ReplaceCommand(Editor editor, int start, int end, String newText){
        if (editor == null ){
            throw new IllegalArgumentException("Editor cannot be null");
        }
        if (newText == null ){
            throw new IllegalArgumentException("Text cannot be null");
        }
        if(start < 0 || end< start  || end > editor.getLength() ){
            throw new IllegalArgumentException("Invalid replacement range") ;
        }
        if(start==end && newText.isEmpty()){
            throw new IllegalArgumentException("Replacement cannot be empty for an empty range");
        }
        this.editor = editor ;
        this.start= start;
        this.end= end;
        this.newText= newText;
        state=State.CREATED;
    }
    @Override
    public void execute(){
        if(state == State.CREATED){
            if(end <= editor.getLength()){
                previousCursorPosition= editor.getCursorPosition();
                previousSelectionEnd= editor.getSelectionEnd();
                previousSelectionStart= editor.getSelectionStart();
                oldText  = editor.getText().substring(start, end);
                editor.replaceText(start,end,newText);
                state= State.EXECUTED;
            }else{
                throw new IllegalArgumentException("Invalid replacement range");            }
        }else{
            throw new IllegalStateException("Command has already been executed");
        }
    }
    @Override
    public void undo(){
        if(state == State.EXECUTED){
            editor.replaceText(start,start+newText.length(),oldText);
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
            editor.replaceText(start,end,newText);
            state= State.EXECUTED;
        }else{
            throw new IllegalStateException("Command is not in undone state");
        }
    }
}
