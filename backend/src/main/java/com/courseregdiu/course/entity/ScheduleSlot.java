package com.courseregdiu.course.entity;

import java.io.Serializable;

/**
 * Value object representing a single weekly class time slot in Section.schedule JSONB.
 */
public class ScheduleSlot implements Serializable {
    private String day;
    private String start_time;
    private String end_time;
    private String room;

    public ScheduleSlot() {
    }

    public ScheduleSlot(String day, String startTime, String endTime, String room) {
        this.day = day;
        this.start_time = startTime;
        this.end_time = endTime;
        this.room = room;
    }

    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }
    public String getStart_time() { return start_time; }
    public void setStart_time(String start_time) { this.start_time = start_time; }
    public String getEnd_time() { return end_time; }
    public void setEnd_time(String end_time) { this.end_time = end_time; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
}
