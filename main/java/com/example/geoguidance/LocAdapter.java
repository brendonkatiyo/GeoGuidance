package com.example.geoguidance;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LocAdapter extends RecyclerView.Adapter<LocAdapter.LocationViewHolder> {

    private List<Location> locations;
    private OnDeleteClickListener deleteListener;
    public interface OnNavigateClickListener {
        void onNavigateClick(Location location);
    }

    private OnNavigateClickListener navigateListener;
    public interface OnDeleteClickListener {
        void onDeleteClick(Location location);
    }

    public LocAdapter(List<Location> locations, OnDeleteClickListener deleteListener, OnNavigateClickListener navigateListener) {
        this.locations = locations;
        this.deleteListener = deleteListener;
        this.navigateListener = navigateListener;
    }

    public void setLocations(List<Location> locations) {
        this.locations = locations;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LocationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_location, parent, false);
        return new LocationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LocationViewHolder holder, int position) {
        Location location = locations.get(position);
        holder.tvName.setText(location.name);
        holder.tvType.setText(location.type);
        holder.tvDescription.setText(location.description);
        holder.tvCoords.setText("Lat: " + location.latitude + ", Lng: " + location.longitude);

        // Delete button
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDeleteClick(location));

        // Navigate button - opens directions in Google Maps or any map app
        holder.btnNavigate.setOnClickListener(v -> {
            if (navigateListener != null) {
                navigateListener.onNavigateClick(location);
            }
        });
    }

    @Override
    public int getItemCount() {
        return locations != null ? locations.size() : 0;
    }

    static class LocationViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvType, tvDescription, tvCoords;
        Button btnDelete, btnNavigate;

        public LocationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvType = itemView.findViewById(R.id.tvType);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvCoords = itemView.findViewById(R.id.tvCoords);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnNavigate = itemView.findViewById(R.id.btnNavigate);
        }
    }
}