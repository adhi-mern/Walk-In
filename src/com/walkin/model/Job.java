package com.walkin.model;
import com.walkin.Json;
import java.util.*;

public class Job {
    public Long id;
    public int zoneId;
    public String abbr;
    public String company;
    public String role;
    public String location;
    public double distance;
    public String salary;
    public String type;
    public List<String> dates = new ArrayList<>();
    public String lastDate;
    public String time;
    public List<String> docs = new ArrayList<>();
    public String description;
    public int hotScore;
    public volatile int goingCount;
    public int matchPercent;
    public boolean verified;
    public volatile boolean expired;
    public String dresscode;
    public boolean fcfs;
    public int seats;
    public volatile int seatsLeft;
    public String postedDate;
    public String category;
    public double companyRating;
    public String salaryBenchmark;
    public boolean urgent;
    public String interviewTip;

    public Job() {}

    public String toJson() {
        return "{" +
            "\"id\":"               + id +
            ",\"zoneId\":"          + zoneId +
            ",\"abbr\":"            + Json.s(abbr) +
            ",\"company\":"         + Json.s(company) +
            ",\"role\":"            + Json.s(role) +
            ",\"location\":"        + Json.s(location) +
            ",\"distance\":"        + distance +
            ",\"salary\":"          + Json.s(salary) +
            ",\"type\":"            + Json.s(type) +
            ",\"dates\":"           + Json.arr(dates) +
            ",\"lastDate\":"        + Json.s(lastDate) +
            ",\"time\":"            + Json.s(time) +
            ",\"docs\":"            + Json.arr(docs) +
            ",\"description\":"     + Json.s(description) +
            ",\"hotScore\":"        + hotScore +
            ",\"goingCount\":"      + goingCount +
            ",\"matchPercent\":"    + matchPercent +
            ",\"verified\":"        + verified +
            ",\"expired\":"         + expired +
            ",\"dresscode\":"       + Json.s(dresscode) +
            ",\"fcfs\":"            + fcfs +
            ",\"seats\":"           + seats +
            ",\"seatsLeft\":"       + seatsLeft +
            ",\"postedDate\":"      + Json.s(postedDate) +
            ",\"category\":"        + Json.s(category) +
            ",\"companyRating\":"   + companyRating +
            ",\"salaryBenchmark\":" + Json.s(salaryBenchmark) +
            ",\"urgent\":"          + urgent +
            ",\"interviewTip\":"    + Json.s(interviewTip) +
        "}";
    }
}
