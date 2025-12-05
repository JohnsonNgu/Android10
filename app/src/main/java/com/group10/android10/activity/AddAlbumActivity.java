package com.group10.android10.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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

public class AddAlbumActivity extends AppCompatActivity {

    enum result_dialog {
        DUPLICATE,
        EMPTY
    }

    private final PhotoLibrary library = PhotoLibrary.getInstance();

    public static final String ALBUM_NAME = "com.group10.android10.ALBUM_NAME";
    private Button cancel;
    private Button create;
    private EditText album_name;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.add_album_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.add_album), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        cancel = findViewById(R.id.add_album_cancel);
        create = findViewById(R.id.add_album_create);
        album_name = findViewById(R.id.album_name);
    }

    public void onCreateButtonPressed(View view) {
        String albumName = album_name.getText().toString().trim();
        if (library.findAlbum(albumName) != null) {
            showErrorDialog(result_dialog.DUPLICATE);
            return;
        }

        if (albumName.isEmpty()) {
            showErrorDialog(result_dialog.EMPTY);
            return;
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra(ALBUM_NAME, albumName);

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

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
