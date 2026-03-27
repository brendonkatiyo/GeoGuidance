package com.example.geoguidance;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class MapFrag extends Fragment implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private LocViewModel locationViewModel;
    private FusedLocationProviderClient fusedLocationClient;
    private double currentLat = 0, currentLng = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.frag_map, container, false);

        locationViewModel = new ViewModelProvider(requireActivity()).get(LocViewModel.class);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        FloatingActionButton fabMyLocation = view.findViewById(R.id.fabMyLocation);
        fabMyLocation.setOnClickListener(v -> goToMyLocation());

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;

        if (ActivityCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
            googleMap.getUiSettings().setMyLocationButtonEnabled(false);
        } else {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }, 1);
        }

        goToMyLocation();

        googleMap.setOnMapLongClickListener(latLng -> showAddLocationDialog(latLng));

        // Observe saved locations and show markers + circles
        locationViewModel.getAllLocations().observe(getViewLifecycleOwner(), locations -> {
            if (locations != null && googleMap != null) {
                googleMap.clear();
                for (Location location : locations) {
                    LatLng latLng = new LatLng(location.latitude, location.longitude);
                    googleMap.addMarker(new MarkerOptions()
                            .position(latLng)
                            .title(location.name)
                            .snippet(location.description));
                    googleMap.addCircle(new CircleOptions()
                            .center(latLng)
                            .radius(location.radius)
                            .fillColor(0x224A90E2)
                            .strokeColor(0xFF4A90E2)
                            .strokeWidth(2f));
                }
            }
        });

        // Observe selected location for navigation
        locationViewModel.getSelectedLocation().observe(getViewLifecycleOwner(), location -> {
            if (location != null) {
                fusedLocationClient.getLastLocation().addOnSuccessListener(loc -> {
                    if (loc != null) {
                        currentLat = loc.getLatitude();
                        currentLng = loc.getLongitude();
                        drawRoute(currentLat, currentLng,
                                location.latitude, location.longitude, location.name);
                    } else {
                        Toast.makeText(requireContext(),
                                "Could not get your location", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void goToMyLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null && googleMap != null) {
                currentLat = location.getLatitude();
                currentLng = location.getLongitude();
                LatLng myLatLng = new LatLng(currentLat, currentLng);
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myLatLng, 15f));
            }
        });
    }

    private void drawRoute(double fromLat, double fromLng, double toLat, double toLng, String locationName) {
        String apiKey = "AIzaSyAjK64OmkDgQxGyF6xZ5-N3-b6DPMn6Xiw";
        String urlStr = "https://maps.googleapis.com/maps/api/directions/json?" +
                "origin=" + fromLat + "," + fromLng +
                "&destination=" + toLat + "," + toLng +
                "&mode=driving" +
                "&key=" + apiKey;

        Executors.newSingleThreadExecutor().execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(urlStr);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                int responseCode = connection.getResponseCode();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                responseCode >= 200 && responseCode < 300
                                        ? connection.getInputStream()
                                        : connection.getErrorStream()
                        )
                );

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                String jsonText = response.toString();
                android.util.Log.d("Directions", "Response: " + jsonText);

                JSONObject json = new JSONObject(jsonText);
                String status = json.optString("status", "UNKNOWN");
                String errorMessage = json.optString("error_message", "");

                if (!"OK".equals(status)) {
                    requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(),
                                    "Directions failed: " + status +
                                            (errorMessage.isEmpty() ? "" : " - " + errorMessage),
                                    Toast.LENGTH_LONG).show()
                    );
                    return;
                }

                JSONArray routes = json.getJSONArray("routes");
                if (routes.length() == 0) {
                    requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(),
                                    "No route found",
                                    Toast.LENGTH_SHORT).show()
                    );
                    return;
                }

                JSONObject route = routes.getJSONObject(0);
                JSONObject overviewPolyline = route.getJSONObject("overview_polyline");
                String encodedPolyline = overviewPolyline.getString("points");
                List<LatLng> points = decodePolyline(encodedPolyline);

                JSONObject leg = route.getJSONArray("legs").getJSONObject(0);
                String distance = leg.getJSONObject("distance").getString("text");
                String duration = leg.getJSONObject("duration").getString("text");

                requireActivity().runOnUiThread(() -> {
                    googleMap.clear();

                    googleMap.addPolyline(new PolylineOptions()
                            .addAll(points)
                            .width(10f)
                            .color(Color.parseColor("#4A90E2")));

                    LatLng destination = new LatLng(toLat, toLng);
                    googleMap.addMarker(new MarkerOptions()
                            .position(destination)
                            .title(locationName)
                            .snippet(distance + " • " + duration));

                    LatLngBounds.Builder builder = new LatLngBounds.Builder();
                    for (LatLng point : points) {
                        builder.include(point);
                    }
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 100));

                    Toast.makeText(requireContext(),
                            distance + " • " + duration,
                            Toast.LENGTH_LONG).show();
                });

            } catch (Exception e) {
                android.util.Log.e("Directions", "Error", e);
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(),
                                "Failed to get directions: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private List<LatLng> decodePolyline(String encoded) {
        List<LatLng> poly = new ArrayList<>();
        int index = 0, len = encoded.length();
        int lat = 0, lng = 0;
        while (index < len) {
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lat += dlat;
            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lng += dlng;
            poly.add(new LatLng(lat / 1e5, lng / 1e5));
        }
        return poly;
    }

    private void showAddLocationDialog(LatLng point) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Save Location");

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_loc, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etDialogName);
        EditText etDescription = dialogView.findViewById(R.id.etDialogDescription);
        TextView tvDialogRadius = dialogView.findViewById(R.id.tvDialogRadius);
        SeekBar seekBarDialogRadius = dialogView.findViewById(R.id.seekBarDialogRadius);

        final float[] selectedRadius = {200f};

        seekBarDialogRadius.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedRadius[0] = progress + 50;
                tvDialogRadius.setText((int) selectedRadius[0] + " meters");
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a name", Toast.LENGTH_SHORT).show();
                return;
            }

            float radius = selectedRadius[0];
            Location location = new Location(name, description, "Landmark",
                    point.latitude, point.longitude, radius);
            locationViewModel.insert(location);

            GeofH geofenceHelper = new GeofH(requireContext());
            geofenceHelper.addGeofence(name, point.latitude, point.longitude, radius);

            Toast.makeText(requireContext(), "✅ " + name + " saved!", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}