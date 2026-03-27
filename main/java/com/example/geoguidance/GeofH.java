package com.example.geoguidance;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;
import java.util.Collections;

public class GeofH {

    private final Context context;
    private final GeofencingClient geofencingClient;

    public GeofH(Context context) {
        this.context = context;
        this.geofencingClient = LocationServices.getGeofencingClient(context);
    }

    public void addGeofence(String id, double latitude, double longitude, float radius) {
        // Save radius for this location
        context.getSharedPreferences("geofence_radii", Context.MODE_PRIVATE)
                .edit().putFloat(id, radius).apply();

        Geofence geofence = new Geofence.Builder()
                .setRequestId(id)
                .setCircularRegion(latitude, longitude, radius)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .build();

        GeofencingRequest request = new GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                .addGeofence(geofence)
                .build();

        try {
            geofencingClient.addGeofences(request, getPendingIntent())
                    .addOnSuccessListener(unused ->
                            android.util.Log.d("Geofence", "Geofence added: " + id))
                    .addOnFailureListener(e ->
                            android.util.Log.e("Geofence", "Failed to add geofence: " + e.getMessage()));
        } catch (SecurityException e) {
            android.util.Log.e("Geofence", "Security exception: " + e.getMessage());
        }
    }

    public void removeGeofence(String id) {
        geofencingClient.removeGeofences(Collections.singletonList(id));
    }

    private PendingIntent getPendingIntent() {
        Intent intent = new Intent(context, GeofBR.class);
        return PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE
        );
    }
}