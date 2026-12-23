package com.mh.molahaza;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class NotesStore {
    private static final String FILE = "notes.json";
    private final File file;

    public NotesStore(Context ctx) {
        this.file = new File(ctx.getFilesDir(), FILE);
    }

    public synchronized List<Note> load() {
        List<Note> out = new ArrayList<>();
        if (!file.exists()) return out;
        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(isr)) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            String raw = sb.toString().trim();
            if (raw.isEmpty()) return out;
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                out.add(Note.fromJson(arr.getJSONObject(i)));
            }
        } catch (Exception ignored) {
            return out;
        }
        sort(out);
        return out;
    }

    public synchronized void save(List<Note> notes) {
        JSONArray arr = new JSONArray();
        for (Note n : notes) {
            try {
                arr.put(n.toJson());
            } catch (JSONException ignored) {
            }
        }
        try (FileOutputStream fos = new FileOutputStream(file, false)) {
            fos.write(arr.toString().getBytes(StandardCharsets.UTF_8));
            fos.flush();
        } catch (Exception ignored) {
        }
    }

    public static void sort(List<Note> notes) {
        Collections.sort(notes, new Comparator<Note>() {
            @Override
            public int compare(Note a, Note b) {
                return Long.compare(b.updatedAt, a.updatedAt);
            }
        });
    }
}
