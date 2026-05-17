package org.clzql.spring_admin.controller;

import com.aliyun.oss.ServiceException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.zhipu.oapi.service.v4.model.*;
import org.clzql.spring_admin.exception.DataNotFoundException;
import org.clzql.spring_admin.dto.*;
import org.clzql.spring_admin.entity.*;
import org.clzql.spring_admin.service.impl.UserServiceImpl;
import org.clzql.spring_admin.util.AliUtil;
import org.clzql.spring_admin.util.JwtUtil;
import org.clzql.spring_admin.util.ZhenZiSmsUtil;
import org.clzql.spring_admin.util.ZhiPuApiUtil;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static java.lang.Thread.sleep;

/**
 * 可使用@RequestBody注解将前台传过来的json数据封装到JavaBean中
 * 可使用@JsonProperty注解指定json中字段与JavaBean属性的映射关系
 * 可使用JsonUtils工具类将JavaBean转换为json数据
 * 可使用@ResponseBody注解将JavaBean转换为json数据
 * 可使用@RequestParam注解获取前台传过来的普通参数
 * @RequestParam("user") String username;
 */
@RestController
public class UserController {
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private ZhenZiSmsUtil zhenZiSmsUtil;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;


    private final ExecutorService executorService = Executors.newFixedThreadPool(5);

    public static String  phoneRegex = "^1[3456789]\\d{9}$";

    /**
     * 登录接口
     * 提供用户登录功能，验证用户ID和密码，并根据用户类型返回相应的用户信息
     * @param userId 用户ID，不能为空
     * @param password 密码，不能为空
     * @param userType 用户类型，用于区分不同类型的用户
     * @return 登录结果，包括用户信息和token
     */
    @GetMapping("/login")
    public Result login(@RequestParam String userId,
                        @RequestParam String password,
                        @RequestParam int userType) {
        try {
            // 验证输入参数是否为空
            if (userId == null || userId.trim().isEmpty()) {
                return Result.error("用户ID不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                return Result.error("密码不能为空");
            }

            // 调用用户服务层的登录方法
            ResultBoolean result = userService.login(userId, password, userType);

            // 检查服务层返回的结果，处理登录失败的情况
            if (!result.getBool()) {
                return Result.error(String.valueOf(result.getValue()));
            }

            // 登录成功，返回用户信息
            //用户登录成功时，将用户信息存至token，并返回给前端，前端存起来，以备后续使用
            UserToken userToken = new UserToken();
            User user = (User) result.getValue();
            userToken.setUserId(user.getUserId());
            userToken.setUserType(user.getUserType());
            userToken.setAvatarPath(user.getAvatarPath());
            userToken.setUserName(user.getUserName());

            String token = JwtUtil.createToken(new UserToken(userToken).toJSON());
            user.setToken(token); // 设置token
            result.setValue(user);
            return Result.success(result.getValue());
        } catch (Exception e) {
            // 捕获异常并记录日志
            log.error("登录失败", e);
            return Result.error("登录失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户信息
     * 该方法根据用户ID和用户类型获取相应的用户信息
     * 使用缓存来存储和获取用户信息，以提高性能
     *
     * @param userId 用户ID，不能为空
     * @param userType 用户类型，0代表学生，1代表教师，2代表管理员
     * @return 用户信息的Result对象
     */
   // @Cacheable(value = "loginInfo", key = "#userId + '_' + #userType")
    @GetMapping("/get-info")
    public Result getInfo(@RequestParam String userId,
                          @RequestParam int userType) {
        try {
            // 输入参数校验
            if (userId == null || userId.trim().isEmpty()) {
                return Result.error("用户ID不能为空");
            }

            // 检查用户类型的合法性
            if (userType < 0 || userType > 2) {
                return Result.error("无效的用户类型");
            }

            // 根据用户类型获取用户信息
            switch (userType) {
                case 0: // 学生用户
                    return handleStudentInfo(userId);

                case 1: // 教师用户
                    return handleTeacherInfo(userId);

                case 2: // 管理员用户
                    return handleAcademicStaffInfo(userId);

                default:
                    return Result.error("未知的用户类型");
            }

        } catch (Exception e) {
            // 捕获异常并记录日志
            log.error("获取用户信息失败，用户ID: {}, 用户类型: {}", userId, userType, e);
            return Result.error("获取用户信息失败，请稍后再试");
        }
    }

    // 处理学生信息的方法
    public Result handleStudentInfo(String userId) {
        try {
            Students student = userService.getInfoByStudent(userId);
            if (student == null) {
                return Result.error("学生用户不存在");
            }
            // 返回学生信息
            return Result.success(student);
        } catch (Exception e) {
            log.error("获取学生信息失败，用户ID: {}", userId, e);
            return Result.error("获取学生信息失败");
        }
    }

    // 处理教师信息的方法
    public Result handleTeacherInfo(String userId) {
        try {
            Teachers teacher = userService.getInfoByTeacher(userId);
            if (teacher == null) {
                return Result.error("教师用户不存在");
            }

            // 返回教师信息
            return Result.success(teacher);
        } catch (Exception e) {
            log.error("获取教师信息失败，用户ID: {}", userId, e);
            return Result.error("获取教师信息失败");
        }
    }

    // 处理管理员信息的方法
    public Result handleAcademicStaffInfo(String userId) {
        try {
            AcademicStaff academicStaff = userService.getInfoByAcademicStaff(userId);
            if (academicStaff == null) {
                return Result.error("管理员用户不存在");
            }

            // 返回管理员信息
            return Result.success(academicStaff);
        } catch (Exception e) {
            log.error("获取管理员信息失败，用户ID: {}", userId, e);
            return Result.error("获取管理员信息失败");
        }
    }

    /**
     * 新建对话
     * 该方法通过POST请求接收用户ID，验证其有效性后，调用服务层逻辑创建新的对话
     * 如果用户ID为空或仅包含空格，返回错误提示
     * 如果用户ID有效，调用userService.dialoguesNew方法尝试创建对话
     * 根据创建结果返回成功或错误信息
     * 在创建对话过程中，可能抛出IllegalArgumentException、ServiceException或其他异常
     * 这些异常被捕获并记录日志，同时返回相应的错误信息
     *
     * @param userId 用户ID，用于标识对话的创建者
     * @return Result对象，包含创建对话的结果信息
     */
    @PostMapping("/dialogues/new")
    public Result dialoguesNew(@RequestParam String userId,
                               @RequestParam Integer userType) {
        try {
            // 验证用户ID是否为空
            if (userId == null || userId.trim().isEmpty()) {
                return Result.error("用户ID不能为空");
            }

            // 验证用户类型
            if(userType == null || userType < 0 || userType >= 2){
                return Result.error("无效的用户类型");
            }

            // 调用服务层新建对话逻辑
            ResultBoolean result = userService.dialoguesNew(userId,userType);

            // 根据服务层返回结果判断是否成功
            if (result.getBool()) {
                // 新建对话成功，返回成功信息
                //Map<String,Object> map = new HashMap<>();
                return Result.success(result.getValue());
            } else {
                // 新建对话失败，返回错误信息
                return Result.error("新建对话失败，请检查用户状态");
            }
        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常并记录日志
            log.error("新建对话失败，参数非法，用户ID: {}", userId, e);
            return Result.error("参数非法，无法新建对话");

        } catch (ServiceException e) {
            // 捕获服务层自定义异常并记录日志
            log.error("服务层异常导致新建对话失败，用户ID: {}", (Object) userId, e);
            return Result.error("服务暂时不可用，请稍后再试");

        } catch (Exception e) {
            // 捕获未知异常并记录日志
            log.error("新建对话失败，用户ID: {}", userId, e);
            return Result.error("新建对话失败，发生未知错误");
        }
    }

    /**
     获取对话栏
     */
    @GetMapping("/dialogues/get-dialogues")
    public Result getDialogues(@RequestParam(value = "userId") String userId,
                               @RequestParam(value = "userType") int userType) {

        // 输入参数校验
        if (!org.springframework.util.StringUtils.hasText(userId)) {
            log.warn("无效的userId: {}", userId);
            return Result.error("用户ID不能为空。");
        }

        if (userType < 0 || userType >= 2) {
            log.warn("无效的userType: {}", userType);
            return Result.error("无效的用户类型。");
        }

        try {
            // 记录操作日志
            log.info("正在获取对话栏，userId: {}, userType: {}", userId, userType);

            // 调用服务方法获取对话栏
            ResultBoolean result = userService.getDialogues(userId, userType);

            // 判断结果并返回相应的响应
            if (result.getBool()) {
                log.info("成功获取用户 {} 的对话栏", userId);
                return Result.success(result.getValue());
            } else {
                log.warn("获取用户 {} 的对话栏失败", userId);
                return Result.error("获取对话栏失败");
            }

        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常
            log.error("获取对话栏时参数无效，userId: {}, userType: {}", userId, userType, e);
            return Result.error("无效的输入参数。");

        } catch (DataNotFoundException e) {
            // 自定义异常：未找到数据
            log.error("未找到用户 {} 的对话栏数据", userId, e);
            return Result.error("未找到对话栏数据。");

        } catch (Exception e) {
            // 捕获其他异常
            log.error("获取对话栏时发生未知错误，userId: {}, userType: {}", userId, userType, e);
            return Result.error("发生了未知错误，请稍后重试。");
        }
    }

    /**
     * 获取历史对话记录
     * 此接口用于获取特定用户的历史对话记录，需要提供对话ID、用户ID和用户类型
     *
     * @param dialogueId 对话的唯一标识符，用于指定要检索的对话
     * @param userId 用户的唯一标识符，用于指定对话所属的用户
     * @param userType 用户类型，用于区分不同类型的用户，例如普通用户或管理员
     * @return 返回一个Result对象，包含获取历史对话的结果或错误信息
     */
    @GetMapping("/dialogues/history")
    public Result dialoguesHistory(
            @RequestParam(value = "dialogueId") int dialogueId,
            @RequestParam(value = "userId") String userId,
            @RequestParam(value = "userType") int userType) {

        // 输入参数校验
        if (dialogueId <= 0) {
            log.warn("无效的dialogueId: {}", dialogueId);
            return Result.error("无效的对话ID。");
        }

        if (!org.springframework.util.StringUtils.hasText(userId)) {
            log.warn("无效的userId: {}", userId);
            return Result.error("用户ID不能为空。");
        }
        if (userType < 0 || userType >=2) { // 假设有效的用户类型为 0,1
            log.warn("无效的userType: {}", userType);
            return Result.error("无效的用户类型。");
        }

        try {
            // 记录输入参数（避免记录敏感信息，如密码）
            log.info("正在获取对话历史，dialogueId: {}, userId: {}, userType: {}", dialogueId, userId, userType);

            // 调用服务方法
            ResultBoolean result = userService.dialoguesHistory(dialogueId, userId, userType);

            // 根据结果返回相应的响应
            if (result.getBool()) {
                log.info("成功获取用户 {} 的对话历史", userId);
                return Result.success(result.getValue());
            } else {
                log.warn("未能获取用户 {} 的对话历史", userId);
                return Result.error("获取历史对话失败。");
            }

        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常
            log.error("获取历史对话时参数无效", e);
            return Result.error("无效的输入参数。");
        } catch (Exception e) {
            // 捕获其他异常
            log.error("获取历史对话时发生错误", e);
            return Result.error("发生了意外错误。");
        }
    }

    /**
     * 根据用户ID和用户类型获取用户的手机号
     *
     * @param userId 用户ID，用于标识用户
     * @param userType 用户类型，用于区分用户角色
     * @return 返回包含手机号的Result对象，或错误信息
     */
    @GetMapping("/get-phone")
    public Result getPhone(String userId,int userType) {
        try {
            if(!org.springframework.util.StringUtils.hasText(userId)){
                log.warn("无效的userId: {}", userId);
                return Result.error("无效的用户ID。");
            }
            if ( userType < 0 || userType > 2) {
                log.warn("无效的userType: {}", userType);
                return Result.error("无效的用户类型。");
            }

            log.info("正在获取手机号，userId: {}", userId);
            ResultBoolean result = userService.getPhone(userId,userType);
            if (result.getBool()) {
                log.info("成功获取手机号");
                return Result.success(result.getValue());
            } else{
                log.warn("获取手机号失败");
                return Result.error(result.getValue().toString());
            }

        } catch (IllegalArgumentException e){
            e.printStackTrace();
            log.error("获取手机号时参数无效");
            return Result.error("获取手机号时参数无效");
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error("获取手机号异常");
            return Result.error("获取手机号异常");
        }
    }

    /**
     * 处理手机验证请求
     *
     * @param phoneNumber 用户手机号码，用于接收验证短信
     * @param userId 用户ID，用于标识特定用户
     * @param userType 用户类型，用于区分不同类型的用户
     * @return 返回Result对象，包含短信发送结果或错误信息
     */
    @GetMapping("/get-verify-code")
    public Result getVerifyCode(String phoneNumber,String userId,int userType) {
        try {
            if (userType < 0 || userType >2) {
                log.warn("无效的用户类型: {}", userType);
                return Result.error("无效的用户类型。");
            }
            if (!org.springframework.util.StringUtils.hasText(userId)) {
                log.warn("无效的用户ID: {}", userId);
                return Result.error("无效的用户ID。");
            }
            if(!org.springframework.util.StringUtils.hasText(phoneNumber)){
                log.warn("无效的手机号码: {}", phoneNumber);
                return Result.error("无效的手机号码。");
            }
            if (!isValidPhoneNumber(phoneNumber)) {
                log.warn("无效的手机号码: {}", phoneNumber);
                return Result.error("无效的手机号码。");
            }
            log.info("正在发送手机验证码，手机号码: {}，用户ID: {}，用户类型: {}", phoneNumber, userId, userType);
            SmsResult smsResult = zhenZiSmsUtil.sendMessage(phoneNumber,userId,userType);
            if (smsResult.getCode() == 20001) {
                return Result.error(smsResult.getData());
            }
            if (smsResult.getCode() == 0) {
                return Result.success("短信发生成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("短信发送异常");
            return Result.error("短信发送异常");
        }
        return Result.error("榛子云发送短信异常");
    }

    /**
     * 验证用户输入的验证码是否正确
     *
     * @param userId 用户ID，用于标识用户
     * @param code 验证码，用户输入的验证码值
     * @param phoneNumber 手机号码，用户接收验证码的手机号
     * @param userType 用户类型，用于区分不同类型的用户，有效值为0、1、2
     * @return Result对象，包含验证结果信息
     */
    @GetMapping("/verify")
    public Result verify(@RequestParam String userId,
                                 @RequestParam String code,
                                 @RequestParam String phoneNumber,
                                 @RequestParam int userType) {

        if(!org.springframework.util.StringUtils.hasText(userId)
                || !org.springframework.util.StringUtils.hasText(code)
                || userType < 0 || userType > 2
        ) {
            return Result.error("参数错误,请检查输入");
        }
        String verify = (String) redisTemplate.opsForValue().get(userId+"_"+ phoneNumber+"_"+userType);

        if( verify==null || !verify.equals(code)){
            return Result.error("验证码错误");
        }
        return Result.success("验证成功");
    }

    /**
     * 处理用户头像上传请求
     *
     * @param userId 用户ID，用于标识用户
     * @param userType 用户类型，用于区分用户角色
     * @param file 用户上传的头像文件
     * @return 返回头像上传结果
     */
    @PostMapping("/modify-avatar")
    public Result upload(String userId,
                          int userType,
                         MultipartFile file) {
        try {
            // 检查用户ID是否为空
            if (userId == null || userId.trim().isEmpty()) {
                return Result.error("用户ID不能为空");
            }

            // 验证用户类型
            if (userType < 0 || userType > 2) {
                return Result.error("无效的用户类型");
            }

            // 检查文件是否为空
            if (file == null || file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 验证文件类型是否为图片
            String originalFileName = file.getOriginalFilename();
            if (originalFileName == null || !isImageFile(originalFileName)) {
                return Result.error("仅支持上传图片文件");
            }
            // 生成唯一文件名
            String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            String filename =userId+"_"+userType+"/"+ UUID.randomUUID() + fileExtension;
            // 调用上传工具类，将文件上传至目标存储
            String avatarPath = AliUtil.upload(filename, file.getInputStream());
            //获取原本的头像路径删除
            String oldAvatarPath="";
            if(userType==2) oldAvatarPath = userService.getInfoByAcademicStaff(userId).getAvatarPath();
            if(userType==1) oldAvatarPath = userService.getInfoByTeacher(userId).getAvatarPath();
            if(userType==0) oldAvatarPath = userService.getInfoByStudent(userId).getAvatarPath();

            // 调用服务层修改用户头像信息
            ResultBoolean result = userService.modifyUserAvatar(userId, userType, avatarPath);
            // 判断修改是否成功
            if (!result.getBool()) {
                return Result.error("头像上传失败，无法更新用户信息");
            }
            ///删除原本的头像路径
            if(!oldAvatarPath.equals("/images/default-avatar.png")) {
                AliUtil.deleteAvatarPath(oldAvatarPath);
            }
            userService.updateCacheByAvatar(userId, userType, avatarPath); // 主动更新缓存
            log.info("用户头像更新成功，用户ID: {}", userId);
            // 返回上传成功结果
            return Result.success(avatarPath);

        } catch (IOException e) {
            log.error("文件上传失败，可能是文件读取问题", e);
            return Result.error("文件上传失败，请检查文件内容");
        } catch (Exception e) {
            log.error("上传头像失败，用户ID: {}, 用户类型: {}", userId, userType, e);
            return Result.error("上传头像失败，请稍后再试");
        }
    }

    /**
     * 与模型进行聊天的接口
     *
     * @param userMessages 用户的消息列表，用于与模型进行对话
     * @param userId 用户ID，用于标识用户
     * @param userType 用户类型，用于区分用户角色
     * @param dialoguesId 对话ID，用于记录对话内容
     * @return 返回一个SseEmitter对象，用于建立长连接并实时推送消息
     */
    @GetMapping(value = "/chat")
    public SseEmitter chatWithModel(String userMessages, String userId, int userType, int dialoguesId) {
        System.out.println("开始对话 "+userMessages);
        // 如果 dialoguesId 为 0，进行初始化
        if (dialoguesId == 0) {
            ResultBoolean result1 = userService.dialoguesNew(userId, userType);
            if (result1.getBool()) {
                dialoguesId = Integer.parseInt(result1.getValue().toString());
            } else {
                throw new IllegalArgumentException("无法初始化 dialoguesId");
            }
        }
        // 创建局部 final 副本
        final int finalizedDialoguesId = dialoguesId;
        ConcurrentLinkedQueue<String> messageQueue = new ConcurrentLinkedQueue<>();
        List<String> userMessagesList = new ArrayList<>();
        userMessagesList.add(userMessages);
        SseEmitter emitter = new SseEmitter();
        StringBuilder answer = new StringBuilder();

// 引入线程池
        ExecutorService executorService = Executors.newCachedThreadPool();

        executorService.submit(() -> {
            try {
                List<ChatMessage> messages = new ArrayList<>();
                for (String userMessage : userMessagesList) {
                    messages.add(new ChatMessage(ChatMessageRole.USER.value(), userMessage+",回答时不要输出任何表情"));
                }
                ZhiPuApiUtil.ZhihuApi(messages, messageQueue);
            } catch (JsonProcessingException e) {
                emitter.completeWithError(e);
            }
            try {
                long startTime = System.currentTimeMillis();
                while (true) {
                    String message = messageQueue.poll();

                    if (message != null) {
                        emitter.send(message);
                        startTime = System.currentTimeMillis();
                        answer.append(message);
                    }

                    if (message == null && System.currentTimeMillis() - startTime > 1000) {
                        try {
                            userService.dialoguesQuestions(
                                    userId,
                                    userType,
                                    finalizedDialoguesId,
                                    userMessagesList.getFirst(),
                                    answer.toString()
                            );
                        } catch (Exception e) {
                            log.error("保存用户对话数据时发生未知错误，userId: {}, userType: {}", userId, userType, e);
                        }
                        break;
                    }

                    sleep(50);
                }
            } catch (Exception e) {
                emitter.completeWithError(e);
            } finally {
                messageQueue.clear();
                emitter.complete();
                log.info("连接关闭");
            }
        });

        return emitter;
    }




    @PutMapping("/modify-user-info")
    public Result modifyUserInfo(@RequestParam(value = "userId") String userId,
                                 @RequestParam(value = "userType") Integer userType,
                                 @RequestParam(value = "contacts") String contacts) {

        // 输入参数校验
        if (!StringUtils.hasText(userId)) {
            log.warn("无效的userId: {}", userId);
            return Result.error("用户ID不能为空。");
        }

        if (userType == null || userType < 0 || userType > 2) { // 用户类型为0,1,2
            log.warn("无效的userType: {}", userType);
            return Result.error("无效的用户类型。");
        }

        if (contacts == null) {
            log.warn("无效的contacts: {}", contacts);
            return Result.error("联系方式不能为空。");
        }
        if (!isValidPhoneNumber(contacts)) {
            log.warn("联系方式格式错误: {}", contacts);
            return Result.error("联系方式格式不正确。");
        }

        try {
            // 记录操作日志
            log.info("正在更新用户资料，userId: {}, userType: {}, contacts: {}", userId, userType, contacts);

            // 调用服务方法更新用户资料
            ResultBoolean result = userService.modifyUserInfo(userId, userType, contacts);

            // 判断结果并返回相应的响应
            if (result.getBool()) {
                log.info("成功更新用户 {} 的资料", userId);
                return Result.success(result.getValue());
            } else {
                log.warn("更新用户 {} 的资料失败", userId);
                return Result.error("更新用户资料失败");
            }

        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常
            log.error("更新用户资料时参数无效，userId: {}, userType: {}, contacts: {}", userId, userType, contacts, e);
            return Result.error("无效的输入参数。");

        } catch (DataNotFoundException e) {
            // 数据未找到异常
            log.error("未找到用户 {} 的相关数据", userId, e);
            return Result.error("未找到用户相关数据，无法更新资料。");

        } catch (Exception e) {
            // 捕获其他异常
            log.error("更新用户资料时发生未知错误，userId: {}, userType: {}, contacts: {}", userId, userType, contacts, e);
            return Result.error("发生了未知错误，请稍后重试。");
        }
    }

    /**
     * 修改用户密码的接口
     *
     * @param userId 用户ID，用于标识需要修改密码的用户
     * @param newPassword 新的密码，用户希望设置的新密码
     * @param userType 用户类型，用于区分不同类型的用户（如管理员、普通用户等）
     * @return 返回修改密码的结果，包括成功或失败的提示信息
     */
    @PutMapping("/modify-password")
    public Result modifyPassword(@RequestParam String userId,
                                 @RequestParam String newPassword,
                                 @RequestParam int userType)
    {
         try{
             ResultBoolean resultBoolean = userService.modifyPassword(userId,userType,newPassword);
             if(resultBoolean.getBool()){
                 return Result.success("密码修改成功");
             }else{
                 return Result.error("密码修改失败");
             }
         } catch (Exception e){
             return Result.error("密码修改失败");
         }
    }


    /**
     * 检查文件名是否表明该文件可能是一个图像文件
     * 通过比较文件名的扩展名来判断文件是否可能是图像文件
     *
     * @param fileName 文件名，用于检查其是否为图像文件
     * @return 如果文件名以常见的图像文件扩展名结尾，则返回true；否则返回false
     */
    public boolean isImageFile(@NotNull String fileName) {
        String lowerCaseFileName = fileName.toLowerCase();
        return lowerCaseFileName.endsWith(".jpg") ||
                lowerCaseFileName.endsWith(".jpeg") ||
                lowerCaseFileName.endsWith(".png") ||
                lowerCaseFileName.endsWith(".gif");
    }

    /**
     * 校验电话号码格式是否合法
     * @param phoneNumber 电话号码
     * @return true: 合法，false: 不合法
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        System.out.println("phoneNumber: " + phoneNumber+"验证格式"+phoneRegex);
        return phoneNumber.matches(phoneRegex);
    }
}
