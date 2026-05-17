package org.clzql.spring_admin.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.aliyun.oss.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.clzql.spring_admin.dto.Answer;
import org.clzql.spring_admin.dto.Result;
import org.clzql.spring_admin.dto.ResultBoolean;
import org.clzql.spring_admin.service.StudentService;
import org.clzql.spring_admin.util.TimeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/*
@Slf4j：自动生成日志记录器，方便在类中记录日志。
@RestController：将类标记为一个REST控制器，所有方法的返回值都会直接写入HTTP响应体中。
 */
@Slf4j
@RestController
public class StudentController {
    @Autowired
    private StudentService studentService;

    private static final Logger logger = LoggerFactory.getLogger(StudentController.class);


    /**
     * 处理获取考试列表的GET请求
     *
     * @param userId 用户ID，用于识别请求的用户
     * @return 返回一个Result对象，包含获取考试列表的结果
     */
    @GetMapping("/get-exam-list")
    public Result getExamList(@RequestParam String userId) {
        try {
            // 参数校验：检查用户ID是否为空
            if (userId == null || userId.trim().isEmpty()) {
                return Result.error("用户ID不能为空");
            }

            // 日志记录收到的请求
            log.info("收到获取考试列表请求，用户ID: {}", userId);

            // 调用服务层获取考试列表
            ResultBoolean result = studentService.getExamList(userId);

            // 根据服务层返回值处理响应
            if (result.getBool()) {
                log.info("获取考试列表成功，用户ID: {}", userId);
                return Result.success(result.getValue());
            } else {
                log.warn("获取考试列表失败，用户ID: {}", userId);
                return Result.error("获取考试列表失败，请稍后再试");
            }
        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常
            log.error("参数非法，无法获取考试列表，用户ID: {}", userId, e);
            return Result.error("参数非法，请检查输入");
        } catch (ServiceException e) {
            // 捕获服务层自定义异常
            log.error("服务异常，获取考试列表失败，用户ID: {}", userId, e);
            return Result.error("获取考试列表失败，服务暂时不可用");
        } catch (Exception e) {
            // 捕获未知异常
            log.error("获取考试列表失败，未知错误，用户ID: {}", userId, e);
            return Result.error("获取考试列表失败，发生未知错误");
        }
    }


    /**
     * 获取学生已完成考试的详情
     *
     * @param userId 用户ID，用于标识请求的用户
     * @param examId 考试ID，用于指定需要获取详情的考试
     * @return 返回包含考试详情的Result对象，或错误信息
     */
    @GetMapping("/student/exam/completed-details")
    public Result getCompletedDetails(@RequestParam String userId, @RequestParam long examId) {
        try {
            // 参数校验：检查用户ID是否为空
            if (userId == null || userId.trim().isEmpty()) {
                log.warn("用户ID不能为空");
                return Result.error("用户ID不能为空");
            }

            // 参数校验：检查考试ID是否有效
            if (examId <= 0) {
                log.warn("无效的考试ID: {}", examId);
                return Result.error("无效的考试ID");
            }

            // 日志记录收到的请求
            log.info("收到获取已完成考试详情请求，用户ID: {}, 考试ID: {}", userId, examId);

            // 调用服务层获取考试详情
            ResultBoolean result = studentService.getCompletedDetails(userId, examId);

            // 处理服务层返回结果
            if (result.getBool()) {
                log.info("获取已完成考试详情成功，用户ID: {}, 考试ID: {}", userId, examId);
                return Result.success(result.getValue());
            } else {
                log.warn("获取已完成考试详情失败，用户ID: {}, 考试ID: {}", userId, examId);
                return Result.error("获取考试信息失败，请稍后再试");
            }
        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常
            log.error("参数非法，无法获取考试详情，用户ID: {}, 考试ID: {}", userId, examId, e);
            return Result.error("参数非法，请检查输入");
        } catch (ServiceException e) {
            // 捕获服务层自定义异常
            log.error("服务异常，无法获取考试详情，用户ID: {}, 考试ID: {}", userId, examId, e);
            return Result.error("获取考试信息失败，服务暂时不可用");
        } catch (Exception e) {
            // 捕获未知异常
            log.error("获取考试详情失败，未知错误，用户ID: {}, 考试ID: {}", userId, examId, e);
            return Result.error("获取考试详情失败，发生未知错误");
        }
    }

    /**
     * 获取学生未完成的考试详情接口
     * 此接口用于获取特定用户和考试的未完成考试详情
     *
     * @param userId 用户ID，用于标识请求的用户，不能为空或空字符串
     * @param examId 考试ID，用于标识请求的考试，必须为正整数
     * @return 返回一个Result对象，包含请求的结果信息和可能的考试详情
     */
    @GetMapping("/student/exam/incomplete-details")
    public Result getIncompleteDetails(@RequestParam String userId, @RequestParam long examId) {
        try {
            // 参数校验：检查用户ID是否为空
            if (userId == null || userId.trim().isEmpty()) {
                log.warn("用户ID不能为空");
                return Result.error("用户ID不能为空");
            }

            // 参数校验：检查考试ID是否有效
            if (examId <= 0) {
                log.warn("无效的考试ID: {}", examId);
                return Result.error("无效的考试ID");
            }

            // 日志记录收到的请求
            log.info("收到获取未完成考试详情请求，用户ID: {}, 考试ID: {}", userId, examId);

            // 调用服务层获取未完成考试详情
            ResultBoolean result = studentService.getIncompletedDetails(userId, examId);

            // 根据服务层返回结果处理响应
            if (result.getBool()) {
                log.info("获取未完成考试详情成功，用户ID: {}, 考试ID: {}", userId, examId);
                return Result.success(result.getValue());
            } else {
                log.warn("获取未完成考试详情失败，用户ID: {}, 考试ID: {}", userId, examId);
                return Result.error("获取考试信息失败，请稍后再试");
            }
        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常
            log.error("参数非法，无法获取考试详情，用户ID: {}, 考试ID: {}", userId, examId, e);
            return Result.error("参数非法，请检查输入");
        } catch (ServiceException e) {
            // 捕获服务层自定义异常
            log.error("服务异常，无法获取考试详情，用户ID: {}, 考试ID: {}", userId, examId, e);
            return Result.error("获取考试信息失败，服务暂时不可用");
        } catch (Exception e) {
            // 捕获未知异常
            log.error("获取考试详情失败，未知错误，用户ID: {}, 考试ID: {}", userId, examId, e);
            return Result.error("获取考试详情失败，发生未知错误");
        }
    }


    /**
     * 处理获取考试信息的请求
     *
     * @param examId 考试ID，用于标识特定的考试
     * @return 返回考试信息的结果，包括是否成功获取以及考试信息
     */
    @GetMapping("/get-exam-info")
    public Result getExamInfo(@RequestParam Integer examId) {
        try {
            System.out.println("examId = " + examId);
            // 参数校验：检查考试ID是否有效
            if (examId == null ||  examId <= 0) {
                log.warn("无效的考试ID: {}", examId);
                return Result.error("无效的考试ID");
            }

            // 日志记录收到的请求
            log.info("收到获取考试信息请求，考试ID: {}", examId);

            // 调用服务层获取考试信息
            ResultBoolean result = studentService.getExamInfo(examId);

            // 处理服务层返回结果
            if (result.getBool()) {
                log.info("获取考试信息成功，考试ID: {}", examId);
                return Result.success(result.getValue());
            } else {
                log.warn("获取考试信息失败，考试ID: {}", examId);
                return Result.error("获取考试信息失败，请稍后再试");
            }
        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常
            log.error("参数非法，无法获取考试信息，考试ID: {}", examId, e);
            return Result.error("参数非法，请检查输入");
        } catch (ServiceException e) {
            // 捕获服务层自定义异常
            log.error("服务异常，无法获取考试信息，考试ID: {}", examId, e);
            return Result.error("获取考试信息失败，服务暂时不可用");
        } catch (Exception e) {
            // 捕获未知异常
            log.error("获取考试信息失败，未知错误，考试ID: {}", examId, e);
            return Result.error("获取考试信息失败，发生未知错误");
        }
    }


    /**
     * 处理获取考试结果的请求
     *
     * @param userId 用户ID，用于标识请求的用户
     * @param examId 考试ID，用于指定需要获取结果的考试
     * @return 返回包含考试结果的Response实体
     */
    @GetMapping("/get-exam-result")
    public Result getExamResult(@RequestParam String userId, @RequestParam long examId) {
        try {
            // 参数校验：检查用户ID是否为空
            if (userId == null || userId.trim().isEmpty()) {
                log.warn("用户ID不能为空");
                return Result.error("用户ID不能为空");
            }

            // 参数校验：检查考试ID是否有效
            if (examId <= 0) {
                log.warn("无效的考试ID: {}", examId);
                return Result.error("无效的考试ID");
            }

            // 日志记录收到的请求
            log.info("收到获取考试结果请求，用户ID: {}, 考试ID: {}", userId, examId);

            // 调用服务层获取考试结果
            ResultBoolean result = studentService.getExamResult(userId, examId);

            // 根据服务层返回结果处理响应
            if (result.getBool()) {
                log.info("获取考试结果成功，用户ID: {}, 考试ID: {}", userId, examId);
                return Result.success(result.getValue());
            } else {
                log.warn("获取考试结果失败，用户ID: {}, 考试ID: {}", userId, examId);
                return Result.error("获取考试信息失败，请稍后再试");
            }
        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常
            log.error("参数非法，无法获取考试结果，用户ID: {}, 考试ID: {}", userId, examId, e);
            return Result.error("参数非法，请检查输入");
        } catch (ServiceException e) {
            // 捕获服务层自定义异常
            log.error("服务异常，无法获取考试结果，用户ID: {}, 考试ID: {}", userId, examId, e);
            return Result.error("获取考试信息失败，服务暂时不可用");
        } catch (Exception e) {
            // 捕获未知异常
            log.error("获取考试结果失败，未知错误，用户ID: {}, 考试ID: {}", userId, examId, e);
            return Result.error("获取考试结果失败，发生未知错误");
        }
    }

    /**
     * 处理获取题库信息的请求
     *
     * @param userId 用户ID，用于识别和验证请求的用户
     * @return 返回题库信息的结果对象
     */
    @GetMapping("/get-question-bank")
    public Result getQuestionBank(@RequestParam String userId) {
        // 验证用户ID是否合法
        if (userId == null || userId.trim().isEmpty()) {
            // 如果用户ID为空或仅包含空格，返回错误信息
            return Result.error("用户ID不能为空");
        }

        try {
            // 记录请求日志
            log.info("收到获取题库请求，用户ID: {}", userId);

            // 调用服务层获取题库信息
            ResultBoolean result = studentService.getQuestionBank(userId);

            // 检查获取结果是否成功
            if (result != null && result.getBool()) {
                // 如果获取成功，记录成功日志并返回数据
                log.info("成功获取题库，用户ID: {}", userId);
                return Result.success(result.getValue());
            }

            // 如果获取失败，记录失败日志并返回错误信息
            log.warn("获取题库失败，用户ID: {}", userId);
            return Result.error("获取题库失败");

        } catch (IllegalArgumentException e) {
            // 处理非法参数异常
            log.error("非法参数异常，用户ID: {}", userId, e);
            return Result.error("无效的输入参数");
        } catch (Exception e) {
            // 处理服务器内部异常
            log.error("服务器错误，用户ID: {}", userId, e);
            return Result.error("服务器错误");
        }
    }

    /**
     * 处理获取题库信息的请求
     *
     * @param userId 用户ID，用于识别请求的用户
     * @param questionTypeId 题目类型ID，用于指定所需题库的类型
     * @return 返回包含题库信息的Result对象，或在发生错误时返回错误信息
     */
    @GetMapping("/get-question-bank-info")
    public Result getQuestionBankInfo(@RequestParam String userId, @RequestParam int questionTypeId) {
        // 校验 userId 是否为空或者格式不合法
        if (userId == null || userId.trim().isEmpty()) {
            // 用户ID为空或非法，返回错误
            log.warn("获取题库信息请求失败：用户ID不能为空");
            return Result.error("用户ID不能为空");
        }

        // 校验 questionTypeId 是否合理，例如是否为有效的ID（根据实际业务需求调整判断规则）
        if (questionTypeId <= 0) {
            // 问题类型ID无效，返回错误
            log.warn("获取题库信息请求失败：无效的题目类型ID {}", questionTypeId);
            return Result.error("无效的题目类型ID");
        }

        try {
            // 记录获取题库信息的请求日志
            log.info("收到获取题库信息的请求，用户ID: {}, 题目类型ID: {}", userId, questionTypeId);

            // 调用服务层获取题库信息
            ResultBoolean result = studentService.getQuestionBankInfo(userId, questionTypeId);

            // 根据获取结果返回不同的响应
            if (result != null && result.getBool()) {
                // 成功获取题库信息，记录成功日志
                log.info("成功获取题库信息，用户ID: {}, 题目类型ID: {}", userId, questionTypeId);
                return Result.success(result.getValue());
            }

            // 获取失败，记录失败日志并返回错误信息
            log.warn("获取题库信息失败，用户ID: {}, 题目类型ID: {}", userId, questionTypeId);
            return Result.error("获取题库信息失败");

        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常，记录详细信息
            log.error("非法参数异常，用户ID: {}, 题目类型ID: {}", userId, questionTypeId, e);
            return Result.error("参数错误");
        } catch (Exception e) {
            // 捕获其他异常，记录详细信息
            log.error("服务器错误，用户ID: {}, 题目类型ID: {}", userId, questionTypeId, e);
            return Result.error("服务器错误");
        }
    }


    /**
     * 处理获取题目的请求
     *
     * @param userId 用户ID，用于识别请求的用户
     * @param questionTypeId 题目类型ID，用于指定题目类型
     * @param questionID 题目ID，用于指定具体题目
     * @return 返回包含题目信息或错误信息的Result对象
     */
    @GetMapping("/get-question")
    public Result getQuestion(@RequestParam String userId, @RequestParam int questionTypeId, @RequestParam int questionID) {
        // 校验输入参数的有效性
        if (userId == null || userId.trim().isEmpty()) {
            // 如果用户ID为空或者非法，返回错误
            logger.warn("获取题目信息请求失败：用户ID不能为空");
            return Result.error("用户ID不能为空");
        }

        if (questionTypeId <= 0) {
            // 如果题目类型ID无效，返回错误
            logger.warn("获取题目信息请求失败：无效的题目类型ID {}", questionTypeId);
            return Result.error("无效的题目类型ID");
        }

        if (questionID <= 0) {
            // 如果题目ID无效，返回错误
            logger.warn("获取题目信息请求失败：无效的题目ID {}", questionID);
            return Result.error("无效的题目ID");
        }

        try {
            // 记录获取题目信息的请求日志
            logger.info("收到获取题目信息请求，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionID);

            // 调用服务层获取题目信息
            ResultBoolean result = studentService.getQuestion(userId, questionTypeId, questionID);

            // 根据获取结果返回不同的响应
            if (result != null && result.getBool()) {
                // 成功获取题目信息，记录成功日志
                logger.info("成功获取题目信息，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionID);
                return Result.success(result.getValue());
            }

            // 获取失败，记录失败日志并返回错误信息
            logger.warn("获取题目信息失败，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionID);
            return Result.error("获取题目信息失败");

        } catch (IllegalArgumentException e) {
            // 捕获非法参数异常，记录详细信息
            logger.error("非法参数异常，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionID, e);
            return Result.error("参数错误");
        } catch (Exception e) {
            // 捕获其他异常，记录详细信息
            logger.error("服务器错误，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionID, e);
            return Result.error("服务器错误");
        }
    }


    /**
     * 处理更新训练记录的请求
     *
     * @param userId 用户ID，用于标识用户
     * @param questionTypeId 题目类型ID，用于标识题目的类型
     * @param questionId 题目ID，用于具体标识题目
     * @param diagonsisAnswer 诊断答案，用户提供的诊断信息
     * @param prescriptionAnswer 处方答案，用户提供的处方信息
     * @return 返回更新结果，成功或失败
     *
     * 此方法负责验证输入参数的有效性，记录请求信息，并调用服务层方法更新训练记录
     * 如果输入无效或服务层调用失败，将记录相应的错误信息并返回失败结果
     */
    @GetMapping("/update-training-record")
    public Result updateTrainingRecord(@RequestParam String userId,
                                       @RequestParam int questionTypeId,
                                       @RequestParam int questionId,
                                       @RequestParam String diagonsisAnswer,
                                       @RequestParam String prescriptionAnswer) {

        // 输入验证
        if (userId == null || userId.trim().isEmpty()) {
            logger.warn("更新训练记录请求失败：用户ID不能为空");
            return Result.error("用户ID不能为空");
        }

        if (questionTypeId <= 0) {
            logger.warn("更新训练记录请求失败：无效的题目类型ID {}", questionTypeId);
            return Result.error("无效的题目类型ID");
        }

        if (questionId <= 0) {
            logger.warn("更新训练记录请求失败：无效的题目ID {}", questionId);
            return Result.error("无效的题目ID");
        }

        // 记录请求日志
        logger.info("收到更新训练记录请求，用户ID: {}, 题目类型ID: {}, 题目ID: {}, 诊断答案: {}, 处方答案: {}",
                userId, questionTypeId, questionId, diagonsisAnswer, prescriptionAnswer);

        try {
            // 调用服务层更新训练记录
            ResultBoolean result = studentService.updateTrainingRecord(userId, questionTypeId, questionId, diagonsisAnswer, prescriptionAnswer);

            if (result != null && result.getBool()) {
                logger.info("成功更新训练记录，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionId);
                return Result.success();
            }

            // 记录失败日志并返回错误信息
            logger.warn("添加训练记录失败，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionId);
            return Result.error("添加训练记录失败");

        } catch (IllegalArgumentException e) {
            // 记录参数错误异常
            logger.error("非法参数异常，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionId, e);
            return Result.error("参数错误");
        } catch (Exception e) {
            // 记录其他异常
            logger.error("服务器错误，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionId, e);
            return Result.error("服务器错误");
        }
    }

    /**
     * 提交题库训练的答题情况
     *
     * @param userId 用户ID，用于标识用户
     * @param questionTypeId 题目类型ID，用于标识题目的类型
     * @param questionId 题目ID，用于具体标识题目
     * @param diagonsisAnswer 诊断答案，用户提供的诊断信息
     * @param prescriptionAnswer 处方答案，用户提供的处方信息
     * @return 返回更新结果，成功或失败
     *
     * 此方法负责验证输入参数的有效性，记录请求信息，并调用服务层方法更新训练记录
     * 如果输入无效或服务层调用失败，将记录相应的错误信息并返回失败结果
     */
    @GetMapping("/submit-training-record")
    public Result submitTrainingRecord(@RequestParam String userId,
                                       @RequestParam int questionTypeId,
                                       @RequestParam int questionId,
                                       @RequestParam String diagonsisAnswer,
                                       @RequestParam String prescriptionAnswer) {
        System.out.println(diagonsisAnswer);
        System.out.println(prescriptionAnswer);

        // 输入验证
        if (userId == null || userId.trim().isEmpty()) {
            logger.warn("提交训练记录请求失败：用户ID不能为空");
            return Result.error("用户ID不能为空");
        }

        if (questionTypeId <= 0) {
            logger.warn("提交训练记录请求失败：无效的题目类型ID {}", questionTypeId);
            return Result.error("无效的题目类型ID");
        }

        if (questionId <= 0) {
            logger.warn("提交训练记录请求失败：无效的题目ID {}", questionId);
            return Result.error("无效的题目ID");
        }

        // 记录请求日志
        logger.info("收到提交训练记录请求，用户ID: {}, 题目类型ID: {}, 题目ID: {}, 诊断答案: {}, 处方答案: {}",
                userId, questionTypeId, questionId, diagonsisAnswer, prescriptionAnswer);

        try {
            // 调用服务层更新训练记录
            ResultBoolean result = studentService.submitTrainingRecord(userId, questionTypeId, questionId, diagonsisAnswer, prescriptionAnswer);

            if (result != null && result.getBool()) {
                logger.info("成功提交训练记录，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionId);
                return Result.success(result.getValue());
            }

            // 记录失败日志并返回错误信息
            logger.warn("提交训练记录失败，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionId);
            return Result.error("添加训练记录失败");

        } catch (IllegalArgumentException e) {
            // 记录参数错误异常
            logger.error("非法参数异常，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionId, e);
            return Result.error("参数错误");
        } catch (Exception e) {
            // 记录其他异常
            logger.error("服务器错误，用户ID: {}, 题目类型ID: {}, 题目ID: {}", userId, questionTypeId, questionId, e);
            return Result.error("服务器错误");
        }
    }


    /**
     * 处理获取用户错题集的请求
     *
     * @param userId 用户ID，用于识别特定用户的错题集
     * @return 返回一个Result对象，包含获取错题集的结果信息
     */
    @PostMapping("/get-wrong-set")
    public Result getWrongSet(@RequestParam String userId) {

        // 输入验证
        if (userId == null || userId.trim().isEmpty()) {
            logger.warn("获取错题集请求失败：用户ID不能为空");
            return Result.error("用户ID不能为空");
        }

        // 记录请求日志
        logger.info("收到获取错题集的请求，用户ID: {}", userId);

        try {
            // 调用服务层获取错题集
            ResultBoolean result = studentService.getWrongSet(userId);

            if (result != null && result.getBool()) {
                logger.info("成功获取错题集，用户ID: {}", userId);
                return Result.success(result.getValue());
            }

            // 记录失败日志并返回错误信息
            logger.warn("获取错题集失败，用户ID: {}", userId);
            return Result.error("获取错题集失败");

        } catch (Exception e) {
            // 记录异常信息
            logger.error("服务器错误，用户ID: {}", userId, e);
            return Result.error("服务器错误");
        }
    }

    /**
     * 提交考试答案的接口
     *
     * @param userId 用户ID，用于标识哪个用户提交考试
     * @param examId 考试ID，用于标识是哪场考试
     * @param startExamTime 考试开始时间，用于记录用户开始考试的时间
     * @param endExamTime 考试结束时间，用于记录用户提交考试的时间
     * @param answers 用户对考试问题的答案列表，包含用户的答题详情
     * @return 返回提交结果，包括成功或错误信息
     */
    @PostMapping("/submit-exam")
    public Result submitExam(@RequestParam String userId,
                             @RequestParam Integer examId,
                             @RequestParam String startExamTime,
                             @RequestParam String endExamTime,
                             @RequestBody List<Answer> answers) {
        try {
            System.out.println(answers);
            System.out.println(userId);
            System.out.println(examId);
            System.out.println(startExamTime);
            System.out.println(endExamTime);


            String startExamTimeStr = TimeUtil.convertToMySQLFormat(startExamTime);
            String endExamTimeStr = TimeUtil.convertToMySQLFormat(endExamTime);

            System.out.println("Start Exam Time: " + startExamTimeStr);
            System.out.println("End Exam Time: " + endExamTimeStr);

            if (userId == null || userId.trim().isEmpty()) {
                logger.warn("提交试卷请求失败：用户ID不能为空");
                return Result.error("用户ID不能为空");
            }
            if (examId == null || examId <= 0) {
                logger.warn("提交试卷请求失败：试卷ID不能为空");
                return Result.error("试卷ID不能为空");
            }
            if (answers == null || answers.isEmpty()) {
                logger.warn("提交试卷请求失败：试卷答题列表不能为空");
                return Result.error("试卷答题列表不能为空");
            }
            System.out.println(answers);
            logger.info("收到提交试卷的请求，用户ID: {}, 试卷ID: {}", userId, examId);
            System.out.println(startExamTimeStr+"    "+endExamTimeStr);
            ResultBoolean result = studentService.submitExam(userId, examId, startExamTimeStr, endExamTimeStr, answers);

            if (result != null && result.getBool()) {
                logger.info("成功提交试卷，用户ID: {}, 试卷ID: {}", userId, examId);
                return Result.success();
            }
            return Result.error("提交试卷失败");
        } catch (Exception e){
            logger.error("服务器错误，提交试卷失败", e);
            return Result.error("服务器错误");
        }
    }

    //统计分析
        @GetMapping("/get-comment")
    public Result getComment(@RequestParam String userId,@RequestParam long examId){
        if(!StringUtils.hasText(userId) || examId<=0){
            return Result.error("参数错误");
        }
        System.out.println(userId+"   "+examId);

        try {
            ResultBoolean resultBoolean = studentService.getComment(userId, examId);
            if (resultBoolean.getBool()) {
                return Result.success(resultBoolean.getValue());
            } else {
                return Result.error("获取失败");
            }
        } catch (Exception e){
            return Result.error("服务器错误");
        }
    }

    //删除对话栏
    @DeleteMapping("/dialogues/delete")
    public Result deleteDialogues(@RequestParam String userId,@RequestParam Integer userType, @RequestParam Integer dialogueId){
        if(!StringUtils.hasText(userId) || userType==null || dialogueId==null){
            return Result.error("参数错误");
        }
        ResultBoolean resultBoolean = studentService.deleteDialogues(userId, userType, dialogueId);
        if(resultBoolean.getBool()){
            return Result.success();
        }else{
            return Result.error("删除失败");
        }
    }

    //界面内修改密码
    @PutMapping("/change-password")
    public Result changePassword(String userId,Integer userType, String oldPassword, String newPassword) {
        if (!StringUtils.hasText(userId) || !StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            return Result.error("参数错误");
        }
        System.out.println(userId+"   "+userType+"   "+oldPassword+"   "+newPassword);
        ResultBoolean resultBoolean = studentService.changePassword(userId,userType, oldPassword, newPassword);
        return resultBoolean.getBool() ? Result.success() : Result.error("修改失败");
    }

    /**
     * 格式化日期时间
     * 此方法将给定的时间对象格式化为人类可读的字符串格式
     * 如果输入的时间对象类型不是LocalDateTime，则抛出异常
     *
     * @param timeObj 时间对象，可以是LocalDateTime类型
     * @return 格式化后的日期时间字符串，如果输入为空或类型不匹配，则返回默认的字符串
     */
    public String formatDateTime(Object timeObj) {
        if (timeObj == null) {
            return "无时间数据";
        }

        try {
            if (timeObj instanceof LocalDateTime) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                return ((LocalDateTime) timeObj).format(formatter);
            } else {
                throw new IllegalArgumentException("Unexpected type for time: " + timeObj.getClass());
            }
        } catch (Exception e) {
            System.err.println("Failed to format time: " + e.getMessage());
            return "格式化失败";
        }
    }
}
