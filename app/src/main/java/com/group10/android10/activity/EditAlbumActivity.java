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

import com.group10.android10.R;
import com.group10.android10.model.Album;
import com.group10.android10.model.PhotoLibrary;
import com.group10.android10.model.PhotoStorageManager;

public class EditAlbumActivity extends AppCompatActivity {

    enum result_dialog {
        DUPLICATE,
        EMPTY
    }

    private final PhotoLibrary library = PhotoLibrary.getInstance();

    public static final String ALBUM_NAME = "com.group10.android10.ALBUM_NAME";
    public static final String ALBUM_RENAME = "com.group10.android10.ALBUM_RENAME";
    public static final String DELETE_ALBUM = "com.group10.android10.DELETE_ALBUM";
    private EditText album_rename;
    private TextView album_name;
    Album album;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.edit_album_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.edit_album), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        album_rename = findViewById(R.id.edit_rename_text_field);
        album_name = findViewById(R.id.edit_album_name);

        Bundle bundle = getIntent().getExtras();

        if (bundle != null) {
            album = bundle.getSerializable("Album", Album.class);
        }

        if(album != null) {
            album_name.setText(album.getAlbumName());
        }

    }

    public void onRenameButtonPressed(View view) {
        String albumName = album_rename.getText().toString().trim();
        if (library.findAlbum(albumName) != null) {
            showErrorDialog(result_dialog.DUPLICATE);
            return;
        }

        if (albumName.isEmpty()) {
            showErrorDialog(result_dialog.EMPTY);
            return;
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra(ALBUM_NAME, album.getAlbumName());
        resultIntent.putExtra(ALBUM_RENAME, albumName);

        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private void showErrorDialog(result_dialog result_dialog) {
        switch (result_dialog) {
            case DUPLICATE:
                new AlertDialog.Builder(this)
                        .setMessage("This album name already exists.")
                        .setPositiveButton("OK", null)
                        .show();
                break;

            case EMPTY:
                new AlertDialog.Builder(this)
                        .setMessage("Album name field must not be empty.")
                        .setPositiveButton("OK", null)
                        .show();
                break;
        }
    }

    public void onCancelButtonPressed(View view) {
        finish();
    }

    public void onDeleteButtonPressed(View view) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Album")
                .setMessage("Are you sure you want to delete this album?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra(ALBUM_NAME, album.getAlbumName());
                    resultIntent.putExtra(DELETE_ALBUM, true);

                    setResult(RESULT_OK, resultIntent);
                    finish();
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
