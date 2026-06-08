package com.walkin.model;
import com.walkin.Json;
import java.util.*;

public class User {
    public Long id;
    public String name;
    public String email;
    public String password;
    public String role;           // "USER" or "ADMIN"
    public String location;
    public List<String> skills = new ArrayList<>();
    public int maxDistance = 10;
    public String joinedDate;

    public User() {}

    public User(Long id, String name, String email, String password,
                String role, String location, String joinedDate) {
        this.id = id; this.name = name; this.email = email;
        this.password = password; this.role = role;
        this.location = location; this.joinedDate = joinedDate;
    }

    // Safe JSON — password is never included
    public String toJson() {
        return "{" +
            "\"id\":"          + id +
            ",\"name\":"       + Json.s(name) +
            ",\"email\":"      + Json.s(email) +
            ",\"role\":"       + Json.s(role) +
            ",\"location\":"   + Json.s(location) +
            ",\"skills\":"     + Json.arr(skills) +
            ",\"maxDistance\":" + maxDistance +
            ",\"joinedDate\":" + Json.s(joinedDate) +
        "}";
    }
}
