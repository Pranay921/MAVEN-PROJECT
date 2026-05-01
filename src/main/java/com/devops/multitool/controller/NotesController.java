package com.devops.multitool.controller;

import com.devops.multitool.model.Note;
import com.devops.multitool.util.JsonUtil;
import com.google.gson.reflect.TypeToken;
import com.google.gson.Gson;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the Notes Manager tool.
 * Provides CRUD operations with file-based storage.
 */
public class NotesController {

    private static final String NOTES_DIR = System.getProperty("user.home")
            + File.separator + ".devops-multitool";
    private static final String NOTES_FILE = NOTES_DIR + File.separator + "notes.json";
    private final Gson gson = new Gson();

    public NotesController() {
        // Ensure the storage directory exists
        try {
            Files.createDirectories(Paths.get(NOTES_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Save a new note.
     */
    public void saveNote(Note note) {
        List<Note> notes = loadNotes();
        notes.add(note);
        writeNotes(notes);
    }

    /**
     * Load all saved notes.
     */
    public List<Note> loadNotes() {
        try {
            Path path = Paths.get(NOTES_FILE);
            if (!Files.exists(path)) {
                return new ArrayList<>();
            }
            String content = Files.readString(path);
            if (content.isBlank()) {
                return new ArrayList<>();
            }
            Type listType = new TypeToken<ArrayList<Note>>() {}.getType();
            List<Note> notes = gson.fromJson(content, listType);
            return notes != null ? notes : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Delete a note by index.
     */
    public void deleteNote(int index) {
        List<Note> notes = loadNotes();
        if (index >= 0 && index < notes.size()) {
            notes.remove(index);
            writeNotes(notes);
        }
    }

    /**
     * Update a note at the given index.
     */
    public void updateNote(int index, Note updatedNote) {
        List<Note> notes = loadNotes();
        if (index >= 0 && index < notes.size()) {
            notes.set(index, updatedNote);
            writeNotes(notes);
        }
    }

    /**
     * Write notes list to file.
     */
    private void writeNotes(List<Note> notes) {
        try {
            String json = gson.toJson(notes);
            Files.writeString(Paths.get(NOTES_FILE), json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
