package org.clzql.spring_admin.entity;

import lombok.Data;

/**
 * 学生类
 */
@Data
public class Students {


  private String studentId;
  private String name;
  private java.sql.Date birthDate;
  private long gender;

  private String password;

  private long majorId;

  private String enrollmentYear;

  private String avatarPath;

  private String contact;

  private String majorName;


  public String getStudentId() {
    return studentId;
  }

  public void setStudentId(String studentId) {
    this.studentId = studentId;
  }


  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }


  public java.sql.Date getBirthDate() {
    return birthDate;
  }

  public void setBirthDate(java.sql.Date birthDate) {
    this.birthDate = birthDate;
  }


  public long getGender() {
    return gender;
  }

  public void setGender(long gender) {
    this.gender = gender;
  }


  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }


  public long getMajorId() {
    return majorId;
  }

  public void setMajorId(long majorId) {
    this.majorId = majorId;
  }


  public String getEnrollmentYear() {
    return enrollmentYear;
  }

  public void setEnrollmentYear(String enrollmentYear) {
    this.enrollmentYear = enrollmentYear;
  }


  public String getAvatarPath() {
    return avatarPath;
  }

  public void setAvatarPath(String avatarPath) {
    this.avatarPath = avatarPath;
  }


  public String getContact() {
    return contact;
  }

  public void setContact(String contact) {
    this.contact = contact;
  }


}
