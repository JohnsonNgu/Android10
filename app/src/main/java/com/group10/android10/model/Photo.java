package com.group10.android10.model;

import java.io.File;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.*;

public class Photo implements Serializable {

    private final LocalDateTime date;

    private Map<String, List<String>> tags;

    private final String filePath;

    private String caption;

    public Photo(String filePath) {
        this.filePath = filePath;
        this.caption = "";
        this.tags = new HashMap<>();
        this.tags.put("location", new ArrayList<>());
        this.tags.put("person", new ArrayList<>());

        File f = new File(filePath.substring(6).replace("%20", " "));
        long time = f.lastModified() / 1000;
        ZoneOffset offset = ZoneId.systemDefault().getRules().getOffset(Instant.ofEpochSecond(System.currentTimeMillis() / 1000));
        this.date = LocalDateTime.ofEpochSecond(time, 0, offset);
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getDateTimeFormatted() {
        return date.getMonth() + " "
                + date.getDayOfMonth() + " "
                + date.getYear() + " "
                + date.getHour() + ":"
                + date.getMinute() + ":"
                + date.getSecond();
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public String getFilePath() {
        return filePath;
    }

    public Map<String, List<String>> getTags() {
        return tags;
    }

    public void setTags(Map<String, List<String>> tags) {
        this.tags = tags;
    }

    public void addTag(String key, String value) {
        tags.get(key).add(value);
    }

    public void removeTag(String key, String value) {
        tags.get(key).remove(value);
    }

    public boolean hasTag(String key, String value) {
        key = key.toLowerCase();
        value = value.toLowerCase();
        if (key.equals("*") && value.equals("*")) return true;
        if (key.equals("*")) {
            for (Map.Entry<String, List<String>> entry : tags.entrySet()) {
                if (entry.getValue().contains(value)) {
                    return true;
                }
            }
        }
        if (value.equals("*") && tags.containsKey(key)) {
            return true;
        }
        return tags.containsKey(key) && tags.get(key).contains(value);
    }

    public boolean isSameFile(Photo photo) {
        return this.filePath.equals(photo.getFilePath()) && this.date.equals(photo.getDate());
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Photo)) {
            return false;
        }
        Photo p = (Photo) o;

        return this.filePath.equals(p.getFilePath()) &&
                this.date.equals(p.date) &&
                this.caption.equals(p.caption) &&
                this.tags.equals(p.tags);
    }
}
