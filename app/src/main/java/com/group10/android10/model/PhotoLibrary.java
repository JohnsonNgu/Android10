package com.group10.android10.model;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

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

}
