package com.example.geoguidance;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.concurrent.Executors;

public class LocFrag extends Fragment {

    private LocAdapter adapter;
    private LocViewModel locationViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.frag_loc, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        TextView tvEmpty = view.findViewById(R.id.tvEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Initialize ViewModel
        locationViewModel = new ViewModelProvider(requireActivity()).get(LocViewModel.class);

        adapter = new LocAdapter(new ArrayList<>(),
                // Delete listener
                location -> {
                    locationViewModel.delete(location);
                    GeofH geofenceHelper = new GeofH(requireContext());
                    geofenceHelper.removeGeofence(location.name);
                },
                // Navigate listener
                location -> {
                    locationViewModel.setSelectedLocation(location);
                    // Switch to map tab
                    requireActivity().findViewById(R.id.bottom_nav)
                            .performClick();
                    ((com.google.android.material.bottomnavigation.BottomNavigationView)
                            requireActivity().findViewById(R.id.bottom_nav))
                            .setSelectedItemId(R.id.nav_map);
                }
        );

        recyclerView.setAdapter(adapter);

        locationViewModel.getAllLocations().observe(getViewLifecycleOwner(), locations -> {
            adapter.setLocations(locations);
            if (locations == null || locations.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
            } else {
                tvEmpty.setVisibility(View.GONE);
            }
        });

        return view;
    }
}