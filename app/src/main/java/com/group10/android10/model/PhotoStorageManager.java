package com.group10.android10.model;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class PhotoStorageManager {
    public static final String FILE_NAME = "photos.dat";

    public static void saveFile(Context context) {
        File file = new File(context.getFilesDir(), FILE_NAME);

        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream);

            objectOutputStream.writeObject(PhotoLibrary.getInstance());

            objectOutputStream.close();
            fileOutputStream.close();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public static PhotoLibrary loadFile(Context context) {
        File file = new File(context.getFilesDir(), FILE_NAME);
        PhotoLibrary library = PhotoLibrary.getInstance();

        if (!file.exists()) {
            return PhotoLibrary.getInstance();
        }

        try {
            ObjectInputStream objectInputStream = new ObjectInputStream(new FileInputStream(file));
            PhotoLibrary loaded = (PhotoLibrary) objectInputStream.readObject();

            if (loaded.getAlbums() != null) {
                library.setAlbums(loaded.getAlbums());
            }

            return library;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }
}
