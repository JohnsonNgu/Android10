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

public class SearchAdapter extends RecyclerView.Adapter<SearchViewHolder> {

    private final PhotoLibrary library = PhotoLibrary.getInstance();
    private Context context;
    private List<Photo> photoList;

    public void updateView(List<Photo> photoList) {
        this.photoList = photoList;
        notifyDataSetChanged();
    }

    public SearchAdapter(Context context) {
        this.context = context;
        this.photoList = library.getAllPhotos();
    }

    @NonNull
    @Override
    public SearchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.search_recycler_item, parent, false);
        return new SearchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchViewHolder holder, int position) {
        String thumbnailPath = photoList.get(position).getFilePath();
        Uri uri = null;
        if (thumbnailPath != null && !thumbnailPath.isBlank()) {
            uri = Uri.parse(thumbnailPath);
        }

        holder.recycle_image.setImageURI(uri);
    }

    @Override
    public int getItemCount() {
        return photoList.size();
    }


}

class SearchViewHolder extends RecyclerView.ViewHolder {

    ImageView recycle_image;
    CardView recycle_card;
    public SearchViewHolder(@NonNull View itemView) {
        super(itemView);

        recycle_image = itemView.findViewById(R.id.recycler_search_image);
        recycle_card = itemView.findViewById(R.id.recycler_search_card);
    }
}