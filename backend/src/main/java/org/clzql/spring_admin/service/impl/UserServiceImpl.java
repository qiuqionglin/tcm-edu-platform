package org.clzql.spring_admin.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.clzql.spring_admin.exception.DatabaseConnectionException;
import org.clzql.spring_admin.dto.*;
import org.clzql.spring_admin.entity.*;
import org.clzql.spring_admin.mapper.AcademicStaffMapper;
import org.clzql.spring_admin.mapper.StudentMapper;
import org.clzql.spring_admin.mapper.TeacherMapper;
import org.clzql.spring_admin.mapper.UserMapper;
import org.clzql.spring_admin.service.UserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class UserServiceImpl implements UserService {
    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    @Autowired
    private UserMapper usermapper;
    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private AcademicStaffMapper academicStaffMapper;
    @Autowired
    private TeacherMapper teacherMapper;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static RestTemplate restTemplate;

    @Autowired
    private UserMapper userMapper;

    public void setRestTemplate(RestTemplate restTemplate) {
        UserServiceImpl.restTemplate = restTemplate;
    }

    /**
    更新 Redis 缓存中的用户头像路径
    该方法使用 @CachePut 注解，用于更新缓存中的用户信息
    参数:
    - userId: 用户ID
    - userType: 用户类型
    - avatarPath: 新的头像文件路径
    返回值:
    - 返回一个包含更新后的用户信息的 Map 对象，包括新的头像路径
     */
    @CachePut(value = "loginInfo", key = "#userId + '_' + #userType")
    public Map<String, Object> updateCacheByAvatar(String userId, int userType, String avatarPath) {
        // 从 Redis 缓存中获取用户数据
        Map<Object, Object> rawUserData = redisTemplate.opsForHash().entries(userId + "_" + userType);
        Map<String, Object> userData = new HashMap<>();
        for (Map.Entry<Object, Object> entry : rawUserData.entrySet()) {
            userData.put(entry.getKey().toString(), entry.getValue());
        }
        userData.put("avatarPath", avatarPath);
        return userData; // 返回最新的用户信息，缓存会自动更新
    }

    @Override
    public ResultBoolean login(String username, String password, int usertype) {
        try {
            switch (usertype) {
                case 0: // Student
                    return handleStudentLogin(username, password);

                case 1: // Teacher
                    return handleTeacherLogin(username, password);

                case 2: // Academic Staff
                    return handleAcademicStaffLogin(username, password);

                default:
                    return new ResultBoolean(false, "无效的用户类型");
            }
        } catch (DatabaseConnectionException e) {
            return new ResultBoolean(false, "数据库原因登录失败: " + e.getMessage());
        } catch (Exception e) {
            log.info("系统错误,登录失败", e);
            return new ResultBoolean(false, "登录失败: " + e.getMessage());
        }
    }

    public ResultBoolean handleStudentLogin(String username, String password) {
        try {
            Students student = studentMapper.getInfoByStudent(username);

            if (student == null) {
                return new ResultBoolean(false, "学生用户不存在");
            }

            if (!student.getPassword().equals(password)) {
                return new ResultBoolean(false, "密码错误");
            }

            User user = new User();
            user.setUserId(student.getStudentId());
            user.setUserType(0);
            user.setUserName(student.getName());
            user.setAvatarPath(student.getAvatarPath());

            return new ResultBoolean(true, user);
        } catch (Exception e) {
            log.error("登录失败", e);
            return new ResultBoolean(false, "登录失败: " + e.getMessage());
        }
    }

    public ResultBoolean handleTeacherLogin(String username, String password) {
        try {
            Teachers teacher = teacherMapper.getInfoByTeacher(username);

            if (teacher == null) {
                return new ResultBoolean(false, "教师用户不存在");
            }

            if (!teacher.getPassword().equals(password)) {
                return new ResultBoolean(false, "密码错误");
            }

            User user = new User();
            user.setUserId(teacher.getTeacherId());
            user.setUserType(1);
            user.setUserName(teacher.getName());
            user.setAvatarPath(teacher.getAvatarPath());

            return new ResultBoolean(true, user);
        } catch (Exception e) {
            log.error("登录失败", e);
            return new ResultBoolean(false, "登录失败: " + e.getMessage());
        }
    }

    public ResultBoolean handleAcademicStaffLogin(String username, String password) {
        try {
            AcademicStaff academicStaff = academicStaffMapper.getInfoByAcademicStaff(username);

            if (academicStaff == null) {
                return new ResultBoolean(false, "管理员用户不存在");
            }

            if (!academicStaff.getPassword().equals(password)) {
                return new ResultBoolean(false, "密码错误");
            }

            User user = new User();
            user.setUserId(academicStaff.getAccount());
            user.setUserType(2);
            user.setUserName("管理员");
            user.setAvatarPath(academicStaff.getAvatarPath());

            return new ResultBoolean(true, user);
        } catch (Exception e) {
            log.error("登录失败", e);
            return new ResultBoolean(false, "登录失败: " + e.getMessage());
        }
    }

    @Override
    public Students getInfoByStudent(String userId) {
        try {
            // 记录日志 - 方法开始
            log.info("开始获取学生信息，userId={}", userId);

            // 调用 Mapper 获取学生信息
            Students studentInfo = usermapper.getStudentInfo(userId);

            if (studentInfo == null) {
                log.warn("未找到对应学生信息，userId={}", userId);
            } else {
                log.info("成功获取学生信息，userId={}", userId);
            }

            return studentInfo;

        } catch (DataAccessException e) {
            // 数据访问异常处理
            log.error("数据库操作失败，无法获取学生信息，userId={}", userId, e);
            return null;

        } catch (Exception e) {
            // 捕获其他未知异常
            log.error("获取学生信息时发生未知错误，userId={}", userId, e);
            return null;
        } finally {
            // 记录日志 - 方法结束
            log.info("获取学生信息流程结束，userId={}", userId);
        }
    }

    @Override
    public Teachers getInfoByTeacher(String userId) {
        try {
            // 日志记录 - 方法开始
            log.info("开始获取教师信息，userId={}", userId);

            // 调用 Mapper 获取教师信息
            Teachers teacherInfo = usermapper.getTeacherInfo(userId);

            if (teacherInfo == null) {
                log.warn("未找到对应教师信息，userId={}", userId);
            } else {
                log.info("成功获取教师信息，userId={}, teacherName={}", userId, teacherInfo.getName());
            }

            return teacherInfo;

        } catch (DataAccessException e) {
            // 数据访问异常处理
            log.error("数据库操作失败，无法获取教师信息，userId={}", userId, e);
            return null;

        } catch (Exception e) {
            // 捕获未知异常
            log.error("获取教师信息时发生未知错误，userId={}", userId, e);
            return null;

        } finally {
            // 日志记录 - 方法结束
            log.info("获取教师信息流程结束，userId={}", userId);
        }
    }

    @Override
    public AcademicStaff getInfoByAcademicStaff(String userId) {
        try {
            // 日志记录 - 方法开始
            log.info("开始获取教务人员信息，userId={}", userId);

            // 调用 Mapper 获取教务人员信息
            AcademicStaff academicStaffInfo = usermapper.getAcademicStaffInfo(userId);

            if (academicStaffInfo == null) {
                // 数据为空的处理
                log.warn("未找到对应教务人员信息，userId={}", userId);
            } else {
                // 成功获取数据
                log.info("成功获取教务人员信息，userId={}", userId);
            }

            return academicStaffInfo;

        } catch (DataAccessException e) {
            // 数据访问异常处理
            log.error("数据库操作失败，无法获取教务人员信息，userId={}", userId, e);
            return null;

        } catch (Exception e) {
            // 捕获未知异常
            log.error("获取教务人员信息时发生未知错误，userId={}", userId, e);
            return null;

        } finally {
            // 日志记录 - 方法结束
            log.info("获取教务人员信息流程结束，userId={}", userId);
        }
    }

    /**
     * 创建新对话的方法
     * 根据用户类型获取当前最新的对话ID，并生成新的对话ID，然后在数据库中插入新对话记录
     *
     * @param userId 用户ID
     * @param userType 用户类型，0表示学生，1表示教师
     * @return ResultBoolean 对象，包含操作结果和新对话ID或错误信息
     */
    @Override
    public ResultBoolean dialoguesNew(String userId,Integer userType) {

        try {
            // 日志记录 - 方法开始
            log.info("开始创建新对话，userId={}", userId);
            // 获取当前用户最新的对话ID
            Integer currentdialogueId = null;
            if(userType==0){
                currentdialogueId = usermapper.getDialoguesNewByStudent(userId);
            }
            if(userType==1){
                currentdialogueId = usermapper.getDialoguesNewByTeacher(userId);
            }
            if (currentdialogueId == null) {
                log.info("未找到用户当前的对话ID，userId={}，初始化为0", userId);
                currentdialogueId = 0;
            }


            // 插入新对话记录
            Dialogue newDialogues = new Dialogue();
            newDialogues.setUserId(userId);
            int res = 0;
            if(userType==0){
                res = usermapper.insertDialoguesByStudent(newDialogues);

            }
            if(userType==1){
                res = usermapper.insertDialoguesByTeacher(newDialogues);
            }
            int newDialogueId = newDialogues.getNewDialogueId();
            if (newDialogueId > 0 ) {
                log.info("成功创建新对话，userId={}，newDialogueId={}", userId, newDialogueId);
                return new ResultBoolean(true, newDialogueId);
            } else {
                log.warn("创建新对话失败: 数据库未插入记录，userId={}", userId);
                return new ResultBoolean(false, "对话创建失败");
            }

        } catch (DataAccessException e) {
            // 数据访问异常处理
            log.error("数据库操作失败，无法创建新对话，userId={}", userId, e);
            return new ResultBoolean(false, "数据库操作失败");

        } catch (Exception e) {
            // 捕获未知异常
            log.error("创建新对话时发生未知错误，userId={}", userId, e);
            return new ResultBoolean(false, "操作失败: " + e.getMessage());

        } finally {
            // 日志记录 - 方法结束
            log.info("创建新对话流程结束，userId={}", userId);
        }
    }

    /**
     获取对话栏
     */
    @Override
    public ResultBoolean getDialogues(String userId, int userType) {
        log.info("开始获取用户对话列表, userId={}, userType={}", userId, userType);
        try {
            List<Map<String,Object>> dialogues;
            // 根据用户类型获取对应对话列表
            if (userType == 0) {
                log.debug("获取学生用户对话列表, userId={}", userId);
                dialogues = usermapper.getDialoguesByStudent(userId);

            } else if (userType == 1) {
                log.debug("获取教师用户对话列表, userId={}", userId);
                dialogues = usermapper.getDialoguesByTeacher(userId);
            } else {
                log.error("未支持的用户类型, userType={}", userType);
                return new ResultBoolean(false, "未支持的用户类型");
            }

            // 如果对话列表为空，返回提示信息
            if (dialogues == null || dialogues.isEmpty()) {
                log.info("对话列表为空, userId={}, userType={}", userId, userType);
                return new ResultBoolean(true, dialogues);
            }

            log.info("成功获取用户对话列表, userId={}, userType={}, dialogues={}", userId, userType, dialogues);
            return new ResultBoolean(true, dialogues);

        }  catch (DatabaseConnectionException e) {
            log.error("数据库连接异常, userId={}, userType={}", userId, userType, e);
            return new ResultBoolean(false, "数据库连接错误，请稍后重试");
        }
        catch (Exception e) {
            log.error("获取用户对话列表时发生错误, userId={}, userType={}", userId, userType, e);
            return new ResultBoolean(false, "系统错误，请稍后重试");
        }
    }

    /**
    历史对话
     */
    @Override
    public ResultBoolean dialoguesHistory(int dialogueId, String userId, int userType) {
        try {
            log.info("开始查询对话历史, dialogueId={}, userId={}, userType={}", dialogueId, userId, userType);

            // 定义时间字段键名
            final String timeKey = "startTime";
            List<Map<String, Object>> list;

            // 根据用户类型查询数据
            if (userType == 0) {
                log.info("用户类型为学生, 正在查询学生对话历史...");
                list = usermapper.getDialoguesHistoryByStudent(dialogueId, userId);
            } else if (userType == 1) {
                log.info("用户类型为教师, 正在查询教师对话历史...");
                list = usermapper.getDialoguesHistoryByTeacher(dialogueId, userId);
            } else {
                log.error("未知的用户类型, userType={}", userType);
                return new ResultBoolean(false, "用户类型不支持");
            }

            // 格式化时间字段
            formatTimeField(list, timeKey);
            log.info("成功查询对话历史, 记录数量: {}", list.size());
            return new ResultBoolean(true, list);

        } catch (DataAccessException e) {
            log.error("数据库操作失败，无法查询对话历史, dialogueId={}, userId={}, userType={}", dialogueId, userId, userType, e);
            return new ResultBoolean(false, "数据库操作失败");
        } catch (Exception e) {
            log.error("查询对话历史时发生未知错误, dialogueId={}, userId={}, userType={}", dialogueId, userId, userType, e);
            return new ResultBoolean(false, "操作失败: " + e.getMessage());
        }
    }


    @Override
    public  ResultBoolean getPhone(String userId,int userType){
        try {
            String phoneNumber = null;
            if(userType == 0){
                phoneNumber = userMapper.getPhoneByStudent(userId);
            }
            if(userType == 1){
                phoneNumber = userMapper.getPhoneByTeacher(userId);
            }
            if(userType == 2){
                phoneNumber = userMapper.getPhoneByAcademicStaff(userId);
            }
            if(phoneNumber == null){
                log.error("未找到该用户的手机号");
                return new ResultBoolean(false, "未找到该用户的手机号");
            } else{
                return new ResultBoolean(true, phoneNumber);
            }
        } catch (DatabaseConnectionException e){
            log.error("数据库连接异常");
            return new ResultBoolean(false, "数据库连接异常");
        } catch (Exception e) {
            log.error("未知异常", e);
            return new ResultBoolean(false, "未知异常");
        }
    }

    /**
     * 保存对话栏记录的方法
     * 根据用户类型调用不同的方法来保存对话记录
     *
     * @param userId 用户ID，用于标识用户
     * @param usertype 用户类型，0表示学生，1表示老师
     * @param dialogId 对话ID，用于标识对话栏
     * @param question 问题内容
     * @param answer 回答内容
     * @return ResultBoolean 表示保存操作是否成功的结果对象
     */
    @Override
    public ResultBoolean dialoguesQuestions(String userId,int usertype,int dialogId,String question,String answer){
        log.info("开始保存对话栏记录, userId={}, usertype={}, dialogId={}, question={}", userId, usertype, dialogId, question);
        try {
            int flag = 0;
            if(usertype == 0){
                flag = usermapper.dialoguesQuestionsByStudent(userId,dialogId,question,answer);
            }
            if(usertype == 1){
                flag = usermapper.dialoguesQuestionsByTeacher(userId,dialogId,question,answer);
            }
            if(flag >= 1) {
                return new ResultBoolean(true, null);
            }
            return new ResultBoolean(false,null);
        } catch (DatabaseConnectionException e){
            log.error("保存对话栏记录时发生异常, userId={}, usertype={}, dialogId={}, question={}", userId, usertype, dialogId, question, e);
            return new ResultBoolean(false,"系统异常，请稍后重试");
        }
    }

    /**
     *
     * 修改头像
     *
     * @param userId 用户ID
     */
    @Override
    public ResultBoolean modifyUserAvatar(String userId, int userType, String avatarPath) {
        // 参数校验
        if (userId == null || userId.trim().isEmpty()) {
            log.warn("修改用户头像失败: 用户ID为空");
            return new ResultBoolean(false, "用户ID不能为空");
        }
        if (avatarPath == null || avatarPath.trim().isEmpty()) {
            log.warn("修改用户头像失败: 头像路径为空");
            return new ResultBoolean(false, "头像路径不能为空");
        }

        try {
            // 日志记录 - 方法开始
            log.info("开始修改用户头像，userId={}, userType={}, avatarPath={}", userId, userType, avatarPath);

            // 根据用户类型处理头像更新
            Integer updateResult;
            String avatarMessage;

            switch (userType) {
                case 0: // 学生
                    updateResult = usermapper.updateStudentAvatar(userId, avatarPath);
                    avatarMessage = updateResult > 0 ? usermapper.getStudentAvatar(userId) : null;
                    break;

                case 1: // 教师
                    updateResult = usermapper.updateTeacherAvatar(userId, avatarPath);
                    avatarMessage = updateResult > 0 ? usermapper.getTeacherAvatar(userId) : null;
                    break;

                case 2: // 教务人员
                    updateResult = usermapper.updateAcademicStaffAvatar(userId, avatarPath);
                    avatarMessage = updateResult > 0 ? usermapper.getAcademicStaffAvatar(userId) : null;
                    break;

                default:
                    log.warn("修改用户头像失败: 无效的用户类型，userType={}", userType);
                    return new ResultBoolean(false, "无效的用户类型");
            }

            // 根据更新结果返回
            if (updateResult > 0) {
                log.info("成功修改用户头像，userId={}, userType={}", userId, userType);
                return new ResultBoolean(true, avatarMessage);
            } else {
                log.warn("修改用户头像失败: 数据库操作未更新记录，userId={}, userType={}", userId, userType);
                return new ResultBoolean(false, "更新失败");
            }

        } catch (DataAccessException e) {
            // 数据访问异常处理
            log.error("数据库操作失败，无法修改用户头像，userId={}, userType={}", userId, userType, e);
            return new ResultBoolean(false, "数据库操作失败");

        } catch (Exception e) {
            // 捕获未知异常
            log.error("修改用户头像时发生未知错误，userId={}, userType={}", userId, userType, e);
            return new ResultBoolean(false, "操作失败: " + e.getMessage());

        } finally {
            // 日志记录 - 方法结束
            log.info("修改用户头像流程结束，userId={}, userType={}", userId, userType);
        }
    }

    /**
     * 修改用户信息
     *
     * @param userId 用户ID
     * @param userType 用户类型，0代表学生，1代表教师
     * @param contacts 新的联系方式
     * @return ResultBoolean对象，包含操作结果和可能的错误信息
     */
    @Override
    public ResultBoolean modifyUserInfo(String userId, int userType, String contacts) {

        log.info("开始修改用户信息, userId={}, userType={}, contacts={}", userId, userType, contacts);

        try {
            int flag = 0;

            // 根据用户类型分别处理
            if (userType == 0) {  // 学生
                log.debug("更新学生用户联系方式, userId={}", userId);
                flag = usermapper.updatePhoneByStudentId(userId, contacts);

            } else if (userType == 1) {  // 教师
                log.debug("更新教师用户联系方式, userId={}", userId);
                flag = usermapper.updatePhoneByTeacherId(userId, contacts);

            } else {
                log.error("无效的用户类型, userId={}, userType={}", userId, userType);
                return new ResultBoolean(false, "无效的用户类型");
            }

            // 更新成功与否的判断
            if (flag >= 1) {
                log.info("成功更新用户联系方式, userId={}, userType={}", userId, userType);
                return new ResultBoolean(true, null);
            } else {
                log.warn("未更新任何记录, userId={}, userType={}", userId, userType);
                return new ResultBoolean(false, "更新失败，未修改任何记录");
            }

        } catch (Exception e) {
            log.error("修改用户联系方式时发生异常, userId={}, userType={}", userId, userType, e);
            return new ResultBoolean(false, "系统异常，请稍后重试");
        }
    }

    /**
     * 重写修改密码方法
     * 根据用户类型修改对应的用户密码此方法首先根据用户类型（学生、教师、教务人员）
     * 调用相应的修改密码接口如果密码修改成功，返回表示成功的ResultBoolean对象；
     * 如果用户类型无效或修改过程中发生异常，返回表示失败的ResultBoolean对象
     *
     * @param userId 用户ID，用于标识需要修改密码的用户
     * @param userType 用户类型，0代表学生，1代表教师，2代表教务人员
     * @param newPassword 新密码，用户希望设置的新密码
     * @return ResultBoolean 包含操作结果和可能的错误信息的对象
     */
    @Override
    public ResultBoolean modifyPassword(String userId,int userType,String newPassword){
        try{
            int flag = 0;
            log.info("开始修改密码, userId={}, userType={}, newPassword={}", userId, userType, newPassword);
            if(userType == 0){
                 flag = usermapper.modifyPasswordByStudent(userId,newPassword);
            } else if(userType == 1){
                 flag = usermapper.modifyPasswordByTeacher(userId,newPassword);
            }else if(userType == 2){
                 flag = usermapper.modifyPasswordByAcademicStaff(userId,newPassword);
            }
            if(flag >= 1){
                log.info("密码修改成功, userId={}, userType={}", userId, userType);
                return new ResultBoolean(true,null);
            }else {
                return new ResultBoolean(false, "无效的用户类型");
            }
        } catch (DatabaseConnectionException e){
            log.error("修改密码时发生异常, userId={}, userType={}, newPassword={}", userId, userType, newPassword);
            return new ResultBoolean(false,"数据库异常，请稍后重试");
        } catch (Exception e) {
            log.error("修改密码时发生异常, userId={}, userType={}, newPassword={}", userId, userType, newPassword, e);
            return new ResultBoolean(false,"系统异常，请稍后重试");
        }
    }


    /**
     * 格式化时间字段
     * @param list    对话历史记录列表
     * @param timeKey 时间字段键名
     */
    public void formatTimeField(List<Map<String, Object>> list, String timeKey) {
        for (Map<String, Object> map : list) {
            Object timeValue = map.get(timeKey);

            try {
                // 如果时间字段为 LocalDateTime 类型
                if (timeValue instanceof LocalDateTime) {
                    LocalDateTime dateTime = (LocalDateTime) timeValue;
                    String formattedTime = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    map.put(timeKey, formattedTime);
                }
                // 如果时间字段为 String 类型
                else if (timeValue instanceof String) {
                    LocalDateTime dateTime = LocalDateTime.parse((String) timeValue, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    String formattedTime = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    map.put(timeKey, formattedTime);
                } else {
                    log.warn("时间字段格式不支持, value={}", timeValue);
                }
            } catch (Exception e) {
                log.error("时间字段解析失败, timeKey={}, value={}", timeKey, timeValue, e);
            }
        }
    }

}
