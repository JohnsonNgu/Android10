package com.group10.android10.activity;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.group10.android10.R;
import com.group10.android10.model.Album;

import java.net.URI;
import java.util.List;

public class Adapter extends RecyclerView.Adapter<MyViewHolder> {

    private Context context;
    private List<Album> albumList;
    private OnAlbumEditListener editListener;

    public void setSearchList(List<Album> albumList) {
        this.albumList = albumList;
        notifyDataSetChanged();
    }

    public void updateView(List<Album> albumList) {
        this.albumList = albumList;
        notifyDataSetChanged();
    }

    public Adapter(Context context, List<Album> albumList, OnAlbumEditListener editListener) {
        this.context = context;
        this.albumList = albumList;
        this.editListener = editListener;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.album_recycler_item, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        String thumbnailPath = albumList.get(position).getThumbnailPath();
        URI uri = null;
        if (thumbnailPath != null && !thumbnailPath.isBlank()) {
            uri = URI.create(thumbnailPath);
        }
        int port = 0;
        if (uri != null) {
            port = uri.getPort();
        } else {
            port = R.drawable.ic_launcher_foreground;
        }

        holder.recycle_image.setImageResource(port);
        holder.recycle_name.setText(albumList.get(position).getAlbumName());

        holder.recycle_card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, PhotoActivity.class);
                intent.putExtra("Album", albumList.get(position));

                context.startActivity(intent);
            }
        });

        holder.recycle_edit.setOnClickListener(v -> {
            editListener.onEditClick(albumList.get(position));
        });
    }

    @Override
    public int getItemCount() {
        return albumList.size();
    }
}

class MyViewHolder extends RecyclerView.ViewHolder {

    ImageView recycle_image;
    TextView recycle_name;
    Button recycle_edit;
    CardView recycle_card;
    public MyViewHolder(@NonNull View itemView) {
        super(itemView);

        recycle_image = itemView.findViewById(R.id.recycler_album_image);
        recycle_name = itemView.findViewById(R.id.recycler_album_name);
        recycle_edit = itemView.findViewById(R.id.recycler_album_edit);
        recycle_card = itemView.findViewById(R.id.recycler_album_card);
    }
}