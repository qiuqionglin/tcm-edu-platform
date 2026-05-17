package org.clzql.spring_admin.service.impl;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhipu.oapi.service.v4.model.Choice;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.clzql.spring_admin.exception.DatabaseConnectionException;
import org.clzql.spring_admin.dto.*;
import org.clzql.spring_admin.entity.*;
import org.clzql.spring_admin.mapper.StudentMapper;
import org.clzql.spring_admin.service.StudentService;
import org.clzql.spring_admin.util.JsonStringParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import static org.clzql.spring_admin.util.ZhiPuApiUtil.*;

@Slf4j
@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);
    @Autowired
    private StudentMapper studentMapper;


    @Override
    @Transactional
    public ResultBoolean getComment(String userId, long examId) {
        // 获取评论数据
        Map<String, Object> comment = studentMapper.findComment(userId, examId);
        if (comment == null) {
            // 如果没有找到评论数据，获取其他数据
            List<Map<String, Object>> messageData = studentMapper.getComment(userId, examId);
            System.out.println("messageData: " + messageData);
            Map<String, Object> messageData2 = studentMapper.getTwoScore(userId, examId);
            Map<Integer, Map<Integer, QuestionScore>> scoreMap = new ConcurrentHashMap<>();

            // 创建自定义线程池
            ExecutorService executorService = Executors.newFixedThreadPool(100);

            // 用于返回最终结果
            ResultBoolean result = new ResultBoolean();  // 初始化 ResultBoolean 对象

            try {
                List<CompletableFuture<Void>> futures = new ArrayList<>();

                // 异步执行 API 请求
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        // 构建请求数据
                        List<ChatCommentMessage> examMessages = buildStudentMessagesForBatch(messageData);
                        // 调用 API 获取结果
                        List<Choice> apiResponse = ZhiPuApiComment(examMessages);

                        // 用于存储所有反馈数据
                        List<StudentFeedback> feedbackList = new ArrayList<>();

                        for (Choice choice : apiResponse) {
                            // 创建 ObjectMapper 实例用于解析 JSON
                            ObjectMapper objectMapper = new ObjectMapper();
                            try {
                                // 解析 JSON 字符串
                                String content = (String) choice.getMessage().getContent();
                                StudentFeedback feedback = objectMapper.readValue(content, StudentFeedback.class);
                                String comments = feedback.getComment().replace("\\n", "\n");
                                feedback.setComment(comments);
                                feedbackList.add(feedback);

                            } catch (IOException e) {
                                e.printStackTrace();  // 捕获 JSON 解析异常
                            }
                        }

                        // 任务完成后，更新 ResultBoolean
                        synchronized (result) {  // 确保线程安全
                            // 获取数据并进行类型转换
                            BigDecimal studentTotalScore = (BigDecimal) messageData2.get("studentTotalScore");
                            BigDecimal rightTotalScore = (BigDecimal) messageData2.get("rightTotalScore");

                            // 将 BigDecimal 转换为 Integer
                            int studentTotalScoreInt = studentTotalScore.intValue();
                            int rightTotalScoreInt = rightTotalScore.intValue();

                            // 插入评论和掌握情况
                            studentMapper.insertComment(userId, examId, feedbackList.get(0).getComment(), studentTotalScoreInt, rightTotalScoreInt);
                            studentMapper.insertMasteryOfQuestionBank(userId, examId, feedbackList.get(0).getMasteryOfQuestionBank());
                            result.setBool(true);
                            Map<String, Object> resultMap = new HashMap<>();
                            resultMap.put("feedback", feedbackList.getFirst());
                            resultMap.put("score", messageData2);
                            System.out.println("feedbackList: " + feedbackList.getFirst());
                            System.out.println("rightTotalScoreInt: " + messageData2);
                            System.out.println("resultMap: " + resultMap);
                            result.setValue(resultMap);  // 将分数附加到返回结果
                        }

                    } catch (Exception e) {
                        // 捕获调用 API 时的异常
                        log.error("调用模型API失败，batch: {}", messageData, e);
                    }
                }, executorService);

                futures.add(future);

                // 等待所有异步任务完成
                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            } finally {
                // 确保线程池在任务完成后被关闭
                executorService.shutdown();
            }

            // 返回最终结果
            return result;
        } else {
            // 如果找到了评论数据，直接返回结果
            Map<String, Object> resultMap = new HashMap<>();

            // 获取掌握情况列表
            List<Map<String, Object>> masteryOfQuestionBankList = studentMapper.getMasteryOfQuestionBank(userId, examId);
            Map<String, Object> message = new HashMap<>();
            message.put("comment", comment.get("comment"));
            message.put("masteryOfQuestionBank", masteryOfQuestionBankList);
            Map<String, Object> score = new HashMap<>();
            score.put("studentTotalScore", comment.get("studentTotalScore"));
            score.put("rightTotalScore", comment.get("rightTotalScore"));
            resultMap.put("feedback", message);
            resultMap.put("score", score);

            return new ResultBoolean(true, resultMap);
        }
    }



    /**
     * 获取用户的考试列表
     *
     * @param userId 用户ID，用于查询对应的考试列表
     * @return ResultBoolean 对象，包含考试列表和执行结果的状态
     */
    @Override
    @Transactional
    public ResultBoolean getExamList(String userId) {
        List<Map<String, Object>> examList;
        try {
            // 获取考试列表
            examList = studentMapper.getExamList(userId);
            // 当前时间
            LocalDateTime now = LocalDateTime.now();
            // 处理每一项考试的时间状态
            for (Map<String, Object> exam : examList) {
                try {
                    // 获取考试的开始和结束时间
                    LocalDateTime examTimeBeginLocal = (LocalDateTime) exam.get("startTime");
                    LocalDateTime examTimeEndLocal = (LocalDateTime) exam.get("endTime");
                    int isExam = (int) exam.get("isExam");

                    if (examTimeBeginLocal == null || examTimeEndLocal == null) {
                        throw new IllegalArgumentException("考试时间缺失");
                    }

                    // 判断考试状态
                    String status = determineExamStatus(now, examTimeBeginLocal, examTimeEndLocal,isExam);
                    exam.put("status", status);

                    // 格式化考试时间为字符串
                    formatExamTimes(exam, examTimeBeginLocal, examTimeEndLocal);
                } catch (Exception e) {
                    // 记录异常并抛出
                    System.err.println("处理考试时出错: " + e.getMessage());
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();  // 手动标记回滚
                    throw new RuntimeException("处理考试时间失败", e);
                }
            }

        } catch (Exception e) {
            // 如果获取考试列表失败，则进行事务回滚
            System.err.println("获取考试列表失败: " + e.getMessage());
            return new ResultBoolean(false, "获取考试列表失败");
        }

        return new ResultBoolean(true, examList);
    }


    /*
    获取已完成考试的部分信息
     */
    @Override // 事务回滚配置
    public ResultBoolean getCompletedDetails(String userId, long examId) {
        Map<String, Object> examDetails;

        try {
            // 获取考试详情
            examDetails = studentMapper.getCompletedDetails(userId, examId);
            if (examDetails == null || examDetails.isEmpty()) {
                // 如果没有找到考试信息，返回失败
                System.err.println("No exam details found for userId: " + userId + " and examId: " + examId);
                return new ResultBoolean(false, "没有找到考试详情");
            }

            // 安全地获取 isExam 的值
            int isExam = getIsExamStatus(examDetails);
            LocalDateTime now = LocalDateTime.now();
            // 如果没有参加考试，返回未参加信息
            if (isExam == 0  && now.isAfter((LocalDateTime)examDetails.get("endTime"))) {
                examDetails.put("receivedTime", "未参加考试");
                examDetails.put("submittedTime", "未提交答案");
                examDetails.put("examDuration", "0");
                examDetails.put("score", "0");
                return new ResultBoolean(true, examDetails);
            }

            // 处理已经参加的考试
            Long score = getScore(userId, examId);
            examDetails.put("score", score);

            // 计算考试持续时间
            Duration duration = Duration.between((LocalDateTime) examDetails.get("receivedTime"),(LocalDateTime)examDetails.get("submittedTime"));
            examDetails.put("examDuration", duration.toMinutes());
            System.out.println("答题时间"+duration.toMinutes());
            String submittedTimeStr = formatDateTime(examDetails.get("submittedTime"));
            String receivedTimeStr = formatDateTime(examDetails.get("receivedTime"));

            examDetails.put("submittedTime", submittedTimeStr);
            examDetails.put("receivedTime", receivedTimeStr);

            // 移除不需要的信息
            examDetails.remove("isExam");

            return new ResultBoolean(true, examDetails);

        } catch (DatabaseConnectionException e){
            logger.error("数据库连接异常", e);
            return new ResultBoolean(false, "数据库连接错误");
        }
        catch (Exception e) {
            // 捕获异常并返回失败结果
            System.err.println("Failed to get completed exam details for userId: " + userId + " and examId: " + examId);
            return new ResultBoolean(false, "获取考试详情失败");
        }
    }

    /**
     * 获取考试状态（是否参加了考试）
     * @param examDetails 考试详情
     * @return 返回考试状态
     */
    public int getIsExamStatus(Map<String, Object> examDetails) {
        Object isExamObj = examDetails.get("isExam");
        int isExam = 0;

        try {
            if (isExamObj instanceof Integer) {
                isExam = (Integer) isExamObj;
            } else if (isExamObj instanceof Long) {
                isExam = ((Long) isExamObj).intValue();
            } else {
                throw new IllegalArgumentException("Unexpected type for isExam: " + isExamObj.getClass());
            }
        } catch (Exception e) {
            System.err.println("Failed to get isExam value from exam details: " + e.getMessage());
            throw new IllegalArgumentException("Failed to process isExam value", e);
        }

        return isExam;
    }


    /*
    获取未完成考试的部分信息
     */
    @Override
    public ResultBoolean getIncompletedDetails(String userId, long examId) {
        try {
            Map<String, Object> examList = studentMapper.getIncompletedDetails(userId, examId);

            if (examList == null) {
                log.warn("未找到考试信息");
                return new ResultBoolean(false, null);
            }

            Object submittedTimeObj = examList.get("startTime");
            Object receivedTimeObj = examList.get("endTime");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            if (submittedTimeObj instanceof LocalDateTime) {
                LocalDateTime submittedTime = (LocalDateTime) submittedTimeObj;
                String submittedTimeStr = submittedTime.format(formatter);
                examList.put("startTime", submittedTimeStr);
            } else {
                examList.put("startTime", "未知时间");
            }
            if (receivedTimeObj instanceof LocalDateTime) {
                LocalDateTime receivedTime = (LocalDateTime) receivedTimeObj;
                String receivedTimeStr = receivedTime.format(formatter);
                examList.put("endTime", receivedTimeStr);

                if (submittedTimeObj instanceof LocalDateTime) {
                    Duration duration = Duration.between((LocalDateTime) submittedTimeObj, receivedTime);
                    examList.put("examDuration", duration.toMinutes());
                }
            } else {
                examList.put("endTime", "未知时间");
                examList.put("examDuration", "未知时长");
            }
            return new ResultBoolean(true, examList);

        } catch (ClassCastException e) {
            log.error("数据类型转换错误，请检查数据库字段类型", e);
            e.printStackTrace();
            return new ResultBoolean(false, "数据格式错误，请检查数据库字段类型");
        } catch (Exception e) {
            log.error("获取未完成考试信息失败: {}", e.getMessage(), e);
            e.printStackTrace();
            return new ResultBoolean(false, "获取未完成考试信息失败: " + e.getMessage());
        }
    }

    /*
    获取考试题目
     */
    /**
     * 获取考试信息，包括考试名称、试卷ID、总分以及相关题目信息。
     * @param examId 考试ID
     * @return 返回考试详情和处理结果
     */
    @Override // 事务回滚配置
    public ResultBoolean getExamInfo(long examId) {
        Map<String, Object> examInfo = new HashMap<>();

        try {
            // 获取考试名称
            String examName = getExamName(examId);
            if (examName == null) {
                return new ResultBoolean(false, "未找到考试名称");
            }

            // 获取试卷ID
            Long paperId = getpaperId(examId);
            if (paperId == null) {
                return new ResultBoolean(false, "未找到试卷ID");
            }

            // 获取总分
            Long totalScore = getTotalScore(paperId);
            if (totalScore == null) {
                return new ResultBoolean(false, "未找到总分信息");
            }

            // 获取试题信息
            List<Map<String, Object>> questions = getExamQuestions(paperId);
            if (questions == null || questions.isEmpty()) {
                return new ResultBoolean(false, "未找到试题信息");
            }
            System.out.println("questions: " + questions.size());

            // 封装考试信息
            examInfo.put("examName", examName);
            examInfo.put("questions", questions);
            examInfo.put("totalScore", totalScore);
            return new ResultBoolean(true, examInfo);

        } catch (Exception e) {
            // 记录日志并返回错误信息
            log.error("获取考试信息失败，examId: {}: {}", examId, e.getMessage(), e);
            return new ResultBoolean(false, "获取考试信息失败");
        }
    }

    /**
     * 获取考试名称
     * @param examId 考试ID
     * @return 考试名称
     */
    public String getExamName(long examId) {
        try {
            String examName = studentMapper.getExamName(examId);
            if (examName == null) {
                log.warn("未找到考试名称，examId: {}", examId);
            }
            return examName;
        } catch (Exception e) {
            log.error("获取考试名称失败，examId: {}: {}", examId, e.getMessage(), e);
            throw new RuntimeException("获取考试名称失败", e);
        }
    }

    /**
     * 获取试卷ID
     * @param examId 考试ID
     * @return 试卷ID
     */
    public Long getpaperId(long examId) {
        try {
            Long paperId = studentMapper.getPaperId(examId);
            if (paperId == null) {
                log.warn("未找到试卷ID，examId: {}", examId);
            }
            return paperId;
        } catch (Exception e) {
            log.error("获取试卷ID失败，examId: {}: {}", examId, e.getMessage(), e);
            throw new RuntimeException("获取试卷ID失败", e);
        }
    }

    /**
     * 获取总分
     * @param paperId 试卷ID
     * @return 总分
     */
    public Long getTotalScore(Long paperId) {
        try {
            Long totalScore = studentMapper.getTotalScore(paperId);
            if (totalScore == null) {
                log.warn("未找到总分信息，paperId: {}", paperId);
            }
            return totalScore;
        } catch (Exception e) {
            log.error("获取总分信息失败，paperId: {}: {}", paperId, e.getMessage(), e);
            throw new RuntimeException("获取总分信息失败", e);
        }
    }

    /**
     * 获取试题信息
     * @param paperId 试卷ID
     * @return 试题信息
     */
    public List<Map<String, Object>> getExamQuestions(Long paperId) {
        try {
            List<Map<String, Object>> questions = studentMapper.getExamInfo(paperId);
            if (questions == null || questions.isEmpty()) {
                log.warn("未找到试题信息，paperId: {}", paperId);
            }
            return questions;
        } catch (Exception e) {
            log.error("获取试题信息失败，paperId: {}: {}", paperId, e.getMessage(), e);
            throw new RuntimeException("获取试题信息失败", e);
        }
    }




    /**
     * 获取考试结果
     * @param userId 学生ID
     * @param examId 考试ID
     * @return 返回考试结果
     */
    @Override
    public ResultBoolean getExamResult(String userId, long examId) {
        // 参数校验
        if (userId == null || userId.isEmpty()) {
            logger.error("获取考试结果失败，userId不能为空");
            return new ResultBoolean(false, "userId不能为空");
        }

        if (examId <= 0) {
            logger.error("获取考试结果失败，examId无效");
            return new ResultBoolean(false, "examId无效");
        }

        try {
            // 获取考试结果列表
            List<Map<String, Object>> list = studentMapper.getExamResult(userId, examId);
            if (list == null || list.isEmpty()) {
                logger.warn("考试结果为空，examId: {}, userId: {}", examId, userId);
                return new ResultBoolean(false, "未找到考试结果");
            }

            // 获取总分
            long totalScore = studentMapper.getExamScore(examId, userId);
            if (totalScore < 0) {
                logger.warn("未找到有效的总分，examId: {}, userId: {}", examId, userId);
                totalScore = 0;
            }

            // 获取考试名称
            String examName = studentMapper.getExamName(examId);
            if (examName == null || examName.isEmpty()) {
                logger.warn("未找到有效的考试名称，examId: {}", examId);
                examName = "未知考试";
            }

            // 构建返回结果
            Map<String, Object> ans = new HashMap<>();
            ans.put("examName", examName);
            ans.put("totalScore", totalScore);
            ans.put("resultList", list);

            logger.info("获取考试结果成功，examId: {}, userId: {}", examId, userId);
            return new ResultBoolean(true, ans);

        } catch (Exception e) {
            // 捕获所有异常并记录日志
            logger.error("获取考试结果失败，examId: {}, userId: {}", examId, userId, e);
            return new ResultBoolean(false, "获取考试结果失败：" + e.getMessage());
        }
    }

    /**
     * 获取题库信息，以及完成的题目数量
     * @param userId 学生ID
     * @return 包含题库信息和完成题目数量的返回结果
     */
    @Override
    public ResultBoolean getQuestionBank(String userId) {
        // 参数校验
        if (userId == null || userId.isEmpty()) {
            logger.error("获取题库信息失败，userId不能为空");
            return new ResultBoolean(false, "userId不能为空");
        }

        try {
            // 获取题库列表
            List<QuestionTypes> questionTypesList = studentMapper.getQuestionBank();
            if (questionTypesList == null || questionTypesList.isEmpty()) {
                logger.warn("未找到题库信息，userId: {}", userId);
                return new ResultBoolean(false, "未找到题库信息");
            }

            // 获取所有题型ID
            List<Long> questionTypeIds = questionTypesList.stream()
                    .map(QuestionTypes::getQuestionTypeId)
                    .collect(Collectors.toList());

            // 批量获取每个题型的完成情况
            List<Map<String, Object>> finishCounts = studentMapper.getQuestionFinishCounts(userId, questionTypeIds);
            Map<Long, Integer> finishCountMap = finishCounts.stream()
                    .collect(Collectors.toMap(
                            map -> ((Number) map.get("question_type_id")).longValue(),
                            map -> ((Number) map.get("finished_count")).intValue()
                    ));

            // 存放返回的题库信息
            List<ReturnQuestionType> listResult = new ArrayList<>();

            // 遍历题库列表，封装题库信息和未完成题目ID
            for (QuestionTypes questionTypes : questionTypesList) {
                long questionTypeId = questionTypes.getQuestionTypeId();
                int finishedCount = finishCountMap.getOrDefault(questionTypeId, 0);

                // 设置题型的完成情况
                questionTypes.setQuestionCount(finishedCount);

                // 获取未完成的题目ID
                List<Integer> questionIds = studentMapper.getQuestionIdNotFinished(userId, questionTypeId);

                // 将题库信息和未完成题目ID封装到 ReturnQuestionType 对象中
                ReturnQuestionType returnQuestionType = new ReturnQuestionType();
                returnQuestionType.setMessage(new HashMap<String, Object>() {{
                    put("questionTypeId", questionTypes.getQuestionTypeId());
                    put("questionTypeName", questionTypes.getQuestionTypeName());
                    put("questionCount", questionTypes.getQuestionCount());
                    put("isEnabled", questionTypes.getIsEnabled());
                }});
                returnQuestionType.setData(questionIds);
                listResult.add(returnQuestionType);
            }

            // 返回包含题库信息的结果
            logger.info("获取题库信息成功，userId: {}", userId);
            return new ResultBoolean(true, listResult);

        } catch (Exception e) {
            // 捕获并记录异常
            logger.error("获取题库信息失败，userId: {}", userId, e);
            return new ResultBoolean(false, "获取题库信息失败：" + e.getMessage());
        }
    }
    /**
     * 获取题库信息，并返回未完成题目的相关信息
     * @param userId 学生ID
     * @param questionTypeId 题型ID
     * @return 返回未完成题目的相关信息
     */
    @Transactional
    public ResultBoolean getQuestionBankInfo(String userId, int questionTypeId) {
        // 参数校验
        if (userId == null || userId.isEmpty()) {
            log.error("获取题库信息失败，userId不能为空");
            return new ResultBoolean(false, "userId不能为空");
        }
        if (questionTypeId <= 0) {
            log.error("获取题库信息失败，questionTypeId必须为正整数");
            return new ResultBoolean(false, "questionTypeId必须为正整数");
        }

        try {
            // 获取启动题目的题目ID
            List<Integer> questionIds = studentMapper.getQuestionId(questionTypeId);
            if (questionIds == null || questionIds.isEmpty()) {
                log.info("未找到该类型的题目，userId: {}, questionTypeId: {}", userId, questionTypeId);
                return new ResultBoolean(true, new ArrayList<>());
            }

            // 批量获取启用完成题目的信息
            List<Map<String, Object>> list = studentMapper.getBatchQuestionBankInfo(userId,questionTypeId, questionIds);
            // 返回成功结果，包含未完成题目信息
            log.info("获取题库信息成功，userId: {}, questionTypeId: {}", userId, questionTypeId);
            return new ResultBoolean(true, list);

        } catch (Exception e) {
            // 捕获并记录异常
            log.error("获取题库信息失败，userId: {}, questionTypeId: {}", userId, questionTypeId, e);
            return new ResultBoolean(false, "获取题库信息失败：" + e.getMessage());
        }
    }


    /**
     * 获取题目信息
     * 根据用户ID、题型ID和题目ID获取题目信息，并记录训练状态。
     *
     * @param userId          学生ID
     * @param questionTypeId  题型ID
     * @param questionId      题目ID
     * @return ResultBoolean  包含操作结果标志和题目信息或错误信息
     */
    public ResultBoolean getQuestion(String userId, int questionTypeId, int questionId) {
        // 参数校验
        if (!validateParameters(userId, questionTypeId, questionId)) {
            return new ResultBoolean(false, "参数校验失败");
        }

        try {
            // 获取题目信息
            QuestionBank question = studentMapper.getQuestion(questionTypeId, questionId);
            if (question == null) {
                logger.warn("未找到题目信息，userId: {}, questionTypeId: {}, questionId: {}",
                        userId, questionTypeId, questionId);
                return new ResultBoolean(false, "未找到题目信息");
            }

            // 构建学生训练状态
            StudentTrainingStatus trainingStatus = buildTrainingStatus(userId, question);

            // 添加训练记录
            boolean recordAdded = addTrainingRecord(trainingStatus);
            if (!recordAdded) {
                logger.error("添加训练记录失败，userId: {}, questionTypeId: {}, questionId: {}",
                        userId, questionTypeId, questionId);
                return new ResultBoolean(false, "添加训练记录失败");
            }

            // 返回成功结果
            logger.info("获取题目信息成功，userId: {}, questionTypeId: {}, questionId: {}",
                    userId, questionTypeId, questionId);
            return new ResultBoolean(true, question);

        } catch (Exception e) {
            // 捕获异常并记录日志
            logger.error("获取题目信息失败，userId: {}, questionTypeId: {}, questionId: {}, 异常信息: {}",
                    userId, questionTypeId, questionId, e.getMessage(), e);
            return new ResultBoolean(false, "获取题目信息失败：" + e.getMessage());
        }
    }

    /**
     * 验证输入参数是否合法
     *
     * @param userId         学生ID
     * @param questionTypeId 题型ID
     * @param questionId     题目ID
     * @return boolean 是否通过验证
     */
    public boolean validateParameters(String userId, int questionTypeId, int questionId) {
        if (userId == null || userId.isEmpty()) {
            logger.error("参数校验失败：userId不能为空");
            return false;
        }
        if (questionTypeId <= 0) {
            logger.error("参数校验失败：questionTypeId必须为正整数");
            return false;
        }
        if (questionId <= 0) {
            logger.error("参数校验失败：questionId必须为正整数");
            return false;
        }
        return true;
    }

    /**
     * 构建学生训练状态对象
     *
     * @param userId   学生ID
     * @param question 题目对象
     * @return StudentTrainingStatus 构建好的学生训练状态对象
     */
    public StudentTrainingStatus buildTrainingStatus(String userId, QuestionBank question) {
        StudentTrainingStatus trainingStatus = new StudentTrainingStatus();
        trainingStatus.setStudentId(userId);
        trainingStatus.setQuestionTypeId(question.getId().getQuestionTypeId());
        trainingStatus.setQuestionId(question.getId().getQuestionId());
        trainingStatus.setDiagnosisAnswer(question.getDiagnosisAnswer());
        trainingStatus.setPrescriptionAnswer(question.getPrescriptionAnswer());
        return trainingStatus;
    }

    /**
     * 添加学生训练记录
     *
     * @param trainingStatus 学生训练状态对象
     * @return boolean 是否添加成功
     */
    public boolean addTrainingRecord(StudentTrainingStatus trainingStatus) {
        try {
            studentMapper.addTrainingRecord(
                    trainingStatus.getStudentId(),
                    trainingStatus.getQuestionTypeId(),
                    trainingStatus.getQuestionId(),
                    trainingStatus.getDiagnosisAnswer(),
                    trainingStatus.getPrescriptionAnswer(),
                    0, // 默认参数值
                    0, // 默认参数值
                    0  // 默认参数值
            );
            return true;
        } catch (Exception e) {
            logger.error("添加训练记录时发生异常，trainingStatus: {}, 异常信息: {}", trainingStatus, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 提交学生训练详情
     * @param userId 用户ID
     * @param questionTypeId 题目类型ID
     * @param questionId 题目ID
     * @param diagnosisAnswer 诊断答案
     * @param prescriptionAnswer 处方答案
     * @return 返回是否成功
     */
    @Override
    public ResultBoolean submitTrainingRecord(String userId, int questionTypeId, int questionId,
                                              String diagnosisAnswer, String prescriptionAnswer) {
        // 参数校验
        if (!validateParameters(userId, questionTypeId, questionId, "nia", "mi")) {
            return new ResultBoolean(false, "参数校验失败");
        }

        try {

            Map<String, Object> batches = studentMapper.getQuestionNew(questionTypeId, questionId);
            batches.put("studentDiagnosisAnswer", diagnosisAnswer);
            batches.put("studentPrescriptionAnswer", prescriptionAnswer);

            List<Map<String, Object>> batch = new ArrayList<>();
            batch.add(batches);
            List<ChatExamMessage> examMessages = buildMessagesForBatch(batch);
            List<com.zhipu.oapi.service.v4.model.Choice> apiResponse = ZhiPuApiExam(examMessages);
            // 解析返回数据并填充 scoreMap
            // 计算诊断和处方分值
            int diagnosisScore = 0;
            int prescriptionScore = 0;
            for(Choice choice : apiResponse) {
                for (Map<String, String> map : JsonStringParser.changeJson(String.valueOf(choice.getMessage().getContent()))) {
                     diagnosisScore = Integer.parseInt(map.get("studentDiagnosisScore"));
                     prescriptionScore = Integer.parseInt(map.get("studentPrescriptionScore"));
                }
            }
            // 提交训练记录
            int flag = studentMapper.isSubmitted(userId, questionId, questionTypeId);
            System.out.println("zhhes " + flag);
            int updateCount = 0;
            if(flag==0) {
                updateCount = studentMapper.submitTrainingRecord(userId, questionTypeId, questionId, diagnosisAnswer, prescriptionAnswer, diagnosisScore, prescriptionScore);
            }else{
                updateCount = studentMapper.updateTrainingRecord(userId, questionTypeId, questionId, diagnosisAnswer, prescriptionAnswer, diagnosisScore, prescriptionScore);
            }
            if (updateCount == 0) {
                logger.warn("未提交任何训练记录，userId: {}, questionTypeId: {}, questionId: {}",
                        userId, questionTypeId, questionId);
                return new ResultBoolean(false, "未更新任何记录，请检查输入是否正确");
            }
            Map<String, Object> result = new HashMap<>();
            result.put("studentDiagnosisScore", diagnosisScore);
            result.put("studentPrescriptionScore", prescriptionScore);
            System.out.println(result);
            logger.info("提交训练记录成功，userId: {}, questionTypeId: {}, questionId: {}",
                    userId, questionTypeId, questionId);
            return new ResultBoolean(true, result);

        } catch (Exception ex) {
            // 捕获异常并记录日志
            logger.error("提交训练记录失败，userId: {}, questionTypeId: {}, questionId: {}, 异常信息: {}",
                    userId, questionTypeId, questionId, ex.getMessage(), ex);
            return new ResultBoolean(false, "提交失败：" + ex.getMessage());
        }
    }


    /**
     * 更新学生训练记录，提交至错题集
     * 根据学生ID、题型ID、题目ID以及诊断答案和处方答案更新训练记录。
     *
     * @param userId            学生ID
     * @param questionTypeId    题型ID
     * @param questionId        题目ID
     * @param diagnosisAnswer   诊断答案
     * @param prescriptionAnswer 处方答案
     * @return ResultBoolean    返回操作结果
     */
    public ResultBoolean updateTrainingRecord(String userId, int questionTypeId, int questionId,
                                              String diagnosisAnswer, String prescriptionAnswer) {
        // 参数校验
        if (!validateParameters(userId, questionTypeId, questionId, diagnosisAnswer, prescriptionAnswer)) {
            return new ResultBoolean(false, "参数校验失败");
        }

        try {
            // 更新训练记录
            int updateCount = studentMapper.updateTrainingRecordWithStudentId(userId, questionTypeId, questionId);

            if (updateCount == 0) {
                logger.warn("未更新任何训练记录，userId: {}, questionTypeId: {}, questionId: {}",
                        userId, questionTypeId, questionId);
                return new ResultBoolean(false, "未更新任何记录，请检查输入是否正确");
            }

            logger.info("更新训练记录成功，userId: {}, questionTypeId: {}, questionId: {}",
                    userId, questionTypeId, questionId);
            return new ResultBoolean(true, "更新成功");

        } catch (Exception ex) {
            // 捕获异常并记录日志
            logger.error("更新训练记录失败，userId: {}, questionTypeId: {}, questionId: {}, 异常信息: {}",
                    userId, questionTypeId, questionId, ex.getMessage(), ex);
            return new ResultBoolean(false, "更新失败：" + ex.getMessage());
        }
    }

    /**
     * 验证输入参数是否合法
     *
     * @param userId            学生ID
     * @param questionTypeId    题型ID
     * @param questionId        题目ID
     * @param diagnosisAnswer   诊断答案
     * @param prescriptionAnswer 处方答案
     * @return boolean 是否通过验证
     */
    private boolean validateParameters(String userId, int questionTypeId, int questionId,
                                       String diagnosisAnswer, String prescriptionAnswer) {
        if (userId == null || userId.isEmpty()) {
            logger.error("参数校验失败：userId不能为空");
            return false;
        }
        if (questionTypeId <= 0) {
            logger.error("参数校验失败：questionTypeId必须为正整数");
            return false;
        }
        if (questionId <= 0) {
            logger.error("参数校验失败：questionId必须为正整数");
            return false;
        }
        if (diagnosisAnswer == null || diagnosisAnswer.isEmpty()) {
            logger.error("参数校验失败：diagnosisAnswer不能为空");
            return false;
        }
        if (prescriptionAnswer == null || prescriptionAnswer.isEmpty()) {
            logger.error("参数校验失败：prescriptionAnswer不能为空");
            return false;
        }
        return true;
    }

    /**
     * 获取错题集
     * 根据用户ID查询该用户的错题集数据。
     *
     * @param userId 用户ID
     * @return ResultBoolean 包含操作成功标志和错题集数据或错误信息
     */
    public ResultBoolean getWrongSet(String userId) {
        // 参数校验
        if (!validateUserId(userId)) {
            return new ResultBoolean(false, "用户ID不能为空");
        }

        try {
            // 查询错题集数据
            List<ReturnWoringSet> wrongSetList = fetchWrongSet(userId);

            // 返回成功结果
            logger.info("获取错题集成功，userId: {}, 数据条数: {}", userId, wrongSetList.size());
            return new ResultBoolean(true, wrongSetList);

        } catch (Exception e) {
            // 捕获异常并记录日志
            logger.error("获取错题集失败，userId: {}, 异常信息: {}", userId, e.getMessage(), e);
            return new ResultBoolean(false, "获取错题集失败：" + e.getMessage());
        }
    }

    /**
     * 验证用户ID是否合法
     *
     * @param userId 用户ID
     * @return boolean 是否通过验证
     */
    private boolean validateUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            logger.error("参数校验失败：用户ID不能为空");
            return false;
        }
        return true;
    }

    /**
     * 从数据库中获取错题集数据
     *
     * @param userId 用户ID
     * @return List<ReturnWoringSet> 错题集数据列表
     */
    private List<ReturnWoringSet> fetchWrongSet(String userId) {
        List<ReturnWoringSet> wrongSetList = studentMapper.getWrongSet(userId);

        if (wrongSetList == null) {
            logger.warn("查询错题集时返回了空结果，userId: {}", userId);
            return List.of(); // 返回空列表而不是null
        }

        return wrongSetList;
    }

    /**
     * 获取学生的考试成绩
     * @param userId 用户ID
     * @param examId 考试ID
     * @return 返回成绩
     */
    public Long getScore(String userId, long examId) {
        Long score = studentMapper.getScore(userId, examId);
        if (score == null) {
            score = 0L;  // 如果成绩为空，设为0
            System.out.println("No score found for student: " + userId + " in examId: " + examId);
        } else {
            System.out.println("Score for student " + userId + " in exam " + examId + ": " + score);
        }
        return score;
    }

    @Transactional
    @Override
    public ResultBoolean submitExam(String userId, long examId, String startExamTime, String endExamTime, List<Answer> answerList) {
        ResultBoolean resultBoolean =  validateSubmitExamParams( userId,  examId,  startExamTime,  endExamTime,  answerList);
        if (resultBoolean==null || !resultBoolean.getBool()){
            System.out.println("参数错误");
            return resultBoolean;
        }

        // 批量更新考试学生关联表
        if (studentMapper.updateExamStudentAssociation(startExamTime, endExamTime, examId, userId) == 0) {
            log.error("更新考试学生关联表失败，userId: {}, examId: {}", userId, examId);
            return new ResultBoolean(false, "更新考试学生关联表失败");
        }

        // 查询数据并缓存结果
        List<Map<String, Object>> messageData = studentMapper.getMessage(answerList);
        Map<Integer, Map<Integer, QuestionScore>> scoreMap = new ConcurrentHashMap<>();

        // 自定义线程池
        ExecutorService executorService = Executors.newFixedThreadPool(100);

        try {
            // 批量处理数据
            List<List<Map<String, Object>>> batches = splitDataIntoBatches(messageData, (int)Math.sqrt(messageData.size())); // 分块处理
            List<CompletableFuture<Void>> futures = new ArrayList<>();

            for (List<Map<String, Object>> batch : batches) {
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        // 构建请求
                        List<ChatExamMessage> examMessages = buildMessagesForBatch(batch);
                        List<com.zhipu.oapi.service.v4.model.Choice> apiResponse = ZhiPuApiExam(examMessages);
//                        System.out.println("模型回答apiResponse: " + apiResponse);
//                        System.out.println("模型回答个数: " + apiResponse.size() + "批量处理个数："+batch.size());
                        // 解析返回数据并填充 scoreMap
                        for(Choice choice : apiResponse) {
                            for (Map<String, String> map : JsonStringParser.changeJson(String.valueOf(choice.getMessage().getContent()))) {
                                int questionTypeId = Integer.parseInt(map.get("questionTypeId"));
                                int questionId = Integer.parseInt(map.get("questionId"));
                                int diagnosisScore = Integer.parseInt(map.get("studentDiagnosisScore"));
                                int prescriptionScore = Integer.parseInt(map.get("studentPrescriptionScore"));

                                scoreMap.computeIfAbsent(questionTypeId, k -> new ConcurrentHashMap<>())
                                        .put(questionId, new QuestionScore(diagnosisScore, prescriptionScore));
                            }
                        }
                    } catch (Exception e) {
                        log.error("调用模型API失败，batch: {}", batch, e);
                    }
                }, executorService);
                futures.add(future);
            }

            // 等待所有任务完成
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            // 设置默认分数
            for (Answer answer : answerList) {
                QuestionScore score = scoreMap.getOrDefault(answer.getQuestionTypeId(), new ConcurrentHashMap<>()).get(answer.getQuestionId());
                if (score != null) {
                    answer.setDiagnosisAnswerScore(score.getStudentDiagnosisScore());
                    answer.setPrescriptionAnswerScore(score.getStudentPrescriptionScore());
                }
            }
            //System.out.println("answerList: " + answerList);

            // 批量插入学生答题详情
            if (studentMapper.batchInsertStudentAnswerDetails(userId, examId, answerList) == 0) {
                log.error("批量插入学生答题详情表失败，userId: {}, examId: {}", userId, examId);
                return new ResultBoolean(false, "批量插入学生答题详情表失败");
            }

            log.info("提交考试成功，userId: {}, examId: {}", userId, examId);
            return new ResultBoolean(true, "提交成功");
        } finally {
            // 确保线程池关闭
            executorService.shutdown();
        }
    }


    private ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

    private void processBatchesInParallel(List<List<Map<String, Object>>> batches, ConcurrentLinkedQueue<String> messageQueue) {
        List<Future<?>> futures = new ArrayList<>();
        for (List<Map<String, Object>> batch : batches) {
            futures.add(executorService.submit(() -> {
                List<ChatExamMessage> examMessages = buildMessagesForBatch(batch);
                try {
                    ZhiPuApiExam(examMessages);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }
        for (Future<?> future : futures) {
            try {
                future.get(); // 确保所有线程执行完成
            } catch (Exception e) {
                log.error("批量处理任务失败", e);
            }
        }
    }
    private ResultBoolean validateSubmitExamParams(String userId, long examId, String startExamTime, String endExamTime, List<Answer> answerList) {
        if (userId == null || userId.isEmpty()) {
            return new ResultBoolean(false, "userId不能为空");
        }
        if (examId <= 0) {
            return new ResultBoolean(false, "examId必须为正整数");
        }
        if (startExamTime == null || startExamTime.isEmpty() || endExamTime == null || endExamTime.isEmpty()) {
            return new ResultBoolean(false, "startExamTime和endExamTime不能为空");
        }
        if (answerList == null || answerList.isEmpty()) {
            return new ResultBoolean(false, "answerList不能为空");
        }
        return new ResultBoolean(true, "");
    }


    //分割提问
    public List<List<Map<String, Object>>> splitDataIntoBatches(List<Map<String, Object>> data, int batchSize) {
        List<List<Map<String, Object>>> batches = new ArrayList<>();
        for (int i = 0; i < data.size(); i += batchSize) {
            int end = Math.min(i + batchSize, data.size());
            batches.add(data.subList(i, end));
        }
        return batches;
    }

    public List<ChatExamMessage> buildMessagesForBatch(List<Map<String, Object>> batch) {
        List<ChatExamMessage> messages = new ArrayList<>();

        for (Map<String, Object> record : batch) {
            // 构建提问内容
            ChatExamMessage message = new ChatExamMessage();
            message.setQuestionId((Integer) record.get("question_id"));
            message.setQuestionTypeId((Integer) record.get("question_type_id"));
            message.setDescription((String) record.get("question_description"));
            message.setStudentAnswer(Map.of(
                    "studentDiagnosisAnswer", record.get("studentDiagnosisAnswer"),
                    "studentPrescriptionAnswer", record.get("studentPrescriptionAnswer")
            ));
            message.setCorrectAnswer(Map.of(
                    "rightDiagnosisAnswer", record.get("diagnosis_answer"),
                    "rightPrescriptionAnswer", record.get("prescription_answer")
            ));
            message.setScore(Map.of(
                    "rightDiagnosisScore", record.get("diagnosis_score"),
                    "rightPrescriptionScore", record.get("prescription_score")
            ));

            messages.add(message);
        }
        System.out.println("buildMessagesForBatch的数量  " + messages.size());
        //System.out.println(messages);

        return messages;
    }
    public List<ChatCommentMessage> buildStudentMessagesForBatch(List<Map<String, Object>> batch) {
        List<ChatCommentMessage> messages = new ArrayList<>();

        for (Map<String, Object> record : batch) {
            // 构建提问内容
            ChatCommentMessage message = new ChatCommentMessage();

            // 设置问题类型名称
            message.setQuestionTypeName((String) record.get("question_type_name"));

            // 设置问题详情
            message.setQuestionDetail((String) record.get("question_detail"));

            // 设置学生的诊断答案和处方答案
            message.setStudentDiagnosisAnswer((String) record.get("studentDiagnosisAnswer"));
            message.setStudentPrescriptionAnswer((String) record.get("studentPrescriptionAnswer"));

            // 设置正确的诊断答案和处方答案
            message.setCorrectDiagnosisAnswer((String) record.get("rightDiagnosisAnswer"));
            message.setCorrectPrescriptionAnswer((String) record.get("rightPrescriptionAnswer"));

            // 设置学生和正确答案的得分
            message.setStudentDiagnosisScore((int) record.get("studentDiagnosisScore"));
            message.setStudentPrescriptionScore((int) record.get("studentPrescriptionScore"));
            message.setCorrectDiagnosisScore((int) record.get("rightDiagnosisScore"));
            message.setCorrectPrescriptionScore((int) record.get("rightPrescriptionScore"));

            // 计算学生的总分和正确答案的总分
            int studentTotalScore = (int) record.get("studentDiagnosisScore") + (int) record.get("studentPrescriptionScore");
            int correctTotalScore = (int) record.get("rightDiagnosisScore") + (int) record.get("rightPrescriptionScore");

            message.setStudentTotalScore(studentTotalScore);
            message.setCorrectTotalScore(correctTotalScore);

            // 将构建的消息添加到列表中
            messages.add(message);
        }

        return messages;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public ResultBoolean deleteDialogues(String userId, Integer userType, Integer dialogueId){
        try {
            int flag = studentMapper.deleteDialogues(userId, userType, dialogueId);
            if (flag > 0) {
                return new ResultBoolean(true, "删除成功");
            } else {
                return new ResultBoolean(false, "删除失败");
            }
        } catch (Exception e){
            log.error("删除对话失败,数据库错误", e);
            return new ResultBoolean(false, "删除失败");
        }
    }


    @Override
    @Transactional
    public ResultBoolean changePassword(String userId, Integer userType, String  oldPassword, String newPassword){
        try {
            if (userType == 1) {
                String teacherPassword = studentMapper.getTeacherPassword(userId);
                if (!teacherPassword.equals(oldPassword)) {
                    return new ResultBoolean(false, "旧密码错误");
                }
                int flag = studentMapper.changePasswordByTeacher(userId, newPassword);
                if (flag > 0) {
                    return new ResultBoolean(true, "修改成功");
                } else {
                    return new ResultBoolean(false, "修改失败");
                }
            }
            if (userType == 0) {
                String studentPassword = studentMapper.getStudentPassword(userId);
                if (!studentPassword.equals(oldPassword)) {
                    return new ResultBoolean(false, "旧密码错误");
                }
                int flag = studentMapper.changePasswordByStudent(userId, newPassword);
                if (flag > 0) {
                    return new ResultBoolean(true, "修改成功");
                } else {
                    return new ResultBoolean(false, "修改失败");
                }
            }
            if(userType == 2){
                String adminPassword = studentMapper.getAdminPassword(userId);
                if (!adminPassword.equals(oldPassword)) {
                    return new ResultBoolean(false, "旧密码错误");
                }
                int flag = studentMapper.changePasswordByAdmin(userId, newPassword);
                if (flag > 0) {
                    return new ResultBoolean(true, "修改成功");
                } else {
                    return new ResultBoolean(false, "修改失败");
                }
            }
            return new ResultBoolean(false, "未知用户修改失败");
        } catch (Exception e){
            log.error("修改密码失败,数据库错误", e);
            return new ResultBoolean(false, "修改失败");
        }
    }



    /**
     * 格式化时间对象为指定格式的字符串
     * @param timeObj 时间对象
     * @return 返回格式化后的时间字符串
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

    /**
     * 计算考试的持续时间
     * @param examDetails 考试详情
     */
    public void calculateExamDuration(Map<String, Object> examDetails) {
        try {
            Object submittedTimeObj =examDetails.get("submittedTime");
            Object receivedTimeObj = examDetails.get("receivedTime");

            if (submittedTimeObj instanceof LocalDateTime && receivedTimeObj instanceof LocalDateTime) {
                LocalDateTime submittedTime = (LocalDateTime) submittedTimeObj;
                LocalDateTime receivedTime = (LocalDateTime) receivedTimeObj;
                Duration duration = Duration.between(receivedTime, submittedTime);
                examDetails.put("examDuration", duration.toMinutes());  // 持续时间单位为分钟
            } else {
                examDetails.put("examDuration", "时间数据异常");
            }
        } catch (Exception e) {
            System.err.println("Failed to calculate exam duration: " + e.getMessage());
            examDetails.put("examDuration", "计算失败");
        }
    }

    /**
     * 判断考试状态
     * @param now 当前时间
     * @param examTimeBegin 开始时间
     * @param examTimeEnd 结束时间
     * @return 返回考试状态
     */
    public String determineExamStatus(LocalDateTime now, LocalDateTime examTimeBegin, LocalDateTime examTimeEnd,int isExamStatus) {
        if (now.isBefore(examTimeEnd) && isExamStatus== 0) {
            return "未完成";  // 考试未开始
        } else {
            return "已完成";  // 考试已结束
        }
    }

    /**
     * 格式化考试时间
     * @param exam 当前考试
     * @param examTimeBegin 开始时间
     * @param examTimeEnd 结束时间
     */
    public void formatExamTimes(Map<String, Object> exam, LocalDateTime examTimeBegin, LocalDateTime examTimeEnd) {
        // 将时间格式化为字符串并存入Map
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        exam.put("startTime", examTimeBegin.format(formatter));
        exam.put("endTime", examTimeEnd.format(formatter));
    }

}
