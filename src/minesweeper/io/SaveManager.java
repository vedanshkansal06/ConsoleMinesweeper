package minesweeper.io;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import minesweeper.exception.PersistenceException;
import minesweeper.model.GameState;

/**
 * Saves and loads a game using Java object serialization.
 * Wraps the file streams in buffered streams for efficiency.
 */
public class SaveManager {
    private final File file;

    public SaveManager(String fileName) {
        this.file = new File(fileName);
    }

    public boolean exists() {
        return file.exists();
    }

    public void save(GameState state) throws PersistenceException {
        File folder = file.getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            throw new PersistenceException("Could not create the folder '" + folder.getPath() + "'.");
        }
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(file)))) {
            out.writeObject(state);
        } catch (IOException e) {
            throw new PersistenceException("Could not save the game: " + e.getMessage(), e);
        }
    }

    public GameState load() throws PersistenceException {
        if (!file.exists()) {
            throw new PersistenceException("No saved game found (" + file.getName() + ").");
        }
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            return (GameState) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new PersistenceException("The save file is damaged or unreadable: " + e.getMessage(), e);
        }
    }
}
