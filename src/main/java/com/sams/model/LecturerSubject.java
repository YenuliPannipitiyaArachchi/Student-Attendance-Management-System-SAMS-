package com.sams.model;

public class LecturerSubject {
    private Integer lecturerId;
    private Integer subjectId;

    public LecturerSubject() {
    }

    public LecturerSubject(Integer lecturerId, Integer subjectId) {
        this.lecturerId = lecturerId;
        this.subjectId = subjectId;
    }

    public Integer getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(Integer lecturerId) {
        this.lecturerId = lecturerId;
    }

    public Integer getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Integer subjectId) {
        this.subjectId = subjectId;
    }

    @Override
    public String toString() {
        return "LecturerSubject{" +
                "lecturerId=" + lecturerId +
                ", subjectId=" + subjectId +
                '}';
    }
}
