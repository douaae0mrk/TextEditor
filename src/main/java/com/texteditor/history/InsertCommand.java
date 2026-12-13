package com.texteditor.history;

import com.texteditor.editor.Editor;

public class InsertCommand implements Command{
    private enum State {
        CREATED , EXECUTED , UNDONE
    }
    private final Editor editor ;
    private final String text ;
    private int position ;
    private State state ;
    public InsertCommand(Editor editor , String text ){
        if(editor==null){
            throw new IllegalArgumentException("Editor cannot be null");
        }
        if(text==null){
            throw new IllegalArgumentException("Text cannot be null");
        }
        if(text.isEmpty() ){
            throw new IllegalArgumentException("Text cannot be empty");
        }
        this.editor= editor ;
        this.text = text ;
        state = State.CREATED ;
    }

    @Override
    public void execute() {
        if(state == State.CREATED){
            if(!editor.hasSelection()){
                position= editor.getCursorPosition();
                editor.insertText(text);
                state=State.EXECUTED;
            }else {
                throw new IllegalStateException("Cannot insert text with an active selection");
            }
        }else{
            throw new IllegalStateException("Command has already been executed");
        }
    }
    @Override
    public void undo() {
        if(state == State.EXECUTED){
            editor.deleteText(position, position + text.length());
            state=State.UNDONE;
        } else{
            throw new IllegalStateException("Command is not in executed state");
        }
    }
    @Override
    public void redo() {
        if(state == State.UNDONE){
                editor.replaceText(position , position , text );
                state= State.EXECUTED;
        }else{
            throw new IllegalStateException("Command is not in undone state");

        }
    }
}