package com.example.geoguidance;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.List;
import java.util.concurrent.Executors;

public class LocViewModel extends AndroidViewModel {

    private final LocationD locationD;
    private final LiveData<List<Location>> allLocations;
    private final MutableLiveData<Location> selectedLocation = new MutableLiveData<>();

    public LocViewModel(@NonNull Application application) {
        super(application);
        locationD = AppDb.getInstance(application).locationDao();
        allLocations = locationD.getAllLocations();
    }

    public LiveData<List<Location>> getAllLocations() {
        return allLocations;
    }

    public void insert(Location location) {
        Executors.newSingleThreadExecutor().execute(() ->
                locationD.insert(location));
    }

    public void delete(Location location) {
        Executors.newSingleThreadExecutor().execute(() ->
                locationD.delete(location));
    }

    public void setSelectedLocation(Location location) {
        selectedLocation.setValue(location);
    }

    public LiveData<Location> getSelectedLocation() {
        return selectedLocation;
    }
}
