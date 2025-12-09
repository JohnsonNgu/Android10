package com.group10.android10.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.group10.android10.R;
import com.group10.android10.model.Album;
import com.group10.android10.model.Photo;
import com.group10.android10.model.PhotoLibrary;
import com.group10.android10.model.PhotoStorageManager;

import java.io.File;
import java.util.Arrays;
import java.util.Objects;

public class PhotoDisplayActivity extends AppCompatActivity {

    private final PhotoLibrary library = PhotoLibrary.getInstance();
    private Album album;
    private Photo photo;
    private ImageView imageView;
    private TextView tags;
    private TextView file_name;

    private ActivityResultLauncher<Intent> editTagLauncher;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.photo_display_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.photo_display), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imageView = findViewById(R.id.photo_display_image_view);
        file_name = findViewById(R.id.photo_display_file_name);
        tags = findViewById(R.id.photo_display_tag_list);

        Bundle bundle = getIntent().getExtras();

        if (bundle != null) {
            album = library.findAlbum(bundle.getSerializable("Album", Album.class).getAlbumName());
            photo = album.findPhoto(bundle.getSerializable("Photo", Photo.class).getFilePath());
        }

        if (photo != null) {
            Uri uri = Uri.parse(photo.getFilePath());
            imageView.setImageURI(uri);
            file_name.setText(new File(uri.getPath()).getName());
            if (!photo.getTags().isEmpty()) {
                setTagText();
            }
        }


    }


    public void onBackButtonPressed(View view) {
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    public void onSetThumbnailButtonPressed(View view) {
        album.setThumbnailPath(photo.getFilePath());
        PhotoStorageManager.saveFile(this);

        new AlertDialog.Builder(this)
                .setMessage("Photo was set as thumbnail")
                .setPositiveButton("Ok", null)
                .show();
    }

    public void onMoveToButtonPressed(View view) {
        String[] allAlbums = new String[library.getAlbums().size()];
        for (int i = 0; i < allAlbums.length; i++) {
            if (library.getAlbums().get(i).hasFile(photo)) {
                continue;
            }
            allAlbums[i] = library.getAlbums().get(i).getAlbumName();
        }
        String[] finalAlbums = Arrays.stream(allAlbums)
                                        .filter(Objects::nonNull)
                                        .toArray(String[]::new);
        new AlertDialog.Builder(this)
                .setTitle("Move to Album")
                .setSingleChoiceItems(finalAlbums, -1, null)
                .setPositiveButton("Move", (dialog, which) -> {
                    int index = ((AlertDialog) dialog).getListView().getCheckedItemPosition();
                    if (index != -1) {
                        Album target = library.findAlbum(finalAlbums[index]);

                        album.movePhoto(target, photo);
                        PhotoStorageManager.saveFile(this);

                        finish();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void onEditTagsButtonPressed(View view) {
        Intent intent = new Intent(this, EditTagActivity.class);
        intent.putExtra("Album", album);
        intent.putExtra("Photo", photo);

        startActivity(intent);
    }

    private void setTagText() {

        StringBuilder text = new StringBuilder();

        for (String key : photo.getTags().keySet()) {
            for (String value : photo.getTags().get(key)) {
                text.append(key + "=" + value + "\n");
            }
        }

        if (text.isEmpty()) {
            text.append("No Tags");
        }

        tags.setText(text);
    }

    @Override
    protected void onResume() {
        super.onResume();

        setTagText();
    }
}
