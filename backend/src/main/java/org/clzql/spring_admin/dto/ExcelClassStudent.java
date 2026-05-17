package org.clzql.spring_admin.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 参考文章: https://developer.aliyun.com/article/1202380?spm=5176.26934562.main.4.6b694ce6plqEDJ
 * 简单的意思就是如果有就成功，否则就不成功
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ExcelClassStudent {

    @Excel(name = "学号", width = 30)
    private String studentId;

    @Excel(name = "姓名", width = 30)
    private String name;

    @Excel(name = "出生日期", width = 30)
    private java.sql.Date birthDate;

    @Excel(name = "性别", width = 30, replace = {"男_1", "女_0"})
    private String gender;

    @Excel(name = "密码", width = 30)
    private String password;

    @Excel(name = "专业ID", width = 30)
    private String majorId;

    @Excel(name = "入学年份", width = 30)
    private String enrollmentYear;

    @Excel(name = "头像路径", width = 30)
    private String avatarPath;

    @Excel(name = "联系方式", width = 30)
    private String contact;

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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMajorId() {
        return majorId;
    }

    public void setMajorId(String majorId) {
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
