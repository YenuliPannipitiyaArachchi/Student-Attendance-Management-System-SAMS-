package com.sams.model;

public class Student {
    private Integer id;
    private String name;
    private String regNumber;
    private Integer courseId;
    private String email;
    private String phone;

    public Student() {
    }

    public Student(Integer id, String name, String regNumber, Integer courseId, String email, String phone) {
        this.id = id;
        this.name = name;
        this.regNumber = regNumber;
        this.courseId = courseId;
        this.email = email;
        this.phone = phone;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegNumber() {
        return regNumber;
    }

    public void setRegNumber(String regNumber) {
        this.regNumber = regNumber;
    }

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", regNumber='" + regNumber + '\'' +
                ", courseId=" + courseId +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                '}';
    }
}
