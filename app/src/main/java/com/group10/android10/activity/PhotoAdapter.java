package com.group10.android10.activity;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.group10.android10.R;
import com.group10.android10.model.Album;
import com.group10.android10.model.Photo;
import com.group10.android10.model.PhotoLibrary;
import com.group10.android10.model.PhotoStorageManager;

import java.net.URI;
import java.util.List;

public class PhotoAdapter extends RecyclerView.Adapter<PhotoViewHolder> {

    private final PhotoLibrary library = PhotoLibrary.getInstance();
    private Context context;
    private Album album;
    private List<Photo> photoList;

    public void updateView(List<Photo> photoList) {
        this.photoList = photoList;
        notifyDataSetChanged();
    }

    public PhotoAdapter(Context context, Album album) {
        this.context = context;
        this.album = library.findAlbum(album.getAlbumName());
        this.photoList = this.album.getPhotos();
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.photo_recycler_item, parent, false);
        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        String thumbnailPath = photoList.get(position).getFilePath();
        Uri uri = null;
        if (thumbnailPath != null && !thumbnailPath.isBlank()) {
            uri = Uri.parse(thumbnailPath);
        }

        holder.recycle_image.setImageURI(uri);

        holder.recycle_card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, PhotoDisplayActivity.class);
                intent.putExtra("Photo", photoList.get(position));
                intent.putExtra("Album", album);

                context.startActivity(intent);
            }
        });

        holder.delete_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(context)
                        .setTitle("Delete Photo")
                        .setMessage("Are you sure you want to delete this photo?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            album.removePhoto(photoList.get(position));
                            PhotoStorageManager.saveFile(context);
                            updateView(album.getPhotos());
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return photoList.size();
    }


}

class PhotoViewHolder extends RecyclerView.ViewHolder {

    ImageView recycle_image;
    CardView recycle_card;
    ImageView delete_image;
    public PhotoViewHolder(@NonNull View itemView) {
        super(itemView);

        recycle_image = itemView.findViewById(R.id.recycler_photo_image);
        recycle_card = itemView.findViewById(R.id.recycler_photo_card);
        delete_image = itemView.findViewById(R.id.photo_recycler_delete);
    }
}