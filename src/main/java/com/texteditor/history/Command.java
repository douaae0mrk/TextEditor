package com.texteditor.history;
public interface Command {
    void execute() ;
    void undo() ;
    void redo () ;
}