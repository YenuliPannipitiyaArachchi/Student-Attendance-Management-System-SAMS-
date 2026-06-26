package com.sams.model;

public class Attendance {
    private Integer id;
    private Integer classSessionId;
    private Integer studentId;
    private AttendanceStatus status;

    public Attendance() {
    }

    public Attendance(Integer id, Integer classSessionId, Integer studentId, AttendanceStatus status) {
        this.id = id;
        this.classSessionId = classSessionId;
        this.studentId = studentId;
        this.status = status;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getClassSessionId() {
        return classSessionId;
    }

    public void setClassSessionId(Integer classSessionId) {
        this.classSessionId = classSessionId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Attendance{" +
                "id=" + id +
                ", classSessionId=" + classSessionId +
                ", studentId=" + studentId +
                ", status=" + status +
                '}';
    }
}
