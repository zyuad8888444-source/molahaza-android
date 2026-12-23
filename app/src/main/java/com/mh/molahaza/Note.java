package com.mh.molahaza;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.UUID;

public class Note {
    public final String id;
    public String title;
    public String body;
    public long createdAt;
    public long updatedAt;

    public Note(String title, String body) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.body = body;
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Note(String id, String title, String body, long createdAt, long updatedAt) {
        this.id = id;
        this.title = title;
        this.body = body;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("title", title);
        o.put("body", body);
        o.put("createdAt", createdAt);
        o.put("updatedAt", updatedAt);
        return o;
    }

    public static Note fromJson(JSONObject o) throws JSONException {
        return new Note(
                o.getString("id"),
                o.optString("title", ""),
                o.optString("body", ""),
                o.optLong("createdAt", System.currentTimeMillis()),
                o.optLong("updatedAt", System.currentTimeMillis())
        );
    }
}
