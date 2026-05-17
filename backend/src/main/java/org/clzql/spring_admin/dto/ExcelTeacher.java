package org.clzql.spring_admin.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.sql.Date;

/**
 * 教师信息类，用于Excel导出
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ExcelTeacher {

    @Excel(name = "学工号", width = 30)
    private String teacherId;

    @Excel(name = "姓名", width = 30)
    private String name;

    @Excel(name = "联系方式", width = 30)
    private String contact;

    @Excel(name = "密码", width = 30)
    private String password;

    @Excel(name = "性别", width = 30, replace = {"男_1", "女_0"})
    private String gender;

    @Excel(name = "出生日期", width = 30)
    private Date birthDate;

    @Excel(name = "专业ID", width = 30)
    private String majorId;

    @Excel(name = "头像路径", width = 30)
    private String avatarPath;

    /**
     * 获取教师ID
     *
     * @return 教师ID
     */
    public String getTeacherId() {
        return teacherId;
    }

    /**
     * 设置教师ID
     *
     * @param teacherId 教师ID
     */
    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    /**
     * 获取姓名
     *
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 设置姓名
     *
     * @param name 姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取联系方式
     *
     * @return 联系方式
     */
    public String getContact() {
        return contact;
    }

    /**
     * 设置联系方式
     *
     * @param contact 联系方式
     */
    public void setContact(String contact) {
        this.contact = contact;
    }

    /**
     * 获取密码
     *
     * @return 密码
     */
    public String getPassword() {
        return password;
    }

    /**
     * 设置密码
     *
     * @param password 密码
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * 获取性别
     *
     * @return 性别
     */
    public String getGender() {
        return gender;
    }

    /**
     * 设置性别
     *
     * @param gender 性别
     */
    public void setGender(String gender) {
        this.gender = gender;
    }

    /**
     * 获取出生日期
     *
     * @return 出生日期
     */
    public Date getBirthDate() {
        return birthDate;
    }

    /**
     * 设置出生日期
     *
     * @param birthDate 出生日期
     */
    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    /**
     * 获取专业ID
     *
     * @return 专业ID
     */
    public String getMajorId() {
        return majorId;
    }

    /**
     * 设置专业ID
     *
     * @param majorId 专业ID
     */
    public void setMajorId(String majorId) {
        this.majorId = majorId;
    }

    /**
     * 获取头像路径
     *
     * @return 头像路径
     */
    public String getAvatarPath() {
        return avatarPath;
    }

    /**
     * 设置头像路径
     *
     * @param avatarPath 头像路径
     */
    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }
}
