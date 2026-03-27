package com.example.geoguidance;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "locations")
public class Location {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String description;
    public String type;
    public double latitude;
    public double longitude;
    public float radius;

    public Location(String name, String description, String type, double latitude, double longitude, float radius) {
        this.name = name;
        this.description = description;
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
        this.radius = radius;
    }
}