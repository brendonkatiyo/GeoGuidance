package com.example.geoguidance;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class AddLocFrag extends Fragment {

    private FusedLocationProviderClient fusedLocationClient;
    private double currentLat = 0, currentLng = 0;
    private TextView tvCurrentCoords;
    private float selectedRadius = 200f;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.frag_add_loc, container, false);

        tvCurrentCoords = view.findViewById(R.id.tvCurrentCoords);
        EditText etLocationName = view.findViewById(R.id.etLocationName);
        EditText etLocationDescription = view.findViewById(R.id.etLocationDescription);
        RadioGroup rgLocationType = view.findViewById(R.id.rgLocationType);
        Button btnSave = view.findViewById(R.id.btnSaveLocation);
        TextView tvRadiusValue = view.findViewById(R.id.tvRadiusValue);
        SeekBar seekBarRadius = view.findViewById(R.id.seekBarRadius);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        getCurrentLocation();

        seekBarRadius.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedRadius = progress + 50;
                tvRadiusValue.setText((int) selectedRadius + " meters");
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnSave.setOnClickListener(v -> {
            String name = etLocationName.getText().toString().trim();
            String description = etLocationDescription.getText().toString().trim();

            String type = "Favourite";
            int selectedId = rgLocationType.getCheckedRadioButtonId();
            if (selectedId == R.id.rbLandmark) type = "Landmark";
            else if (selectedId == R.id.rbOther) type = "Other";

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a location name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentLat == 0 && currentLng == 0) {
                Toast.makeText(requireContext(), "Still getting your location, please wait", Toast.LENGTH_SHORT).show();
                return;
            }

            Location location = new Location(name, description, type, currentLat, currentLng, selectedRadius);

            // Save via ViewModel
            LocViewModel viewModel = new ViewModelProvider(requireActivity()).get(LocViewModel.class);
            viewModel.insert(location);

            // Register geofence with selected radius
            GeofH geofenceHelper = new GeofH(requireContext());
            geofenceHelper.addGeofence(name, currentLat, currentLng, selectedRadius);

            Toast.makeText(requireContext(), "✅ Location saved!", Toast.LENGTH_SHORT).show();
            etLocationName.setText("");
            etLocationDescription.setText("");
            rgLocationType.check(R.id.rbFavourite);
        });

        return view;
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(loc -> {
            if (loc != null) {
                currentLat = loc.getLatitude();
                currentLng = loc.getLongitude();
                tvCurrentCoords.setText("Lat: " + currentLat + "\nLng: " + currentLng);
            }
        });
    }
}
