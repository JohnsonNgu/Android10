package com.group10.android10.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Album implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Photo> photos;

    private String albumName;

    private String thumbnailPath = "";

    public Album(String albumName) {
        this.albumName = albumName;
        photos = new ArrayList<>();
        thumbnailPath = "";
    }

    public Album(List<Photo> photos, String albumName) {
        this.photos = photos;
        this.albumName = albumName;
        if (photos != null && !photos.isEmpty()) {
            thumbnailPath = photos.get(0).getFilePath();
        } else  {
            thumbnailPath = "";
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

        if (photos.isEmpty()) {
            thumbnailPath = photo.getFilePath();
        }

        photos.add(photo);

    }

    public void removePhoto(Photo photo) {
        photos.remove(photo);
        if (thumbnailPath.equals(photo.getFilePath())) {
            if (photos.isEmpty()) {
                thumbnailPath = "";
            } else {
                thumbnailPath = photos.getFirst().getFilePath();
            }
        }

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

    public String getThumbnailPath() {
        return thumbnailPath;
    }

    public void setThumbnailPath(String thumbnailPath) {
        this.thumbnailPath = thumbnailPath;
    }

    public boolean hasFile(Photo photo) {
        for (Photo p : photos) {
            if (p.isSameFile(photo)) {
                return true;
            }
        }
        return false;
    }

    public Photo findPhoto(String filePath) {
        for (Photo p : photos) {
            if (p.getFilePath().equals(filePath)) {
                return p;
            }
        }
        return null;
    }

    public boolean equals(Object o) {
        if (!(o instanceof Album)) {
            return false;
        }
        Album album = (Album) o;
        return albumName.equals(album.getAlbumName()) && photos.equals(album.getPhotos()) && thumbnailPath.equals(album.getThumbnailPath());
    }
}
