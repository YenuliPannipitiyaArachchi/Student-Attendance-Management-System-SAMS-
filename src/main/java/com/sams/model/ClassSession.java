package com.sams.model;

import java.time.LocalDate;

public class ClassSession {
    private Integer id;
    private Integer subjectId;
    private Integer lecturerId;
    private LocalDate date;
    private String timeSlot;

    public ClassSession() {
    }

    public ClassSession(Integer id, Integer subjectId, Integer lecturerId, LocalDate date, String timeSlot) {
        this.id = id;
        this.subjectId = subjectId;
        this.lecturerId = lecturerId;
        this.date = date;
        this.timeSlot = timeSlot;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Integer subjectId) {
        this.subjectId = subjectId;
    }

    public Integer getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(Integer lecturerId) {
        this.lecturerId = lecturerId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    @Override
    public String toString() {
        return "ClassSession{" +
                "id=" + id +
                ", subjectId=" + subjectId +
                ", lecturerId=" + lecturerId +
                ", date=" + date +
                ", timeSlot='" + timeSlot + '\'' +
                '}';
    }
}
