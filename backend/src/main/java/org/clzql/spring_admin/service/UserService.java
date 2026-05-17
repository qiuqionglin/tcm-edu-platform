package org.clzql.spring_admin.service;

import org.clzql.spring_admin.dto.ResultBoolean;
import org.clzql.spring_admin.entity.*;
import org.springframework.stereotype.Service;

@Service
/**
 * 用户服务接口，定义了与用户相关的所有业务逻辑方法。
 */
public interface UserService {

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @param usertype 用户类型，0代表学生，1代表教师，2代表教务人员
     * @return 操作结果和可能的错误信息
     */
    public ResultBoolean login(String username, String password, int usertype);

    /**
     * 更新用户头像
     *
     * @param userId 用户ID
     * @param userType 用户类型，0代表学生，1代表教师，2代表教务人员
     * @param avatarPath 新的头像路径
     * @return 操作结果和可能的错误信息
     */
    public ResultBoolean modifyUserAvatar(String userId, int userType, String avatarPath);

    /**
     * 获取学生用户信息
     *
     * @param userId 学生ID
     * @return 学生用户信息
     */
    public Students getInfoByStudent(String userId);

    /**
     * 获取教师用户信息
     *
     * @param userId 教师ID
     * @return 教师用户信息
     */
    public Teachers getInfoByTeacher(String userId);

    /**
     * 获取教务人员用户信息
     *
     * @param userId 教务人员ID
     * @return 教务人员用户信息
     */
    public AcademicStaff getInfoByAcademicStaff(String userId);

    /**
     * 获取用户联系方式
     *
     * @param userId 用户ID
     * @param userType 用户类型，0代表学生，1代表教师，2代表教务人员
     * @return 操作结果和可能的错误信息
     */
    public ResultBoolean getPhone(String userId, int userType);

    /**
     * 新建对话
     *
     * @param userId 用户ID
     * @param userType 用户类型，0代表学生，1代表教师，2代表教务人员
     * @return 操作结果和可能的错误信息
     */
    public ResultBoolean dialoguesNew(String userId, Integer userType);

    /**
     * 获取某个对话栏的对话内容
     *
     * @param dialogueId 对话栏ID
     * @param userId 用户ID
     * @param usertype 用户类型，0代表学生，1代表教师，2代表教务人员
     * @return 操作结果和可能的错误信息
     */
    public ResultBoolean dialoguesHistory(int dialogueId, String userId, int usertype);

    /**
     * 对话问答
     *
     * @param userId 用户ID
     * @param usertype 用户类型，0代表学生，1代表教师，2代表教务人员
     * @param dialogId 对话ID
     * @param question 问题内容
     * @param answer 回答内容
     * @return 操作结果和可能的错误信息
     */
    public ResultBoolean dialoguesQuestions(String userId, int usertype, int dialogId, String question, String answer);

    /**
     * 获取对话栏
     *
     * @param userId 用户ID
     * @param usertype 用户类型，0代表学生，1代表教师，2代表教务人员
     * @return 操作结果和可能的错误信息
     */
    public ResultBoolean getDialogues(String userId, int usertype);

    /**
     * 更新用户信息
     *
     * @param userId 用户ID
     * @param userType 用户类型，0代表学生，1代表教师，2代表教务人员
     * @param contacts 新的联系方式
     * @return 操作结果和可能的错误信息
     */
    public ResultBoolean modifyUserInfo(String userId, int userType, String contacts);

    /**
     * 修改用户密码
     *
     * @param userId 用户ID
     * @param userType 用户类型，0代表学生，1代表教师，2代表教务人员
     * @param newPassword 新密码
     * @return 操作结果和可能的错误信息
     */
    public ResultBoolean modifyPassword(String userId, int userType, String newPassword);
}

