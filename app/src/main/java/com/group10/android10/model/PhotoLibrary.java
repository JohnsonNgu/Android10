package com.group10.android10.model;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PhotoLibrary implements Serializable {

    private List<Album> albums;

    private static PhotoLibrary instance;

    private PhotoLibrary() {
        albums = new ArrayList<>();
    }

    public List<Album> getAlbums() {
        return albums;
    }

    public static PhotoLibrary getInstance() {
        if (instance == null) {
            instance = new PhotoLibrary();
        }
        return instance;
    }

    public void setAlbums(List<Album> albums) {
        this.albums = albums;
    }

    public void addAlbum(Album album) {
        albums.add(album);
    }

    public void removeAlbum(String albumName) {

        albums.remove(findAlbum(albumName));
    }

    public void renameAlbum(String oldAlbum, String albumName) {
        Album a = findAlbum(oldAlbum);
        if (a != null) {
            a.renameAlbum(albumName);
        }
    }

    public Album findAlbum(String albumName) {
        for (Album album : albums) {
            if (album.getAlbumName().equals(albumName)) {
                return album;
            }
        }

        return null;
    }

    public List<Photo> getAllPhotos() {
        List<Photo> allPhotos = new ArrayList<>();
        for (Album album : albums) {
            allPhotos.addAll(album.getPhotos());
        }

        return allPhotos;
    }

    public Set<String> getAllTags() {
        List<Photo> allPhotos = getAllPhotos();

        Set<String> allTags = new HashSet<>();

        for (Photo photo : allPhotos) {
            for (String key : photo.getTags().keySet()) {
                for (String value : photo.getTags().get(key)) {
                    allTags.add(key+"="+value);
                }
            }
        }

        return allTags;
    }

    public Set<String> getAllTagValues() {
        List<Photo> allPhotos = getAllPhotos();

        Set<String> allTags = new HashSet<>();

        for (Photo photo : allPhotos) {
            for (String key : photo.getTags().keySet()) {
                allTags.addAll(photo.getTags().get(key));
            }
        }

        return allTags;
    }

    public Set<String> getAllTagLocationValues() {
        List<Photo> allPhotos = getAllPhotos();

        Set<String> allTags = new HashSet<>();

        for (Photo photo : allPhotos) {
            allTags.addAll(photo.getTags().get("location"));
        }

        return allTags;
    }

    public Set<String> getAllTagPersonValues() {
        List<Photo> allPhotos = getAllPhotos();

        Set<String> allTags = new HashSet<>();

        for (Photo photo : allPhotos) {
            allTags.addAll(photo.getTags().get("person"));
        }

        return allTags;
    }

}
