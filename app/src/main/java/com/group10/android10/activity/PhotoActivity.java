package com.group10.android10.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.group10.android10.R;
import com.group10.android10.model.Album;
import com.group10.android10.model.Photo;
import com.group10.android10.model.PhotoLibrary;
import com.group10.android10.model.PhotoStorageManager;

import java.net.URI;
import java.util.List;

public class PhotoActivity extends AppCompatActivity {

    private final PhotoLibrary library = PhotoLibrary.getInstance();
    TextView album_name;
    RecyclerView recyclerView;
    PhotoAdapter photoAdapter;
    Album album;

    private ActivityResultLauncher<String[]> photoPicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.photo_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.photo), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        album_name = findViewById(R.id.photo_view_album_name);
        recyclerView = findViewById(R.id.recycler_photos);

        Bundle bundle = getIntent().getExtras();

        if (bundle != null) {
            album = bundle.getSerializable("Album", Album.class);
        }

        if (album != null) {
            album = library.findAlbum(album.getAlbumName());
            album_name.setText(album.getAlbumName());
        }

        photoPicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {

                        try {
                            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } catch (Exception e) {
                            System.out.println(1);
                        }
                        Photo photo = new Photo(uri.toString());
                        album.addPhoto(photo);
                        if (album.getThumbnailPath().isBlank()) {
                            album.setThumbnailPath(uri.toString());
                        }
                        PhotoStorageManager.saveFile(this);
                        photoAdapter.updateView(album.getPhotos());
                    }
                }
        );


        GridLayoutManager gridLayoutManager = new GridLayoutManager(PhotoActivity.this, 2);
        recyclerView.setLayoutManager(gridLayoutManager);

        photoAdapter = new PhotoAdapter(this, album);
        recyclerView.setAdapter(photoAdapter);
    }


    public void onBackButtonPressed(View view) {
        finish();
    }

    public void onAddPhotoButtonPressed(View view) {
        photoPicker.launch(new String[]{"image/*"});
    }

    public void onSlideshowButtonPressed(View view) {
        if (album.getPhotos().isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Album is empty, add photos to use slideshow")
                    .setPositiveButton("Ok", null)
                    .show();
            return;
        }

        Intent intent = new Intent(this, SlideshowActivity.class);
        intent.putExtra("Album", album);

        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();

        photoAdapter.updateView(album.getPhotos());
    }
}
