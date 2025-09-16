package com.biblequiz.util;

import com.biblequiz.model.User;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.*;

public class UserManager {

    private static UserManager instance;

    // Path in user home directory for saving/loading
    private static final Path USER_DATA_PATH = Paths.get(System.getProperty("user.home"), ".biblequiz", "users.json");

    private static Map<String, User> users = new HashMap<>();
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    static {
        loadUsers();
    }

    public static UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

    public static List<User> loadUsers() {
        // Try to load from user data file (writable location)
        if (Files.exists(USER_DATA_PATH)) {
            try (Reader reader = Files.newBufferedReader(USER_DATA_PATH)) {
                Type type = new TypeToken<Map<String, User>>() {}.getType();
                users = gson.fromJson(reader, type);
                if (users == null) users = new HashMap<>();
                return new ArrayList<>(users.values());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Fallback: load from resource inside jar (read-only default data)
        try (InputStream input = UserManager.class.getResourceAsStream("/com/biblequiz/data/users.json")) {
            if (input != null) {
                try (Reader reader = new InputStreamReader(input)) {
                    Type type = new TypeToken<Map<String, User>>() {}.getType();
                    users = gson.fromJson(reader, type);
                    if (users == null) users = new HashMap<>();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ArrayList<>(users.values());
    }

    public static void saveUsers() {
        try {
            // Make sure parent directories exist
            Files.createDirectories(USER_DATA_PATH.getParent());

            try (Writer writer = Files.newBufferedWriter(USER_DATA_PATH)) {
                gson.toJson(users, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
