package org.clzql.spring_admin.controller;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import com.aliyun.oss.ServiceException;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

import org.clzql.spring_admin.exception.DatabaseConnectionException;
import org.clzql.spring_admin.dto.ExcelClassStudent;
import org.clzql.spring_admin.dto.ExcelTeacher;
import org.clzql.spring_admin.dto.Result;
import org.clzql.spring_admin.dto.ResultBoolean;
import org.clzql.spring_admin.entity.Students;
import org.clzql.spring_admin.entity.Teachers;
import org.clzql.spring_admin.service.AcademicStaffService;
import org.clzql.spring_admin.service.impl.QuestionTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class AcademicStaffController {
    @Autowired
    private QuestionTypeService questionTypeService;
    @Autowired
    private AcademicStaffService academicStaffService;

    private static final Logger logger = LoggerFactory.getLogger(AcademicStaffController.class);


    /**
     * 获取问题类型信息接口
     *
     * @return 包含问题类型信息的响应结果
     */

    @GetMapping("/get-question-info")
    public Result getQuestionInfo() {
        logger.info("开始调用 getQuestionInfo 接口");

        try {
            // 从服务层获取所有问题类型
            ResultBoolean result = questionTypeService.getAllQuestionTypes();

            if (result == null) {
                logger.warn("questionTypeService 返回结果为空");
                return Result.error("获取失败，服务响应异常");
            }

            if (result.getBool()) {
                logger.info("成功获取问题类型信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取问题类型失败: {}", result.getValue());
                return Result.error("获取失败: " + result.getValue());
            }
        } catch (Exception e) {
            // 捕获所有异常并记录错误日志
            logger.error("调用 getQuestionInfo 接口时发生异常", e);
            return Result.error("获取失败，服务器内部错误，请稍后重试");
        }
    }


    /**
     * 获取班级信息
     * <p>
     * 通过调用服务层方法获取所有班级的列表信息。
     *
     * @return 包含班级列表的响应结果
     */
    @GetMapping("/get-class-info")
    public Result getClassList() {
        logger.info("收到获取班级信息的请求");

        try {
            // 调用服务层获取班级列表
            logger.info("正在调用 AcademicStaffService 获取班级列表...");
            ResultBoolean result = academicStaffService.getClassList();

            if (result != null && result.getBool()) {
                logger.info("成功获取班级信息: {}", result.getValue());
                return Result.success(result.getValue());
            } else {
                logger.warn("获取班级信息失败");
                return Result.error("获取班级信息失败");
            }

        } catch (IllegalArgumentException e) {
            // 捕获参数相关的异常
            logger.error("获取班级信息请求参数异常", e);
            return Result.error("请求参数异常");
        } catch (Exception e) {
            // 捕获其他异常
            logger.error("服务器内部错误，无法获取班级信息", e);
            return Result.error("服务器内部错误");
        }
    }

    /**
     * 获取所有老师信息
     *
     * 调用服务层方法，获取所有老师的账户信息。
     *
     * @return 返回包含所有老师账户信息的响应
     */
    @GetMapping("/get-teacher-account-info")
    public Result getTeacherList() {
        logger.info("收到获取所有老师信息的请求");

        try {
            logger.info("正在调用 AcademicStaffService 获取老师账户信息...");
            ResultBoolean result = academicStaffService.getTeacherList();

            if (result != null && result.getBool()) {
                logger.info("成功获取老师信息: {}", result.getValue());
                return Result.success(result.getValue());
            } else {
                logger.warn("获取老师信息失败");
                return Result.error("获取老师信息失败");
            }

        } catch (Exception e) {
            logger.error("服务器内部错误，无法获取老师信息", e);
            return Result.error("服务器内部错误");
        }
    }

    /**
     * 获取班级的学生列表
     * <p>
     * 本方法通过班级ID查询并返回该班级的所有学生信息
     * 使用GetMapping注解限定HTTP请求方法为GET，表示查询操作
     *
     * @param classId 班级ID，用于标识需要查询学生信息的班级
     * @return 返回班级学生信息，成功则返回学生列表，失败则返回错误信息
     */
    @GetMapping("/get-class-student")
    public Result getStudentList(@RequestParam("classId") long classId) {

        logger.info("收到获取班级学生列表的请求: classId={}", classId);

        // 参数校验
        if (classId <= 0) {
            logger.warn("获取班级学生列表请求参数无效: classId={}", classId);
            return Result.error("班级ID无效");
        }

        try {
            logger.info("正在调用 AcademicStaffService 获取班级学生列表...");
            ResultBoolean result = academicStaffService.getStudentList(classId);

            if (result != null && result.getBool()) {
                logger.info("成功获取班级学生列表: classId={}", classId);
                return Result.success(result.getValue());
            } else {
                logger.warn("获取班级学生列表失败: classId={}", classId);
                return Result.error("获取学生信息失败");
            }

        } catch (IllegalArgumentException e) {
            logger.error("获取班级学生列表时发生参数异常: classId={}", classId, e);
            return Result.error("请求参数错误");
        } catch (Exception e) {
            logger.error("服务器内部错误，无法获取班级学生列表: classId={}", classId, e);
            return Result.error("服务器内部错误");
        }
    }
    /**
     * 获取专业列表
     * <p>
     * 本方法用于查询所有的专业信息
     * 使用 GetMapping 注解，限定 HTTP 请求方法为 GET，表示查询操作
     *
     * @return 返回专业列表，成功则返回专业信息，失败则返回错误信息
     */
    @GetMapping("/get-major-list")
    public Result getMajorList() {
        // 记录接收到的请求
        logger.info("收到获取专业列表的请求");

        // 模拟业务处理开始
        long startTime = System.currentTimeMillis();
        logger.info("开始调用 AcademicStaffService 获取专业列表...");

        try {
            // 调用服务层获取专业列表
            ResultBoolean result = academicStaffService.getMajorList();

            // 检查服务层返回结果并做相应的处理
            if (result != null && result.getBool()) {
                // 记录成功日志
                logger.info("成功获取专业列表");
                long endTime = System.currentTimeMillis();
                logger.info("获取专业列表操作完成，耗时：" + (endTime - startTime) + " 毫秒");
                return Result.success(result.getValue());
            } else {
                // 记录失败日志
                logger.warn("获取专业列表失败，返回结果为空或失败");
                return Result.error("获取专业信息失败");
            }
        } catch (ServiceException e) {
            // 记录服务层异常日志
            logger.error("获取专业列表时发生服务层异常", e);
            return Result.error("服务错误，请稍后重试");

        } catch (Exception e) {
            // 记录一般异常日志
            logger.error("获取专业列表时发生未知异常", e);
            return Result.error("服务器内部错误");
        } finally {
            // 记录结束日志
            logger.info("获取专业列表接口执行完毕");
        }
    }
    /**
     * 获取所有老师信息
     * <p>
     * 本方法用于获取所有教师的详细信息。通过调用服务层方法从数据库中获取数据。
     * 使用 GetMapping 注解，限定 HTTP 请求方法为 GET，表示查询操作。
     *
     * @return 返回教师信息列表，成功则返回详细信息，失败则返回错误信息
     */
    @GetMapping("/get-teacher-info")
    public Result getTeacherInfoList() {
        // 记录请求开始
        logger.info("开始处理获取所有教师信息的请求");

        // 模拟业务处理开始
        long startTime = System.currentTimeMillis();
        logger.info("调用 AcademicStaffService 获取教师信息列表...");

        try {
            // 调用服务层获取教师信息列表
            ResultBoolean result = academicStaffService.getTeacherInfoList();

            // 检查服务层返回结果并做相应的处理
            if (result != null && result.getBool()) {
                // 记录成功日志
                logger.info("成功获取教师信息列表");
                long endTime = System.currentTimeMillis();
                logger.info("获取教师信息列表操作完成，耗时：" + (endTime - startTime) + " 毫秒");

                return Result.success(result.getValue());
            } else {
                // 记录失败日志
                logger.warn("获取教师信息列表失败，返回结果为空或失败");
                return Result.error("获取教师信息失败");
            }
        } catch (ServiceException e) {
            // 记录服务层异常日志
            logger.error("获取教师信息时发生服务层异常", e);
            return Result.error("服务错误，请稍后重试");

        } catch (Exception e) {
            // 记录一般异常日志
            logger.error("获取教师信息时发生未知异常", e);
            return Result.error("服务器内部错误");

        } finally {
            // 记录结束日志
            logger.info("获取教师信息接口执行完毕");
        }
    }
    /**
     * 获取所有学生信息
     * <p>
     * 本方法用于获取所有学生的详细信息。通过调用服务层方法从数据库中获取数据。
     * 使用 GetMapping 注解，限定 HTTP 请求方法为 GET，表示查询操作。
     *
     * @return 返回学生信息列表，成功则返回详细信息，失败则返回错误信息
     */
    @GetMapping("/get-student-info")
    public Result getStudentInfoList() {
        // 记录请求开始
        logger.info("开始处理获取所有学生信息的请求");

        // 模拟业务处理开始
        long startTime = System.currentTimeMillis();
        logger.info("调用 AcademicStaffService 获取学生信息列表...");

        try {
            // 调用服务层获取学生信息列表
            ResultBoolean result = academicStaffService.getStudentInfoList();

            // 校验服务返回的结果
            if (result != null && result.getBool()) {
                // 记录成功日志
                logger.info("成功获取学生信息列表");
                long endTime = System.currentTimeMillis();
                logger.info("获取学生信息列表操作完成，耗时：" + (endTime - startTime) + " 毫秒");

                return Result.success(result.getValue());
            } else {
                // 记录失败日志
                logger.warn("获取学生信息列表失败，返回结果为空或失败");
                return Result.error("获取学生信息失败");
            }

        } catch (DatabaseConnectionException e) {
            // 记录数据库连接异常日志
            logger.error("获取学生信息时发生数据库连接异常", e);
            return Result.error("数据库连接错误，请稍后重试");

        } catch (ServiceException e) {
            // 记录服务层异常日志
            logger.error("获取学生信息时发生服务层异常", e);
            return Result.error("服务错误，请稍后重试");

        } catch (Exception e) {
            // 记录一般异常日志
            logger.error("获取学生信息时发生未知异常", e);
            return Result.error("服务器内部错误");

        } finally {
            // 记录结束日志
            logger.info("获取学生信息接口执行完毕");
        }
    }


    /**
     * 搜索学生
     * <p>
     * 本方法用于根据学生ID或姓名搜索学生。可以通过一个或多个参数进行搜索。
     * 使用 GetMapping 注解，限定 HTTP 请求方法为 GET，表示查询操作。
     *
     * @param studentId 学生ID，可选
     * @param name 学生姓名，可选
     * @return 返回搜索结果，成功则返回学生信息，失败则返回错误信息
     */
    @GetMapping("/search-student")
    public Result searchStudent(@RequestParam(value = "studentId", required = false) String studentId,
                                @RequestParam(value = "name", required = false) String name) {
        // 记录请求开始
        logger.info("开始处理搜索学生请求，studentId: {}, name: {}", studentId, name);

        // 校验输入参数
        if ((studentId == null || studentId.trim().isEmpty()) && (name == null || name.trim().isEmpty())) {
            logger.warn("输入参数为空，studentID和name不能同时为空");
            return Result.error("学生ID或姓名不能为空");
        }

        // 记录服务层调用开始
        long startTime = System.currentTimeMillis();
        logger.info("调用 AcademicStaffService.searchStudent 方法，开始搜索学生信息...");

        try {
            // 调用服务层进行搜索
            ResultBoolean result = academicStaffService.searchStudent(studentId, name);

            // 校验服务返回结果
            if (result != null && result.getBool()) {
                // 记录成功日志
                long endTime = System.currentTimeMillis();
                logger.info("成功搜索到学生信息，耗时：{} 毫秒", (endTime - startTime));
                return Result.success(result.getValue());
            } else {
                // 记录失败日志
                logger.warn("未能搜索到符合条件的学生，studentId: {}, name: {}", studentId, name);
                return Result.error("未找到符合条件的学生");
            }
        } catch (Exception e) {
            // 捕获并处理异常
            logger.error("搜索学生过程中发生异常", e);
            return Result.error("服务器内部错误，请稍后重试");
        } finally {
            // 记录结束日志
            logger.info("搜索学生请求处理完毕");
        }
    }


    /**
     * 添加学生
     * <p>
     * 根据提供的学生ID、姓名和班级ID来添加学生信息。
     *
     * @param studentId 学生ID
     * @param name 学生姓名
     * @param classId 班级ID
     * @return 返回操作结果，成功则返回成功信息，失败则返回错误信息
     */
    @GetMapping("/add-student")
    public Result addStudent(
            @RequestParam(value = "studentId") @NotNull(message = "学生ID不能为空") String studentId,
            @RequestParam(value = "name") @NotNull(message = "姓名不能为空") String name,
            @RequestParam(value = "classId") long classId) {

        // 日志记录学生添加请求
        logger.info("接收到添加学生请求, 学生ID: {}, 姓名: {}, 班级ID: {}", studentId, name, classId);

        // 校验输入数据的有效性
        if (studentId.trim().isEmpty() || name.trim().isEmpty()) {
            logger.warn("学生ID或姓名为空, 请求无效");
            return Result.error("学生ID和姓名不能为空");
        }

        // 调用服务层添加学生
        try {
            ResultBoolean result = academicStaffService.addStudent(studentId, name, classId);
            // 根据操作结果返回响应
            if (result.getBool()) {
                logger.info("学生添加成功, 学生ID: {}", studentId);
                return Result.success(result.getValue());
            } else {
                logger.error("添加学生失败, 学生ID: {}", studentId);
                return Result.error("添加学生失败：" + result.getValue());
            }
        } catch (Exception e) {
            logger.error("添加学生过程中发生异常, 学生ID: {}, 错误信息: {}", studentId, e.getMessage());
            return Result.error("服务器内部错误，添加学生失败");
        }
    }

    /**
     * 添加问题库类型
     * 通过GET请求处理添加新的问题库类型
     *
     * @param questionBankTypeName 新问题库类型的名称，通过请求参数"new_question_bank_name"获取
     * @return 返回添加结果，成功则返回成功信息，失败则返回错误信息
     */
    @PostMapping("/add-question-bank-type")
    public Result addQuestionBankType(@RequestParam("new_question_bank_name") String questionBankTypeName) {
        // 记录接收到的请求
        logger.info("收到添加问题库类型的请求，名称: {}", questionBankTypeName);

        // 1. 输入校验
        if (questionBankTypeName == null || questionBankTypeName.trim().isEmpty()) {
            logger.error("输入验证失败: 问题库类型名称不能为空");
            return Result.error("问题库类型名称不能为空");
        }

        // 限制输入长度，防止超长数据
        if (questionBankTypeName.length() > 254) {
            logger.error("输入验证失败: 问题库类型名称长度超过100字符");
            return Result.error("问题库类型名称长度不能超过100字符");
        }


        try {
            // 2. 调用服务层方法添加问题库类型
            ResultBoolean result = questionTypeService.addQuestionBankType(questionBankTypeName);

            // 3. 根据结果返回响应
            if (result.getBool()) {
                logger.info("问题库类型添加成功，名称: {}", questionBankTypeName);
                return Result.success("问题库类型添加成功: " + result.getValue());
            } else {
                logger.warn("问题库类型添加失败，原因: {}", result.getValue());
                return Result.error("问题库类型添加失败: " + result.getValue());
            }
        } catch (Exception e) {
            // 4. 异常处理，避免程序崩溃
            logger.error("添加问题库类型时发生异常", e);
            return Result.error("系统异常，请稍后重试");
        }
    }

    /**
     * 新建班级（无导入名单）
     *
     * 接收班级基本信息，调用服务层方法新建一个班级。
     *
     * @param className 班级名称
     * @param teacherId 教师ID
     * @param subject   学科名称
     * @param semester  学期信息
     * @return 返回创建结果，成功返回班级信息，失败返回错误信息
     */
    @PostMapping("/add-class-not-file")
    public Result addClassNotFile(@RequestParam("className") String className,
                                  @RequestParam("teacherId") String teacherId,
                                  @RequestParam("subject") String subject,
                                  @RequestParam("semester") String semester) {

        logger.info("收到新建班级的请求: className={}, teacherId={}, subject={}, semester={}",
                className, teacherId, subject, semester);

        // 参数校验
        if (className == null || className.isEmpty()
                || teacherId == null || teacherId.isEmpty()
                || subject == null || subject.isEmpty()
                || semester == null || semester.isEmpty()) {
            logger.warn("新建班级请求参数无效: className={}, teacherId={}, subject={}, semester={}",
                    className, teacherId, subject, semester);
            return Result.error("请求参数无效");
        }

        try {
            logger.info("正在调用 AcademicStaffService 新建班级...");
            ResultBoolean result = academicStaffService.addClassNotFile(className, teacherId, subject, semester);

            if (result != null && result.getBool()) {
                logger.info("成功新建班级: className={}, 返回结果: {}", className, result.getValue());
                return Result.success(result.getValue());
            } else {
                logger.warn("新建班级失败: className={}", className);
                return Result.error("新建班级失败");
            }

        } catch (IllegalArgumentException e) {
            logger.error("新建班级时发生参数异常: className={}", className, e);
            return Result.error("请求参数错误");
        } catch (Exception e) {
            logger.error("服务器内部错误，无法新建班级: className={}", className, e);
            return Result.error("服务器内部错误");
        }
    }

    /**
     * 添加学生账号
     * <p>
     * 根据提供的学生信息，添加学生账号。
     *
     * @param students 学生信息
     * @return 返回操作结果，成功则返回成功信息，失败则返回错误信息
     */
    @PostMapping("/add-student-account")
    public Result addStudentAccount(@RequestBody  Students students) {
        // 日志记录学生账号添加请求
        logger.info("接收到添加学生账号请求, 学生信息: {}", students);

        // 校验学生信息
        if (students.getStudentId().trim().isEmpty() || students.getName().trim().isEmpty()) {
            logger.warn("学生信息无效，学生ID或姓名为空, 请求无效");
            return Result.error("学生ID和姓名不能为空");
        }

        // 调用服务层添加学生账号
        try {
            ResultBoolean result = academicStaffService.addStudentAccount(students);
            // 根据操作结果返回响应
            if (result.getBool()) {
                logger.info("学生账号添加成功, 学生ID: {}", students.getStudentId());
                return Result.success(result.getValue());
            } else {
                logger.error("添加学生账号失败, 学生ID: {}", students.getStudentId());
                return Result.error("添加学生账号失败：" + result.getValue());
            }
        } catch (Exception e) {
            logger.error("添加学生账号过程中发生异常, 错误信息: {}", e.getMessage());
            return Result.error("服务器内部错误，添加学生账号失败");
        }
    }

    /**
     * 添加教师账号
     * <p>
     * 根据提供的教师信息，添加教师账号。
     *
     * @param teachers 教师信息
     * @return 返回操作结果，成功则返回成功信息，失败则返回错误信息
     */
    @PostMapping("/add-teacher-account")
    public Result addTeacherAccount(@RequestBody @Valid Teachers teachers) {
        // 日志记录教师账号添加请求
        logger.info("接收到添加教师账号请求, 教师信息: {}", teachers);

        // 校验教师信息
        if (teachers.getTeacherId().trim().isEmpty() || teachers.getName().trim().isEmpty()) {
            logger.warn("教师信息无效，教师ID或姓名为空, 请求无效");
            return Result.error("教师ID和姓名不能为空");
        }

        // 调用服务层添加教师账号
        try {
            ResultBoolean result = academicStaffService.addTeacherAccount(teachers);
            // 根据操作结果返回响应
            if (result.getBool()) {
                logger.info("教师账号添加成功, 教师ID: {}", teachers.getTeacherId());
                return Result.success(result.getValue());
            } else {
                logger.error("添加教师账号失败, 教师ID: {}", teachers.getTeacherId());
                return Result.error("添加教师账号失败：" + result.getValue());
            }
        } catch (Exception e) {
            logger.error("添加教师账号过程中发生异常, 错误信息: {}", e.getMessage());
            return Result.error("服务器内部错误，添加教师账号失败");
        }
    }

    /**
     * 批量导入教师数据
     * <p>
     * 通过上传的Excel文件解析教师数据并批量导入系统。
     * 使用 PostMapping 注解，限定 HTTP 请求方法为 POST，表示上传操作。
     *
     * @param file 上传的Excel文件
     * @return 返回导入结果，成功则返回成功信息，失败则返回错误信息
     */
    @PostMapping("/add-teacher-list")
    public Result addTeacherList(@RequestParam("file") MultipartFile file) {
        // 日志记录上传开始
        logger.info("开始上传教师数据文件，文件大小: {} KB", file.getSize() / 1024);

        // 校验文件是否为空
        if (file.isEmpty()) {
            logger.warn("上传的文件为空");
            return Result.error("上传的文件不能为空");
        }

        // 设置Excel导入参数
        ImportParams params = new ImportParams();
        params.setTitleRows(0);  // 设置标题行数
        params.setHeadRows(1);   // 设置头部行数

        try {
            // 解析Excel文件
            logger.info("开始解析上传的Excel文件...");
            List<ExcelTeacher> list = ExcelImportUtil.importExcel(file.getInputStream(), ExcelTeacher.class, params);

            // 校验解析出的数据
            if (list != null && !list.isEmpty()) {
                // 调用服务层保存数据
                logger.info("Excel文件解析成功，开始保存教师数据...");
                ResultBoolean result = academicStaffService.addTeacherFile(list);

                // 根据保存结果返回不同响应
                if (result.getBool()) {
                    logger.info("教师数据保存成功");
                    return Result.success(result.getValue());
                } else {
                    logger.error("保存教师数据失败");
                    return Result.error(result.getValue().toString());
                }
            } else {
                logger.warn("Excel文件没有数据或数据解析失败");
                return Result.error("没有数据或数据解析失败");
            }
        } catch (Exception e) {
            // 异常处理
            logger.error("导入教师数据过程中发生异常", e);
            return Result.error("批量导入失败，服务器内部错误");
        }
    }
    /**
     * 批量导入学生数据
     * <p>
     * 通过上传的Excel文件解析学生数据并批量导入系统。
     * 使用 PostMapping 注解，限定 HTTP 请求方法为 POST，表示上传操作。
     *
     * @param file 上传的Excel文件
     * @return 返回导入的结果，成功则返回成功信息，失败则返回错误信息
     */
    @PostMapping("/add-student-list")
    public Result addStudentList(@RequestParam("file") MultipartFile file) {
        // 日志记录上传开始
        logger.info("开始上传学生数据文件，文件大小: {} KB", file.getSize() / 1024);

        // 校验文件是否为空
        if (file.isEmpty()) {
            logger.warn("上传的文件为空");
            return Result.error("上传的文件不能为空");
        }

        // 设置Excel导入参数
        ImportParams params = new ImportParams();
        params.setTitleRows(0);  // 设置标题行数
        params.setHeadRows(1);   // 设置头部行数

        try {
            // 解析Excel文件
            logger.info("开始解析上传的Excel文件...");
            List<ExcelClassStudent> list = ExcelImportUtil.importExcel(file.getInputStream(), ExcelClassStudent.class, params);

            // 校验解析出的数据
            if (list != null && !list.isEmpty()) {
                // 调用服务层保存数据
                logger.info("Excel文件解析成功，开始保存学生数据...");
                ResultBoolean result = academicStaffService.addStudentFile(list);

                // 根据保存结果返回不同响应
                if (result.getBool()) {
                    logger.info("学生数据保存成功");
                    return Result.success(result.getValue());
                } else {
                    logger.error("保存学生数据失败");
                    return Result.error("批量导入失败");
                }
            } else {
                logger.warn("Excel文件没有数据或数据解析失败");
                return Result.error("没有数据或数据解析失败");
            }
        } catch (Exception e) {
            // 异常处理
            logger.error("导入学生数据过程中发生异常", e);
            return Result.error("批量导入失败，服务器内部错误");
        }
    }

    /**
     * 导入Excel文件并添加学生数据
     * <p>
     * 本方法通过上传的Excel文件解析并提取学生数据，然后将数据添加到系统中。
     * 使用 PostMapping 注解，限定 HTTP 请求方法为 POST，表示上传操作。
     *
     * @param className 班级名称
     * @param teacherId 教师ID
     * @param subject   学科名称
     * @param semester  学期
     * @param file      上传的Excel文件
     * @return 返回上传并导入的结果，成功则返回成功信息，失败则返回错误信息
     */
    @PostMapping("/upload-excel")
    public Result excelUpload(@RequestParam("className") String className,
                              @RequestParam("teacherId") String teacherId,
                              @RequestParam("subject") String subject,
                              @RequestParam("semester") String semester,
                              @RequestParam("file") MultipartFile file) {
        // 日志记录开始
        logger.info("开始上传Excel文件，className: {}, teacherId: {}, subject: {}, semester: {}", className, teacherId, subject, semester);

        // 校验输入参数是否为空
        if (className == null || className.trim().isEmpty() || teacherId == null || teacherId.trim().isEmpty()
                || subject == null || subject.trim().isEmpty() || semester == null || semester.trim().isEmpty()) {
            logger.warn("输入参数存在空值，className: {}, teacherId: {}, subject: {}, semester: {}", className, teacherId, subject, semester);
            return Result.error("班级信息不能为空");
        }

        // 校验文件是否为空
        if (file.isEmpty()) {
            logger.warn("上传的文件为空");
            return Result.error("上传的文件不能为空");
        }

        // 设置Excel导入参数
        ImportParams params = new ImportParams();
        params.setTitleRows(0);  // 设置标题行数
        params.setHeadRows(1);   // 设置头部行数

        try {
            // 解析Excel文件
            logger.info("开始解析上传的Excel文件...");
            List<ExcelClassStudent> list = ExcelImportUtil.importExcel(file.getInputStream(), ExcelClassStudent.class, params);

            // 校验解析出的数据
            if (list != null && !list.isEmpty()) {
                // 调用服务层保存数据
                logger.info("Excel文件解析成功，开始保存学生数据...");
                ResultBoolean result = academicStaffService.addClassFile(className, teacherId, subject, semester, list);

                // 根据保存结果返回不同响应
                if (result.getBool()) {
                    logger.info("学生数据保存成功");
                    return Result.success(result.getValue());
                } else {
                    logger.error("保存学生数据失败");
                    return Result.error("导入失败");
                }
            } else {
                logger.warn("Excel文件没有数据或数据解析失败");
                return Result.error("没有数据或数据解析失败");
            }
        } catch (Exception e) {
            // 异常处理
            logger.error("导入Excel文件过程中发生异常", e);
            return Result.error("导入失败，服务器内部错误");
        }
    }


    /**
     * 修改学生账号
     * <p>
     * 根据学生信息修改学生账号
     *
     * @param students 学生信息
     * @return 返回操作结果，成功则返回成功信息，失败则返回错误信息
     */
    @PutMapping("/change-student-account")
    public Result changeStudentAccount(@RequestBody @Valid Students students) {
        // 日志记录修改学生账号请求
        logger.info("接收到修改学生账号请求, 学生信息: {}", students);

        // 校验学生信息
        if (students.getStudentId().trim().isEmpty() || students.getName().trim().isEmpty()) {
            logger.warn("学生信息无效，学生ID或姓名为空, 请求无效");
            return Result.error("学生ID和姓名不能为空");
        }

        // 调用服务层修改学生账号
        try {
            ResultBoolean result = academicStaffService.updateStudentAccount(students);
            // 根据操作结果返回响应
            if (result.getBool()) {
                logger.info("学生账号修改成功, 学生ID: {}", students.getStudentId());
                return Result.success(result.getValue());
            } else {
                logger.error("修改学生账号失败, 学生ID: {}", students.getStudentId());
                return Result.error("修改学生账号失败：" + result.getValue());
            }
        } catch (Exception e) {
            logger.error("修改学生账号过程中发生异常, 错误信息: {}", e.getMessage());
            return Result.error("服务器内部错误，修改学生账号失败");
        }
    }

    /**
     * 修改教师账号
     * <p>
     * 根据教师信息修改教师账号
     *
     * @param teachers 教师信息
     * @return 返回操作结果，成功则返回成功信息，失败则返回错误信息
     */
    @PutMapping("/change-teacher-account")
    public Result changeTeacherAccount(@RequestBody @Valid Teachers teachers) {
        // 日志记录修改教师账号请求
        logger.info("接收到修改教师账号请求, 教师信息: {}", teachers);

        // 校验教师信息
        if (teachers.getTeacherId().trim().isEmpty() || teachers.getName().trim().isEmpty()) {
            logger.warn("教师信息无效，教师ID或姓名为空, 请求无效");
            return Result.error("教师ID和姓名不能为空");
        }

        // 调用服务层修改教师账号
        try {
            ResultBoolean result = academicStaffService.updateTeacherAccount(teachers);
            // 根据操作结果返回响应
            if (result.getBool()) {
                logger.info("教师账号修改成功, 教师ID: {}", teachers.getTeacherId());
                return Result.success(result.getValue());
            } else {
                logger.error("修改教师账号失败, 教师ID: {}", teachers.getTeacherId());
                return Result.error("修改教师账号失败：" + result.getValue());
            }
        } catch (Exception e) {
            logger.error("修改教师账号过程中发生异常, 错误信息: {}", e.getMessage());
            return Result.error("服务器内部错误，修改教师账号失败");
        }
    }

    /**
     * 修改班级信息
     *
     * 根据提供的班级ID和其他信息更新班级详情。
     *
     * @param classId   班级ID
     * @param className 班级名称
     * @param teacherId 教师ID
     * @param subject   学科名称
     * @param semester  学期信息
     * @return 返回修改结果，成功则返回更新后的班级信息，失败则返回错误信息
     */
    @PutMapping("/update-class-info")
    public Result updateClassInfo(@RequestParam("classId") long classId,
                                  @RequestParam("className") String className,
                                  @RequestParam("teacherId") String teacherId,
                                  @RequestParam("subject") String subject,
                                  @RequestParam("semester") String semester) {

        logger.info("收到修改班级信息的请求: classId={}, className={}, teacherId={}, subject={}, semester={}",
                classId, className, teacherId, subject, semester);

        // 参数校验
        if (classId <= 0 || className == null || className.isEmpty()
                || teacherId == null || teacherId.isEmpty()
                || subject == null || subject.isEmpty()
                || semester == null || semester.isEmpty()) {
            logger.warn("修改班级信息请求参数无效: classId={}, className={}, teacherId={}, subject={}, semester={}",
                    classId, className, teacherId, subject, semester);
            return Result.error("请求参数无效");
        }

        try {
            logger.info("开始调用 AcademicStaffService 更新班级信息...");
            ResultBoolean result = academicStaffService.updateClassInfo(classId, className, teacherId, subject, semester);

            if (result != null && result.getBool()) {
                logger.info("成功更新班级信息: classId={}, 返回结果: {}", classId, result.getValue());
                return Result.success(result.getValue());
            } else {
                logger.warn("更新班级信息失败: classId={}", classId);
                return Result.error("修改班级信息失败");
            }

        } catch (IllegalArgumentException e) {
            logger.error("修改班级信息时出现参数异常: classId={}", classId, e);
            return Result.error("请求参数错误");
        } catch (Exception e) {
            logger.error("服务器内部错误，无法更新班级信息: classId={}", classId, e);
            return Result.error("服务器内部错误");
        }
    }


    /**
     * 删除账号
     * <p>
     * 根据用户类型和用户ID删除对应的账号
     *
     * @param params 包含用户类型和用户ID的参数
     * @return 返回操作结果，成功则返回成功信息，失败则返回错误信息
     */
    @DeleteMapping("/delete-account")
    public Result deleteAccount(@RequestBody Map<String, String> params) {
        // 日志记录删除账号请求
        String userType = params.get("userType");
        String userID = params.get("userId");

        // 参数校验
        if (userType == null || userID == null || userType.isEmpty() || userID.isEmpty()) {
            logger.warn("删除账号请求无效，userType 或 userId 为空");
            return Result.error("用户类型或用户ID不能为空");
        }

        logger.info("接收到删除账号请求, 用户类型: {}, 用户ID: {}", userType, userID);

        // 调用服务层删除账号
        try {
            ResultBoolean result = academicStaffService.deleteAccount(userType, userID);
            // 根据操作结果返回响应
            if (result.getBool()) {
                logger.info("账号删除成功, 用户ID: {}", userID);
                return Result.success(result.getValue());
            } else {
                logger.error("删除账号失败, 用户ID: {}", userID);
                return Result.error("删除账号失败：" + result.getValue());
            }
        } catch (Exception e) {
            logger.error("删除账号过程中发生异常, 错误信息: {}", e.getMessage());
            return Result.error("服务器内部错误，删除账号失败");
        }
    }


    /**
     * 启用或禁用题库类型
     *
     * @param questionBankTypeId 题库类型的ID，用于标识需要操作的题库类型
     * @return 返回操作结果，成功则返回成功信息，失败则返回错误信息
     */
    @PutMapping("/enable/disable-question-banks")
    public Result enableDisableQuestions(@RequestParam("question_bank_id") int questionBankTypeId) {

        logger.info("收到启用/禁用题库的请求，题库类型ID: {}", questionBankTypeId);

        // 输入参数验证
        if (questionBankTypeId <= 0) {
            logger.warn("无效的题库类型ID: {}", questionBankTypeId);
            return Result.error("题库类型ID无效");
        }

        try {
            // 调用服务层进行启用/禁用操作
            logger.info("正在更新题库类型的启用状态，题库类型ID: {}", questionBankTypeId);
            ResultBoolean result = questionTypeService.updateQuestionTypeIsEnabled(questionBankTypeId);

            if (result != null && result.getBool()) {
                logger.info("成功更新题库状态，题库类型ID: {}, 操作结果: {}", questionBankTypeId, result.getValue());
                return Result.success(result.getValue());
            } else {
                logger.warn("更新题库状态失败，题库类型ID: {}", questionBankTypeId);
                return Result.error("操作失败");
            }

        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常
            logger.error("参数错误，题库类型ID: {}", questionBankTypeId, e);
            return Result.error("参数错误，请检查输入");
        } catch (Exception e) {
            // 捕获其他异常
            logger.error("服务器内部错误，题库类型ID: {}", questionBankTypeId, e);
            return Result.error("服务器错误");
        }
    }

    /**
     * 删除学生
     * <p>
     * 根据学生ID和班级ID删除学生信息。
     *
     * @param studentId 学生ID
     * @param classId 班级ID
     * @return 返回操作结果，成功则返回成功信息，失败则返回错误信息
     */
    @DeleteMapping("/remove-student")
    public Result removeStudent(
            @RequestParam(value = "studentId") @NotNull(message = "学生ID不能为空") String studentId,
            @RequestParam(value = "classId") long classId) {

        // 日志记录学生删除请求
        logger.info("接收到删除学生请求, 学生ID: {}, 班级ID: {}", studentId, classId);

        // 校验学生ID和班级ID的有效性
        if (studentId.trim().isEmpty()) {
            logger.warn("学生ID为空，无法执行删除操作");
            return Result.error("学生ID不能为空");
        }

        // 调用服务层删除学生
        try {
            ResultBoolean result = academicStaffService.deleteStudent(studentId, classId);
            // 根据操作结果返回响应
            if (result.getBool()) {
                logger.info("学生删除成功, 学生ID: {}", studentId);
                return Result.success(result.getValue());
            } else {
                logger.error("删除学生失败, 学生ID: {}", studentId);
                return Result.error("删除学生失败：" + result.getValue());
            }
        } catch (Exception e) {
            logger.error("删除学生过程中发生异常, 学生ID: {}, 错误信息: {}", studentId, e.getMessage());
            return Result.error("服务器内部错误，删除学生失败");
        }
    }

    /**
     * 删除班级
     * <p>
     * 本方法通过班级ID删除指定班级信息
     * 使用DeleteMapping注解限定HTTP请求方法为DELETE，表示删除操作
     *
     * @param classId 班级ID，用于标识要删除的班级
     * @return 返回删除操作的结果，成功则返回成功信息，失败则返回错误信息
     */
    @DeleteMapping("/delete-class")
    public Result deleteClass(@RequestParam("classId") long classId) {

        logger.info("收到删除班级的请求: classId={}", classId);

        // 参数校验
        if (classId <= 0) {
            logger.warn("删除班级请求参数无效: classId={}", classId);
            return Result.error("班级ID无效");
        }

        try {
            logger.info("正在调用 AcademicStaffService 删除班级...");
            ResultBoolean result = academicStaffService.deleteClass(classId);

            if (result != null && result.getBool()) {
                logger.info("成功删除班级: classId={}", classId);
                return Result.success(result.getValue());
            } else {
                logger.warn("删除班级失败: classId={}", classId);
                return Result.error("删除班级失败");
            }

        } catch (IllegalArgumentException e) {
            logger.error("删除班级时发生参数异常: classId={}", classId, e);
            return Result.error("请求参数错误");
        } catch (Exception e) {
            logger.error("服务器内部错误，无法删除班级: classId={}", classId, e);
            return Result.error("服务器内部错误");
        }
    }


    /**
     * 处理删除题库类型的请求
     * 该方法使用@PostMapping注解，表明它处理的是POST请求
     * 请求路径为"/delete_question_bank_type"
     *
     * @param questionBankTypeName 题库类型的名称，用于确认删除操作
     * @param questionBankTypeId   题库类型的ID，用于标识要删除的题库类型
     * @return 返回一个Result对象，包含删除操作的结果信息
     */
    @DeleteMapping("/delete-question-bank-type")
    public Result deleteQuestionBankType(
            @RequestParam("question_bank_name") String questionBankTypeName,
            @RequestParam("questionBankTypeId") int questionBankTypeId) {

        // 记录接收到的请求
        logger.info("收到删除题库类型的请求，名称: {}，ID: {}", questionBankTypeName, questionBankTypeId);

        // 1. 输入校验
        if (questionBankTypeName == null || questionBankTypeName.trim().isEmpty()) {
            logger.error("输入验证失败: 题库类型名称不能为空");
            return Result.error("题库类型名称不能为空");
        }

        if (questionBankTypeId <= 0) {
            logger.error("输入验证失败: 题库类型ID无效，必须为正整数");
            return Result.error("题库类型ID无效");
        }
        try {
            // 2. 调用服务层方法删除题库类型
            ResultBoolean result = questionTypeService.deleteQuestionType(questionBankTypeId);

            // 3. 根据结果返回响应
            if (result.getBool()) {
                logger.info("题库类型删除成功，名称: {}，ID: {}", questionBankTypeName, questionBankTypeId);
                return Result.success("题库类型删除成功: " + result.getValue());
            } else {
                logger.warn("题库类型删除失败，ID: {}，原因: {}", questionBankTypeId, result.getValue());
                return Result.error("题库类型删除失败: " + result.getValue());
            }
        } catch (Exception e) {
            // 4. 异常处理，避免接口因未处理异常导致服务中断
            logger.error("删除题库类型时发生异常，名称: {}，ID: {}", questionBankTypeName, questionBankTypeId, e);
            return Result.error("系统异常，请稍后重试");
        }
    }
}

