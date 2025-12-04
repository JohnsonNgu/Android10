package com.group10.android10.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Album implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Photo> photos;

    private String albumName;

    private Photo thumbnail;

    public Album(String albumName) {
        this.albumName = albumName;
        photos = new ArrayList<>();
        thumbnail = null;
    }

    public Album(List<Photo> photos, String albumName) {
        this.photos = photos;
        this.albumName = albumName;
        if (photos != null && !photos.isEmpty()) {
            thumbnail = photos.get(0);
        } else  {
            thumbnail = null;
        }
    }

    public List<Photo> getPhotos() {
        return photos;
    }

    public String getAlbumName() {
        return albumName;
    }

    public void addPhoto(Photo photo) {
        if (photos.contains(photo)) {
            return;
        }

        photos.add(photo);

    }

    public void removePhoto(Photo photo) {
        photos.remove(photo);
    }

    public void renameAlbum(String newName) {
        albumName = newName;
    }

    public void movePhoto(Album newAlbum, Photo photo) {
        removePhoto(photo);
        newAlbum.addPhoto(photo);
    }

    public void copyPhoto(Photo photo) {
        photos.add(photo);
    }

    public Photo getThumbnail() {
        if (photos.contains(thumbnail)) {
            return thumbnail;
        }
        if (!photos.isEmpty()) {
            thumbnail = photos.get(0);
            return thumbnail;
        }
        thumbnail = null;
        return null;
    }

    public void setThumbnail(Photo thumbnail) {
        this.thumbnail = thumbnail;
    }

    public boolean hasFile(Photo photo) {
        for (Photo p : photos) {
            if (p.isSameFile(photo)) {
                return true;
            }
        }
        return false;
    }

    public LocalDateTime getEarliestDate() {
        if (photos.isEmpty()) {
            return null;
        }

        Photo earliestPhoto = photos.get(0);
        for (Photo p : photos) {
            if (earliestPhoto.getDate().isAfter(p.getDate())) {
                earliestPhoto = p;
            }
        }
        return earliestPhoto.getDate();
    }

    public LocalDateTime getLatestDate() {
        if (photos.isEmpty()) {
            return null;
        }

        Photo oldestPhoto = photos.get(0);
        for (Photo p : photos) {
            if (oldestPhoto.getDate().isBefore(p.getDate())) {
                oldestPhoto = p;
            }
        }

        return oldestPhoto.getDate();
    }

    public boolean equals(Object o) {
        if (!(o instanceof Album)) {
            return false;
        }
        Album album = (Album) o;
        return albumName.equals(album.getAlbumName()) && photos.equals(album.getPhotos()) && thumbnail.equals(album.getThumbnail());
    }
}
