package com.walkin.model;
import com.walkin.Json;

public class Zone {
    public Long id;
    public String name;
    public double lat;
    public double lng;
    public int radius;
    public boolean active;
    public String description;
    public String color;

    public Zone() {}

    public Zone(Long id, String name, double lat, double lng,
                int radius, boolean active, String description, String color) {
        this.id = id; this.name = name; this.lat = lat; this.lng = lng;
        this.radius = radius; this.active = active;
        this.description = description; this.color = color;
    }

    public String toJson() {
        return "{" +
            "\"id\":"          + id +
            ",\"name\":"       + Json.s(name) +
            ",\"lat\":"        + lat +
            ",\"lng\":"        + lng +
            ",\"radius\":"     + radius +
            ",\"active\":"     + active +
            ",\"description\":" + Json.s(description) +
            ",\"color\":"      + Json.s(color) +
        "}";
    }
}
