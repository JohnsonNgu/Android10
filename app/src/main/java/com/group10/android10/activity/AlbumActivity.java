package com.group10.android10.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.SearchView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.group10.android10.R;
import com.group10.android10.model.Album;
import com.group10.android10.model.PhotoLibrary;
import com.group10.android10.model.PhotoStorageManager;

import java.util.List;

public class AlbumActivity extends AppCompatActivity {

    private PhotoLibrary library;
    RecyclerView recyclerView;
    AlbumAdapter albumAdapter;
    SearchView searchView;

    private ActivityResultLauncher<Intent> addAlbumLauncher;
    private ActivityResultLauncher<Intent> editAlbumLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.album_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.album), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addAlbumLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {
                        String albumName = data.getStringExtra(AddAlbumActivity.ALBUM_NAME);
                        Album album = new Album(albumName);
                        library.addAlbum(album);

                        PhotoStorageManager.saveFile(this);
                        albumAdapter.updateView(library.getAlbums());
                    }
                }
            }
        );

        editAlbumLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            String albumName = data.getStringExtra(EditAlbumActivity.ALBUM_NAME);
                            String albumRename = data.getStringExtra(EditAlbumActivity.ALBUM_RENAME);
                            boolean deleteAlbum = data.getBooleanExtra(EditAlbumActivity.DELETE_ALBUM, false);
                            if (deleteAlbum) {
                                library.removeAlbum(albumName);
                            } else if (albumRename != null) {
                                library.renameAlbum(albumName, albumRename);
                            }

                            PhotoStorageManager.saveFile(this);
                            albumAdapter.updateView(library.getAlbums());
                        }
                    }
                }
        );

        loadFile();

        recyclerView = findViewById(R.id.recycler_view_albums);
        searchView = findViewById(R.id.search_view_photo);

        searchView.clearFocus();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }

            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }
        });

        GridLayoutManager gridLayoutManager = new GridLayoutManager(AlbumActivity.this, 1);
        recyclerView.setLayoutManager(gridLayoutManager);
        List<Album> albums = library.getAlbums();

        albumAdapter = new AlbumAdapter(this, albums, album -> {
            Intent intent = new Intent(this, EditAlbumActivity.class);
            intent.putExtra("Album", album);
            editAlbumLauncher.launch(intent);
        });
        recyclerView.setAdapter(albumAdapter);
    }

    private void loadFile() {
        library = PhotoStorageManager.loadFile(this);
    }

    public void addAlbumButtonClick(View view) {
        Intent intent = new Intent(this, AddAlbumActivity.class);

        addAlbumLauncher.launch(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();

        albumAdapter.updateView(library.getAlbums());
    }
}
