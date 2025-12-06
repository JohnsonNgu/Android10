package com.group10.android10.activity;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.group10.android10.R;
import com.group10.android10.model.Album;
import com.group10.android10.model.Photo;

import java.util.List;

public class SlideshowActivity extends AppCompatActivity {

    enum Direction {
        NEXT,
        PREVIOUS,
        START,
    }
    private int index;
    List<Photo> photos;
    ImageView imageView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.slideshow_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.slideshow), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        imageView = findViewById(R.id.slideshow_image);

        Bundle bundle = getIntent().getExtras();

        if (bundle != null) {
            photos = bundle.getSerializable("Album", Album.class).getPhotos();
        }

        displayImage(Direction.START);

    }

    private void displayImage(Direction direction) {
        switch (direction) {
            case NEXT:
                index++;
                break;
            case PREVIOUS:
                index--;
                break;
            case START:
                index = 0;
                break;
        }
        if (index >= photos.size()) {
            index = 0;
        }
        if (index < 0) {
            index = photos.size() - 1;
        }

        Photo photo = photos.get(index);

        imageView.setImageURI(Uri.parse(photo.getFilePath()));
    }



    public void onBackButtonPressed(View view) {
        finish();
    }

    public void onNextButtonPressed(View view) {
        displayImage(Direction.NEXT);
    }

    public void onPrevButtonPressed(View view) {
        displayImage(Direction.PREVIOUS);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

}
