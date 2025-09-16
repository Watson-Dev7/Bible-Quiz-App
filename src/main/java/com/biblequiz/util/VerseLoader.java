package com.biblequiz.util;

import com.biblequiz.model.Verse;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;

public class VerseLoader {

    public static List<Verse> loadVerses() {
        try (InputStreamReader reader = new InputStreamReader(
                VerseLoader.class.getResourceAsStream("/com/biblequiz/data/verses.json"))) {
            Type listType = new TypeToken<List<Verse>>() {}.getType();
            return new Gson().fromJson(reader, listType);
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}

