package org.clzql.spring_admin.controller;

import org.clzql.spring_admin.RequestDto.*;
import org.clzql.spring_admin.entity.QuestionBank;

import org.clzql.spring_admin.dto.Result;
import org.clzql.spring_admin.dto.ResultBoolean;
import org.clzql.spring_admin.service.TeacherService;
import org.clzql.spring_admin.service.impl.QuestionBankService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
可使用@RequestBody注解将前台传过来的json数据封装到JavaBean中
可使用@JsonProperty注解指定json中字段与JavaBean属性的映射关系
可使用JsonUtils工具类将JavaBean转换为json数据
可使用@ResponseBody注解将JavaBean转换为json数据
可使用@RequestParam注解获取前台传过来的普通参数
@RquestParam("user") String username;
 */
@RestController
@RequestMapping("/teacher")
public class TeacherController {
    @Autowired
    private QuestionBankService questionbankService;

    @Autowired
    private TeacherService teacherService;

    private static final Logger logger = LoggerFactory.getLogger(TeacherController.class);

    /**
     * 获取所有问题列表
     *
     * 该方法通过GET请求访问/Questions/get端点，返回存储在问题库中的所有问题
     * 主要用于需要展示或获取问题库全部问题的场景
     *
     * @return 包含所有问题的Result对象
     */
    @GetMapping("/questions/get")
    public Result getQuestions() {
        try{
            List< QuestionBank> questionbankList =questionbankService.getAllQuestions();
            if (questionbankList == null) return Result.error("不存在该类题目");
            else {
                logger.info("成功获取问题类型信息");
                return Result.success(questionbankList);
            }


        }
        catch (Exception e) {
            logger.error("调用 getQuestions 接口时发生异常", e);
            return Result.error("获取所有题目失败");
        }
    }

    /**
     * 根据问题类型名称获取问题列表
     *
     * @param questionTypeName 问题类型名称，用于筛选问题银行中的问题
     * @return 返回包含问题列表的Result对象，如果找不到对应类型的问题或出现异常，则返回相应的错误信息
     */
    @GetMapping("/questions/get-by-type-name")
    public Result getQuestionsByQuestionTypeName(String questionTypeName) {
        try{
            List<QuestionBank> questionbankList = questionbankService.getQuestionByQuestionTypeName(questionTypeName);
            if (questionbankList == null) return Result.error("不存在该类题目");
            else {
                logger.info("成功获取问题类型信息");
                return Result.success(questionbankList);
            }
        }
        catch (Exception e) {
            logger.error("调用 getQuestionsByQuestionTypeName 接口时发生异常", e);
            return Result.error("获取题目失败");
        }
    }

    /**
     * 获取教师创建的试卷列表
     *
     * @param creatorId 教师的ID，用于查询该教师创建的试卷列表
     * @return 返回一个Result对象，包含查询结果
     *
     * 该方法通过调用teacherService的getPaperList方法来获取指定教师创建的试卷列表
     * 如果查询成功，返回成功结果；如果查询失败或发生异常，返回错误信息
     */
    @GetMapping("/papers/get-paper-list")
    public Result getPaperList(String creatorId) {
        try {
            ResultBoolean result = teacherService.getPaperList(creatorId);
            if (result.getBool()) {
                logger.info("成功获取试卷列表");
                return Result.success(result.getValue());
            } else {
                logger.error("获取试卷失败");
                return Result.error("获取试卷失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getPaperList 接口时发生异常", e);
            return Result.error("获取试卷失败");
        }
    }

    /**
     * 获取试卷题目信息
     *
     * 通过GET请求响应试卷题目信息的请求处理方法
     *
     * @param paperId 试卷的唯一标识符，用于指定需要获取题目的试卷
     * @return 返回一个Result对象，包含获取题目的结果或错误信息
     */
    @GetMapping("/papers/get")
    public Result getPaperQuestions(long paperId) {
        try{
            ResultBoolean result = teacherService.getPaperQuestions(paperId);
            if (result.getBool()) {
                logger.info("成功获取试卷题目信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取试卷失败");
                return Result.error("获取试卷失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getPaperQuestions 接口时发生异常", e);
            return Result.error("获取试卷失败");
        }
    }

    /**
     * 获取特定考试的信息
     *
     * 此方法用于处理获取考试信息的请求它接受考试ID和创建者的员工ID作为参数，
     * 并尝试从teacherService获取考试信息如果获取成功，它将返回成功的结果；
     * 如果获取失败，它将返回错误的结果
     *
     * @param examId 考试的唯一标识符
     * @param creatorStaffId 创建考试的员工的唯一标识符
     * @return 返回一个Result对象，包含获取考试信息的结果
     */
    @GetMapping("/tests/get-test")
    public Result getTest(int examId,String creatorStaffId) {
        try {
            ResultBoolean result = teacherService.getTest(examId, creatorStaffId);
            if (result.getBool()) {
                logger.info("成功获取考试信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取考试信息失败");
                return Result.error("获取失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getTest 接口时发生异常", e);
            return Result.error("获取失败");
        }
    }


    /**
     * 获取所有考试
     *
     * 此方法通过GET请求获取由特定教师创建的所有考试信息
     * 它首先调用teacherService中的getAllTests方法尝试获取考试信息
     * 如果获取成功，它将返回成功的结果和测试信息；如果获取失败或出现异常，它将返回错误信息
     *
     * @param creatorStaffId 创建考试的教师员工ID，用于筛选考试
     * @return 返回一个Result对象，包含操作结果和可能的考试信息
     */
    @GetMapping("/tests/get-all-test")
    public Result getAllTests(String creatorStaffId){
        try {
            ResultBoolean result = teacherService.getAllTests(creatorStaffId);
            if (result.getBool()) {
                logger.info("成功获取所有考试信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取考试信息失败");
                return Result.error("获取失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getAllTests 接口时发生异常", e);
            return Result.error("获取失败");
        }
    }

    /**
    获取草稿箱中未发布的考试
     */
    @GetMapping("/tests/get-draft")
    public Result getDraft(String creatorStaffId){
        try {
            ResultBoolean result = teacherService.getDraft(creatorStaffId);
            if (result.getBool()) {
                logger.info("成功获取草稿箱考试信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取草稿箱考试信息失败");
                return Result.error("获取失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getDraft 接口时发生异常", e);
            return Result.error("获取失败");
        }
    }

    /**
     * 获取已完成的测试信息
     *
     * @param creatorStaffId 教师员工ID，用于标识创建测试的教师
     * @return 返回测试信息的结果对象
     */
    @GetMapping("/tests/get-finished-test")
    public Result getFinishedTest(String creatorStaffId){
        try {
            ResultBoolean result = teacherService.getFinishedTest(creatorStaffId);
            if (result.getBool()) {
                logger.info("成功获取已完成考试信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取已完成考试信息失败");
                return Result.error("获取失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getFinishedTest 接口时发生异常", e);
            return Result.error("获取失败");
        }
    }

    /**
     * 获取未完成的考试信息
     *
     * 此接口用于根据创建者的员工ID获取未完成的考试信息它有助于跟踪和管理考试进度，
     * 以便教师可以监控哪些考试尚未完成
     *
     * @param creatorStaffId 创建考试的员工ID，用于识别和检索未完成考试的创建者
     * @return 返回一个Result对象，其中包含未完成考试的信息如果找不到未完成的考试，
     *         则返回错误信息
     */
    @GetMapping("/tests/get-unfinished-test")
    public Result getUnfinishedTest(String creatorStaffId){
        try {
            ResultBoolean result = teacherService.getUnfinishedTest(creatorStaffId);
            if (result.getBool()) {
                logger.info("成功获取未完成考试信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取未完成考试信息失败");
                return Result.error("获取失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getUnfinishedTest 接口时发生异常", e);
            return Result.error("获取失败");
        }
    }

    /**
     * 获取个人考试信息
     *
     * @param studentId 学生ID，用于标识个人考试
     * @param examId 考试ID，用于标识个人考试
     * @return 返回一个Result对象，包含个人考试信息的结果
     */
    @GetMapping("/statistics/get-personal")
    public Result getPersonalStatistics(String studentId,long examId){
        try {
            logger.info("学生ID:{},考试ID:{}",studentId,examId);
            ResultBoolean result = teacherService.getPersonalStatistics(examId, studentId);

            if (result.getBool()) {
                logger.info("成功获取个人考试信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取个人考试信息失败");
                return Result.error("获取失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getPersonalStatistics 接口时发生异常", e);
            return Result.error("获取失败");
        }

    }

    /**
     * 获取班级信息
     *
     * @param teacherId 教师ID，用于标识班级信息
     * @return 返回一个Result对象，包含班级信息的结果
     */
    @GetMapping("/get-classes")
    public Result getClasses(String teacherId){
        try {
            ResultBoolean result = teacherService.getClasses(teacherId);
            if (result.getBool()) {
                logger.info("成功获取班级信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取班级信息失败");
                return Result.error("获取失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getClasses 接口时发生异常", e);
            return Result.error("获取班级失败");
        }
    }

    /**
     * 获取学生信息
     *
     * @param teacherId 教师ID，用于标识学生信息
     * @return 返回一个Result对象，包含学生信息的结果
     */
    @GetMapping("/get-students")
    public Result getStudents(String teacherId){
        try {
            ResultBoolean result = teacherService.getStudents(teacherId);
            if (result.getBool()) {
                logger.info("成功获取学生信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取学生信息失败");
                return Result.error("获取失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getStudents 接口时发生异常", e);
            return Result.error("获取失败");
        }
    }

    /**
     * 发布考试信息的接口
     * 当访问/tests/publish时，该方法会被调用，它接收一个examId参数，尝试发布指定ID的考试信息
     *
     * @param examId 要发布的考试的ID
     * @return 返回发布结果，如果发布成功，则返回成功信息和附加值；如果发布失败，则返回错误信息
     */
    @GetMapping("/tests/publish")
    public Result publish(long examId){
        try {
            ResultBoolean result = teacherService.publish(examId);
            if (result.getBool()) {
                return Result.success(result.getValue());
            } else {
                return Result.error("发布失败");
            }
        }
        catch (Exception e) {
            return Result.error("发布失败");
        }
    }

    @GetMapping("/tests/get-inTest-list")
    public Result getInTestList(long examId){
        try{
            ResultBoolean result = teacherService.getInTestList(examId);
            if (result.getBool()) {
                logger.info("成功获取考试人员信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取失败");
                return Result.error("获取失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getInTestList 接口时发生异常", e);
            return Result.error("获取失败");
        }
    }

    @PostMapping("/comment")
    public Result comment(@RequestBody RequestComment requestComment){
        ResultBoolean result = teacherService.comment(requestComment);
        if(result.getBool()){
            return Result.success();
        }else{
            return Result.error("评论失败");
        }
    }

    /**
     * 处理获取所有统计信息的请求
     * 该方法响应带有"/statistics/get-all"路径的POST请求，用于获取特定考试和班级的统计信息
     *
     * @param params 包含考试ID和班级ID的请求体，用于指定需要统计的信息范围
     * @return 返回一个Result对象，包含统计信息或错误消息
     */
    @PostMapping("/statistics/get-all")
    public Result getAllStatistics(@RequestBody GetAllStatisticsRequest params){
        try {
            ResultBoolean result = teacherService.getStatistics(params.getExamId(), params.getClassId());
            if (result.getBool()) {
                logger.info("成功获取统计信息");
                return Result.success(result.getValue());
            } else {
                logger.error("获取统计信息失败");
                return Result.error("获取失败");
            }
        }
        catch (Exception e) {
            logger.error("调用 getAllStatistics 接口时发生异常", e);
            return Result.error("获取失败");
        }
    }

    /**
     * 创建问题接口
     * 该方法通过POST请求接收一个RequestQuestionbank对象作为参数，用于创建新的问题
     * @param requestQuestionbank 包含要创建的问题信息的请求体
     * @return 返回创建成功的问题对象
     */
    @PostMapping("/create-questions")
    public Result createQuestions(@RequestBody RequestQuestionBank requestQuestionbank) {
        try{
            QuestionBank createdQuestionbank = questionbankService.createQuestionBank(requestQuestionbank);
            return Result.success(createdQuestionbank);
        }
        catch (Exception e) {
            return Result.error("创建失败");
        }
    }

    /**
    创建试卷
     */
    @PostMapping("/papers/create-paper")
    public Result createPaper(@RequestBody RequestPaperQuestions requestPaperQuestions) {
        try {
            ResultBoolean result = teacherService.createPaper(requestPaperQuestions);
            if (result.getBool()) {
                return Result.success(result.getValue());
            } else {
                return Result.error("试卷创建失败");
            }
        }
        catch (Exception e) {
            return Result.error("试卷创建失败");
        }
    }

    /**
     * 创建测试卷的接口
     * 通过POST请求接收测试卷的相关信息，并尝试创建测试卷
     *
     * @param requestExam 包含创建测试卷所需信息的请求对象
     * @return 返回创建结果，包括成功或错误信息
     */
    @PostMapping("/tests/create-test")
    public Result createTest(@RequestBody RequestExam requestExam){
        try {
            ResultBoolean result = teacherService.createTest(requestExam);
            if (result.getBool()) {
                return Result.success(result.getValue());
            } else {
                return Result.error(result.getValue().toString());
            }
        }
        catch (Exception e) {
            return Result.error("创建失败");
        }
    }

    @PostMapping("/change-score")
    public Result changeScore(@RequestBody RequestChangeScore requestChangeScore){
        try {
            ResultBoolean result = teacherService.changeScore(requestChangeScore);
            if (result.getBool()) {
                return Result.success(result.getValue());
            } else {
                return Result.error(result.getValue().toString());
            }
        } catch (Exception e) {
            return Result.error("修改失败");
        }
    }

    /**
     * 更新测试
     * 通过此接口，教师可以更新测试的相关信息
     *
     * @param requestExam 包含要更新的测试信息的对象
     * @return 返回更新结果如果更新成功，返回成功信息；否则，返回错误信息
     */
    @PutMapping("/tests/update-test")
    public Result updateTest(@RequestBody RequestExam requestExam){
        try {
            ResultBoolean result = teacherService.updateTest(requestExam);
            if (result.getBool()) {
                return Result.success(result.getValue());
            } else {
                return Result.error("更新失败");
            }
        }
        catch (Exception e) {
            return Result.error("更新失败");
        }
    }

    /*
    修改题目使用状态
     */
    @PutMapping("/questions/change-use-state")
    public Result changeUseState(long questionTypeId, long questionId) {
        try{
            return questionbankService.changeUseState(questionTypeId, questionId);
        }
        catch (Exception e) {
            return Result.error("修改失败");
        }
    }

    /*
    修改题目
     */
    @PutMapping("/questions/change-question")
    public Result changeQuestion(@RequestBody RequestQuestionBank requestQuestionbank) {
        try {
            QuestionBank newQuestionbank = questionbankService.changeQuestion(requestQuestionbank);
            if (newQuestionbank != null) {
                return Result.success(newQuestionbank);
            } else {
                return Result.error("修改失败");
            }
        }
        catch (Exception e) {
            return Result.error("修改失败");
        }
    }

    /*
    修改试卷
     */
    @PutMapping("/papers/update")
    public Result updatePaper(@RequestBody RequestPaperQuestions requestPaperQuestions) {
        try {
            ResultBoolean result = teacherService.updatePaper(requestPaperQuestions);

            if (result.getBool()) {
                return Result.success(result.getValue());
            } else {
                return Result.error("试卷更新失败");
            }
        }
        catch (Exception e) {
            return Result.error("试卷更新失败");
        }
    }

    /**
    删除题目
     */
    @DeleteMapping("/questions/{questionTypeId}/{questionId}")
    public Result deleteQuestion(@PathVariable("questionTypeId") int questionTypeId, @PathVariable("questionId") int questionId) {
        try{
            return questionbankService.deleteQuestion(questionTypeId, questionId);
        }
        catch (Exception e) {
            return Result.error("删除失败");
        }
    }

    /**
    删除试卷
     */
    @DeleteMapping("/delete-papers")
    public Result deletePaper(int paperId) {
        try {
            ResultBoolean result = teacherService.deletePaper(paperId);
            if (result.getBool()) {
                return Result.success(result.getValue());
            } else {
                return Result.error("删除失败");
            }
        }
        catch (Exception e) {
            return Result.error("删除失败");
        }
    }

    /**
     * 处理删除测试的请求
     * 该方法使用DeleteMapping注解来指定HTTP DELETE请求的处理程序
     * 请求路径为/tests/delete-test
     *
     * @param examId 要删除的测试的ID
     * @return 返回一个Result对象，表示删除操作的结果
     *         如果删除成功，返回成功结果；如果删除失败，返回错误结果
     *
     * 注意：该方法包含异常处理，如果删除过程中出现异常，将返回错误结果
     */
    @DeleteMapping("/tests/delete-test")
    public Result deleteTest(long examId){
        try {
            ResultBoolean result = teacherService.deleteTest(examId);
            if (result.getBool()) {
                return Result.success(result.getValue());
            } else {
                return Result.error("删除失败");
            }
        }
        catch (Exception e) {
            return Result.error("删除失败");
        }
    }
}


