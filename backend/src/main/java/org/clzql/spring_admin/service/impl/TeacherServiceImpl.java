package org.clzql.spring_admin.service.impl;

import jakarta.transaction.Transactional;
import org.clzql.spring_admin.RequestDto.RequestChangeScore;
import org.clzql.spring_admin.RequestDto.RequestComment;
import org.clzql.spring_admin.RequestDto.RequestExam;
import org.clzql.spring_admin.RequestDto.RequestPaperQuestions;
import org.clzql.spring_admin.dto.*;

import org.clzql.spring_admin.entity.*;
import org.clzql.spring_admin.mapper.TeacherMapper;
import org.clzql.spring_admin.service.TeacherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TeacherServiceImpl implements TeacherService {

     private static final Logger logger = LoggerFactory.getLogger(TeacherService.class);
    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private QuestionbankDao questionBankDao;

    /**
     * 根据试卷ID获取试卷中的问题列表
     *
     * 此方法旨在通过访问数据库来获取特定试卷的所有问题它首先调用数据库操作，
     * 获取与给定试卷ID关联的问题列表如果列表为空，则返回一个表示失败的结果；
     * 否则，返回一个表示成功的结果，并附带问题列表
     *
     * @param paperId 试卷的唯一标识符
     * @return ResultBoolean 一个包含操作结果和问题列表的对象如果找不到问题，结果为false；
     *         否则，结果为true，并包含问题列表
     */
    @Override
    public ResultBoolean getPaperQuestions(long paperId){
        List<PaperQuestion> paperQuestion = teacherMapper.getPaperQuestions(paperId);
        if(paperQuestion.isEmpty()){
            return  new ResultBoolean(false,null);
        }else{
            return new ResultBoolean(true,paperQuestion);
        }
    }

    /**
     * 获取试卷列表
     *
     * 此方法旨在通过访问数据库来获取特定教师创建的试卷列表它首先调用数据库操作，
     * 获取与给定教师ID关联的试卷列表如果列表为空，则返回一个表示失败的结果；
     * 否则，返回一个表示成功的结果，并附带试卷列表
     *
     * @param creatorId 教师的唯一标识符
     * @return ResultBoolean 一个包含操作结果试卷列表的对象如果找不到试卷，结果为false；
     *         否则，结果为true，并包含试卷列表
     */
    @Override
    public ResultBoolean getPaperList(String creatorId){
        List<Papers> papers = teacherMapper.getPaperList(creatorId);
        teacherMapper.updateTotalScoreByCreator(creatorId);
        if(papers.isEmpty()){
            return  new ResultBoolean(false,"试卷列表为空");
        }else{
            return new ResultBoolean(true,papers);
        }
    }


    @Transactional
    public ResultBoolean createPaper(RequestPaperQuestions request) {
        List<questionBankPk> questions = request.getQuestions();
        if (questions == null || questions.isEmpty()) {
            return new ResultBoolean(false, "试题列表为空");
        }

        long paperId = teacherMapper.getMaxPaperId() + 1;
        long totalScore = calculateTotalScore(questions);

        // 创建试卷
        int insertRows = teacherMapper.createPaper(paperId, request.getPaperName(), totalScore, request.getCreatorId());
        if (insertRows <= 0) {
            return new ResultBoolean(false, "创建试卷失败");
        }

        // 插入试卷-题目关联记录
    //    for (questionBankPk question : questions) {
    //        if (teacherMapper.insertPaperQuestion(paperId, question.getQuestionId(), question.getQuestionTypeId()) == 0) {
    //            return new ResultBoolean(false, "插入题目失败");
    //        }
    //    }
        int insertRows2 = teacherMapper.batchInsertPaperQuestions(paperId, questions);
        if(insertRows2<=0){
            return new ResultBoolean(false,"插入题目失败");
        }

        // 构建返回结果
        ReturnPaper returnPaper = buildReturnPaper(paperId, request.getPaperName(), totalScore, questions);
        return new ResultBoolean(true, returnPaper);
    }

    private long calculateTotalScore(List<questionBankPk> questions) {
        return questions.stream()
                .mapToLong(question -> questionBankDao.getScore(question.getQuestionTypeId(), question.getQuestionId()))
                .sum();
    }

    private ReturnPaper buildReturnPaper(long paperId, String paperName, long totalScore, List<questionBankPk> questions) {
        ReturnPaper returnPaper = new ReturnPaper(paperId, paperName, totalScore, new ArrayList<>());
        questions.forEach(question -> returnPaper.addQuestionBank(questionBankDao.getQuestionBankById(question)));
        return returnPaper;
    }


    @Transactional
    public ResultBoolean updatePaper(RequestPaperQuestions request) {
        List<questionBankPk> newQuestions = request.getQuestions();
        long paperId = request.getPaperId();

        if (newQuestions == null || newQuestions.isEmpty()) {
            return new ResultBoolean(false, "试题列表为空");
        }

        // 计算新的总分
        long newTotalScore = calculateTotalScore(newQuestions);

        // 更新试卷信息
        int updateRows = teacherMapper.updatePaper(paperId, request.getPaperName(), newTotalScore);
        if (updateRows == 0) {
            return new ResultBoolean(false, "更新试卷信息失败");
        }

        // 获取当前试卷的题目列表
        List<questionBankPk> currentQuestions = teacherMapper.getQuestionsByPaperId(paperId);

        // 比较新旧试题列表，找出需要添加和删除的题目
        List<questionBankPk> toAdd = new ArrayList<>(newQuestions);
        List<questionBankPk> toDelete = new ArrayList<>(currentQuestions);

        toAdd.removeAll(currentQuestions);
        toDelete.removeAll(newQuestions);

        // 执行删除操作
        if (!toDelete.isEmpty()) {
            int deleteRows = teacherMapper.deleteSpecificPaperQuestions(paperId, toDelete);
            if (deleteRows == 0) {
                return new ResultBoolean(false, "删除题目失败");
            }
        }

        // 执行插入操作
        if (!toAdd.isEmpty()) {
            int insertRows = teacherMapper.batchInsertPaperQuestions(paperId,toAdd);
            if (insertRows == 0) {
                return new ResultBoolean(false, "插入题目失败");
            }
        }

        // 构建返回结果
        ReturnPaper returnPaper = buildReturnPaper(paperId, request.getPaperName(), newTotalScore, newQuestions);
        return new ResultBoolean(true, returnPaper);
    }

    /**
     * 删除试卷
     *
     * 此方法旨在通过访问数据库来删除试卷它首先删除与给定试卷ID关联的试卷问题关系，
     * 然后删除试卷信息。
     * 如果删除操作失败，则返回一个表示失败的结果；否则，返回一个表示成功的结果
     *
     * @param paperId 试卷的唯一标识符
     */
    @Override
    public ResultBoolean deletePaper(long paperId) {
        int deleteRows = teacherMapper.deletePaperQuestions(paperId);
        if (deleteRows < 0) return new ResultBoolean(false, "删除失败");
        int deleteRows2 = teacherMapper.deletePaper(paperId);
        if (deleteRows2 > 0) return new ResultBoolean(true, "删除成功");
        else {
            return new ResultBoolean(false, "删除失败");
        }
    }

    /**
     * 获取试卷列表
     */
    @Override
    public ResultBoolean getTest(long examId,String creatorStaffId){
        Exams examList = teacherMapper.getTest(examId,creatorStaffId);
        if(examList!=null){
            return new ResultBoolean(true,examList);
        }else{
            return new ResultBoolean(false,null);
        }
    }

    /**
     * 获取所有试卷
     */
    @Override
    public ResultBoolean getAllTests(String creatorStaffId){
        List<Exams> examlists = teacherMapper.getAllTests(creatorStaffId,1);
        return new ResultBoolean(true,examlists);
    }

    /**
     * 获取草稿
     */
    @Override
    public ResultBoolean getDraft(String creatorStaffId){
        List<Exams> examlists = teacherMapper.getDraft(creatorStaffId,0);
        return new ResultBoolean(true,examlists);
    }

    /**
     * 获取已发布试卷
     */
    @Override
    public ResultBoolean getFinishedTest(String creatorStaffId){
        List<Exams> examlists = teacherMapper.getFinishedTest(creatorStaffId,1);
        return new ResultBoolean(true,examlists);
    }

    /**
     * 获取未发布试卷
     */
    @Override
    public ResultBoolean getUnfinishedTest(String creatorStaffId){
        List<Exams> examlists = teacherMapper.getUnfinishedTest(creatorStaffId,1);
        logger.info("getUnfinishedTest:{}",examlists);
        return new ResultBoolean(true,examlists);
    }

    /**
     * 创建测试的方法
     * 该方法负责处理测试创建的请求，包括为特定班级和学生创建测试记录
     *
     * @param requestExam 包含测试创建请求的详细信息，包括班级和学生列表
     * @return 返回一个ResultBoolean对象，表示创建操作的成功或失败
     */
    /**
     * 创建考试并关联学生
     *
     * @param requestExam 考试请求对象
     * @return 操作结果
     */
    @Transactional
    public ResultBoolean createTest(RequestExam requestExam) {
        try {
            // 获取班级和学生列表，确保不为 null
            List<Classes> classes = Optional.ofNullable(requestExam.getClasses()).orElse(List.of());
            List<Students> students = Optional.ofNullable(requestExam.getStudents()).orElse(List.of());

            // 生成新的考试 ID
            long examId = teacherMapper.getMaxExamId() + 1;
            requestExam.setExamId(examId);
            logger.info("Creating test with details: {}", requestExam);

            // 插入考试信息
            int insertRow1 = teacherMapper.createTest(requestExam);
            if (insertRow1 < 1) {
                logger.error("Failed to create test with ID: {}", examId);
                return new ResultBoolean(false, "创建考试失败");
            }

            // 关联班级中的学生
            associateStudentsFromClasses(examId, classes);

            // 关联手动指定的学生
            associateManualStudents(examId, students);

            logger.info("Successfully created test with ID: {}", examId);
            return new ResultBoolean(true, "创建成功");

        } catch (Exception e) {
            logger.error("An error occurred while creating the test", e);
            return new ResultBoolean(false, "创建过程中发生错误");
        }
    }

    /**
     * 关联班级中的学生到考试
     *
     * @param examId 考试 ID
     * @param classes 班级列表
     */
    private void associateStudentsFromClasses(long examId, List<Classes> classes) {
        for (Classes c : classes) {
            List<String> studentsInClass = teacherMapper.getStudentsByClassId(c.getClassId());
            if (studentsInClass == null || studentsInClass.isEmpty()) {
                continue;
            }

            // 过滤掉已经存在于考试中的学生
            List<String> newStudents = studentsInClass.stream()
                    .filter(studentId -> teacherMapper.findStudentInExam(examId, studentId) <= 0)
                    .collect(Collectors.toList());

            // 批量插入学生
            if (!newStudents.isEmpty()) {
                int insertedRows = teacherMapper.batchInsertTestStudents(examId, newStudents);
                if (insertedRows != newStudents.size()) {
                    logger.error("Failed to insert some students from class {} into test {}", c.getClassId(), examId);
                    throw new RuntimeException("部分学生插入失败");
                }
            }
        }
    }

    /**
     * 关联手动指定的学生到考试
     *
     * @param examId 考试 ID
     * @param students 学生列表
     */
    private void associateManualStudents(long examId, List<Students> students) {
        // 提取学生 ID 列表，并过滤掉已经存在于考试中的学生
        List<String> studentIds = students.stream()
                .map(Students::getStudentId)
                .filter(studentId -> teacherMapper.findStudentInExam(examId, studentId) <= 0)
                .collect(Collectors.toList());

        if (!studentIds.isEmpty()) {
            int insertedRows = teacherMapper.batchInsertTestStudents(examId, studentIds);
            if (insertedRows != studentIds.size()) {
                logger.error("Failed to insert some manual students into test {}", examId);
                throw new RuntimeException("部分手动指定的学生插入失败");
            }
        }
    }



    /**
     * 更新测试的方法
     * 该方法负责处理测试更新请求，包括删除旧测试记录并创建新的测试记录
     *
     * @param requestExam 包含测试更新请求的详细信息，包括班级和学生列表
     * @return 返回一个ResultBoolean对象，表示更新操作的成功或失败
     */
    @Transactional
    public ResultBoolean updateTest(RequestExam requestExam) {
        try {
            // 验证输入的考试信息是否完整
            if (requestExam.getExamId() <= 0) {
                return new ResultBoolean(false, "无效的考试 ID");
            }

            logger.info("Updating test with details: {}", requestExam);

            // 更新考试基本信息
            int updateRows = teacherMapper.updateTest(requestExam);
            int deleteRows = teacherMapper.deleteTestStudents(requestExam.getExamId());
            if (deleteRows < 0) {
                logger.error("Failed to delete students from test with ID: {}", requestExam.getExamId());
                return new ResultBoolean(false, "删除学生失败");
            }
            if (updateRows < 1) {
                logger.error("Failed to update test with ID: {}", requestExam.getExamId());
                return new ResultBoolean(false, "更新考试失败");
            }

            // 更新考试关联的班级和学生
            updateTestAssociations(requestExam);

            logger.info("Successfully updated test with ID: {}", requestExam.getExamId());
            return new ResultBoolean(true, "更新成功");
        } catch (Exception e) {
            logger.error("An error occurred while updating the test", e);
            return new ResultBoolean(false, "更新过程中发生错误");
        }
    }

    /**
     * 更新考试的班级和学生关联信息
     *
     * @param requestExam 包含考试信息的对象
     */
    private void updateTestAssociations(RequestExam requestExam) {
        long examId = requestExam.getExamId();

        // 获取班级和学生列表
        List<Classes> classes = Optional.ofNullable(requestExam.getClasses()).orElse(List.of());
        List<Students> students = Optional.ofNullable(requestExam.getStudents()).orElse(List.of());

        // 更新班级关联的学生
        associateStudentsFromClasses(examId, classes);

        // 更新手动指定的学生
        associateManualStudents(examId, students);
    }


    @Override
    public ResultBoolean getInTestList(long examId){
        List<Map<String, String>> map = teacherMapper.getInTestList(examId);
        return new ResultBoolean(true,map);
    }

    /**
     * 删除测试的方法
     * 该方法负责处理测试删除请求，包括删除测试记录
     *
     * @param examId 测试ID
     * @return 返回一个ResultBoolean对象，表示删除操作的成功或失败
     */
    @Override
    public ResultBoolean deleteTest(long examId){
        int deleteRows=teacherMapper.deleteTest(examId);
        if(deleteRows==0){
            return new ResultBoolean(false,"删除失败");
        }else{
            return new ResultBoolean(true,"删除成功");
        }
    }

    /**
     * 发布测试的方法
     * 该方法负责处理测试发布请求，包括将测试状态设置为已发布
     *
     * @param examId 测试ID
     * @return 返回一个ResultBoolean对象，表示发布操作的成功或失败
     */
    @Override
    public ResultBoolean publish(long examId){
        int updateRows=teacherMapper.toggleStatus(examId);
        if(updateRows==0){
            return new ResultBoolean(false,"发布失败");
        }else{
            return new ResultBoolean(true,"发布成功");
        }
    }


    @Transactional
    public ResultBoolean getStatistics(long examId, List<Long> classIds) {
        if (classIds == null || classIds.isEmpty()) {
            return new ResultBoolean(false, "班级ID列表为空");
        }

        // 获取所有班级的统计信息
        List<ReturnStatistics> allStatistics = classIds.stream()
                .map(classId -> teacherMapper.getStatistics(examId, classId))
                .flatMap(List::stream)
                .collect(Collectors.toList());

        if (allStatistics.isEmpty()) {
            return new ResultBoolean(true, allStatistics);
        }

        // 批量获取所有学生的总分
        Map<String, Integer> studentScores = getBatchStudentTotalScores(examId,
                allStatistics.stream().map(ReturnStatistics::getStudentId).distinct().collect(Collectors.toList()));

        // 设置每个统计对象的总分
        allStatistics.forEach(statistics -> statistics.setScore(studentScores.getOrDefault(statistics.getStudentId(), 0)));

        // 记录日志
        logger.info("统计结果: {}", allStatistics);

        return new ResultBoolean(true, allStatistics);
    }

    private Map<String, Integer> getBatchStudentTotalScores(long examId, List<String> studentIds) {
        // 假设有一个批量查询方法，可以根据学生ID列表一次性获取所有学生的总分
        List<Map<String, Object>> scores = teacherMapper.getBatchStudentTotalScores(examId, studentIds);
        return scores.stream()
                .collect(Collectors.toMap(
                        map -> (String) map.get("student_id"),
                        map -> ((Number) map.get("total_score")).intValue()
                ));
    }

    /**
     * 获取个人测试统计的方法
     * 该方法负责处理获取个人测试统计请求，包括根据测试ID和学生ID获取个人测试统计信息
     *
     * @param examId 测试ID
     * @param studentId 学生ID
     * @return 返回一个ResultBoolean对象，表示获取个人统计操作的成功或失败
     */
    @Override
    public ResultBoolean getPersonalStatistics(long examId, String studentId) {
        List<Map<String, Object>> list = teacherMapper.getPersonalStatistics(studentId, examId);
        logger.info("list:{}",list);
        if(list.isEmpty()){
            return new ResultBoolean(false,null);
        }else{
            return new ResultBoolean(true,list);
        }
    }

    /**
     * 获取班级列表的方法
     * 该方法负责处理获取班级列表请求，包括根据教师ID获取班级列表
     *
     * @param teacherId 教师ID
     * @return 返回一个ResultBoolean对象，表示获取班级列表操作的成功或失败
     */
    @Override
    public ResultBoolean getClasses(String teacherId){
        List<Classes> classes=teacherMapper.getClasses(teacherId);
        return new ResultBoolean(true,classes);
    }

    /**
     * 获取学生列表的方法
     * 该方法负责处理获取学生列表请求，包括根据教师ID获取学生列表
     *
     * @param teacherId 教师ID
     * @return 返回一个ResultBoolean对象，表示获取学生列表操作的成功或失败
     */
    @Override
    public ResultBoolean getStudents(String teacherId){
        List<Students> students=teacherMapper.getStudents(teacherId);
        return new ResultBoolean(true,students);
    }

    @Override
    public ResultBoolean comment(RequestComment requestComment){
        int updateRows=teacherMapper.comment(
                requestComment.getExamId(),
                requestComment.getStudentId(),
                requestComment.getQuestionId(),
                requestComment.getQuestionTypeId(),
                requestComment.getComment());
        if(updateRows==0){
            return new ResultBoolean(false,"评论失败");
        }else{
            return new ResultBoolean(true,"评论成功");
        }
    }

    @Override
    public ResultBoolean getComment(RequestComment requestComment){
        String comment=teacherMapper.getComment(
                requestComment.getExamId(),
                requestComment.getStudentId(),
                requestComment.getQuestionId(),
                requestComment.getQuestionTypeId());
        if(comment==null){
            return new ResultBoolean(false,"获取评论失败");
        }else{
            return new ResultBoolean(true,comment);
        }
    }

    @Override
    public ResultBoolean changeScore(RequestChangeScore requestChangeScore){
        long getDiagnosisScore=questionBankDao.getDiagnosisScore(requestChangeScore.getQuestionTypeId(),requestChangeScore.getQuestionId());
        long getPrescriptionScore=questionBankDao.getPrescriptionScore(requestChangeScore.getQuestionTypeId(),requestChangeScore.getQuestionId());
        if(getDiagnosisScore<requestChangeScore.getDiagnosisScore()||getPrescriptionScore<requestChangeScore.getPrescriptionScore()){
            return new ResultBoolean(false,"分数设置不合理");
        }
        int updateRows=teacherMapper.changeScore(
                requestChangeScore.getExamId(),
                requestChangeScore.getStudentId(),
                requestChangeScore.getQuestionId(),
                requestChangeScore.getQuestionTypeId(),
                requestChangeScore.getDiagnosisScore(),
                requestChangeScore.getPrescriptionScore());
        if(updateRows<=0){
            return new ResultBoolean(false,"修改失败");
        }else{
            return new ResultBoolean(true,"修改成功");
        }
    }
}
