package com.group10.android10.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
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

public class EditTagActivity extends AppCompatActivity {

    enum result_dialog {
        DUPLICATE,
        EMPTY_KEY,
        EMPTY_NAME
    }

    private final PhotoLibrary library = PhotoLibrary.getInstance();
    Album album;
    Photo photo;
    RecyclerView recyclerView;
    TagAdapter tagAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.edit_tag_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.edit_tag), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.edit_tag_recycler_view);

        Bundle bundle = getIntent().getExtras();

        if (bundle != null) {
            album = library.findAlbum(bundle.getSerializable("Album", Album.class).getAlbumName());
            photo = album.findPhoto(bundle.getSerializable("Photo", Photo.class).getFilePath());
        }

        GridLayoutManager gridLayoutManager = new GridLayoutManager(EditTagActivity.this, 1);
        recyclerView.setLayoutManager(gridLayoutManager);

        tagAdapter = new TagAdapter(this, album, photo);
        recyclerView.setAdapter(tagAdapter);
    }

    private void showErrorDialog(result_dialog result_dialog) {
        switch (result_dialog) {
            case DUPLICATE:
                new AlertDialog.Builder(this)
                        .setMessage("This key-value pair already exists.")
                        .setPositiveButton("OK", null)
                        .show();
                break;
            case EMPTY_KEY:
                new AlertDialog.Builder(this)
                        .setMessage("Key name field must not be empty.")
                        .setPositiveButton("OK", null)
                        .show();
                break;
            case EMPTY_NAME:
                new AlertDialog.Builder(this)
                        .setMessage("Value name field must not be empty.")
                        .setPositiveButton("OK", null)
                        .show();
                break;
        }
    }

    public void onBackButtonPressed(View view) {
        finish();
    }

    public void onAddButtonPressed(View view) {
        EditText input = new EditText(this);

        input.setHint("Enter name");
        String[] tagKeyOptions = new String[2];
        tagKeyOptions[0] = "location";
        tagKeyOptions[1] = "person";
        new android.app.AlertDialog.Builder(this)
                .setTitle("Add Tag")
                .setSingleChoiceItems(tagKeyOptions, -1, null)
                .setView(input)
                .setPositiveButton("Add", (dialog, which) -> {
                    int index = ((android.app.AlertDialog) dialog).getListView().getCheckedItemPosition();
                    if (index != -1) {
                        String key = tagKeyOptions[index];
                        String value = input.getText().toString().toLowerCase();
                        if (photo.hasTag(key, value)) {
                            showErrorDialog(result_dialog.DUPLICATE);
                            return;
                        }
                        if (value.isBlank()) {
                            showErrorDialog(result_dialog.EMPTY_NAME);
                            return;
                        }
                        photo.addTag(key, value);
                        tagAdapter.updateView();
                        PhotoStorageManager.saveFile(this);
                    } else {
                        showErrorDialog(result_dialog.EMPTY_KEY);
                    }

                })
                .setNegativeButton("Cancel", null)
                .show();

    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
