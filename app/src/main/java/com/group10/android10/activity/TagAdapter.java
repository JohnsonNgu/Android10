package com.group10.android10.activity;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.group10.android10.R;
import com.group10.android10.model.Album;
import com.group10.android10.model.Photo;
import com.group10.android10.model.PhotoLibrary;
import com.group10.android10.model.PhotoStorageManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TagAdapter extends RecyclerView.Adapter<TagViewHolder> {

    private final PhotoLibrary library = PhotoLibrary.getInstance();
    private Context context;
    private Album album;
    private Photo photo;
    private List<String> tags;

    public void updateView() {
        tags.clear();
        for (String key : photo.getTags().keySet()) {
            for (String value : photo.getTags().get(key)) {
                this.tags.add(key + "=" + value);
            }
        }
        notifyDataSetChanged();
    }

    public TagAdapter(Context context, Album album, Photo photo) {
        this.context = context;
        this.album = library.findAlbum(album.getAlbumName());
        this.photo = this.album.findPhoto(photo.getFilePath());
        this.tags = new ArrayList<>();
        for (String key : photo.getTags().keySet()) {
            for (String value : photo.getTags().get(key)) {
                this.tags.add(key + "=" + value);
            }
        }
    }

    @NonNull
    @Override
    public TagViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.tag_recycler_item, parent, false);
        return new TagViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TagViewHolder holder, int position) {

        String tag = tags.get(position);

        holder.recycle_tag_text.setText(tag);

        holder.delete_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(context)
                        .setTitle("Delete Tag")
                        .setMessage("Are you sure you want to delete this tag?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            String[] delete_pair = tag.split("=");
                            photo.removeTag(delete_pair[0], delete_pair[1]);
                            PhotoStorageManager.saveFile(context);
                            updateView();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return tags.size();
    }


}

class TagViewHolder extends RecyclerView.ViewHolder {
    CardView recycle_card;
    ImageView delete_image;
    TextView recycle_tag_text;
    public TagViewHolder(@NonNull View itemView) {
        super(itemView);

        recycle_tag_text = itemView.findViewById(R.id.tag_text);
        recycle_card = itemView.findViewById(R.id.tag_recycler_card);
        delete_image = itemView.findViewById(R.id.tag_delete);
    }
}