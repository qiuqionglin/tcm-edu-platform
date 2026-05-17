package org.clzql.spring_admin.service;

import org.clzql.spring_admin.RequestDto.RequestChangeScore;
import org.clzql.spring_admin.RequestDto.RequestComment;
import org.clzql.spring_admin.RequestDto.RequestExam;
import org.clzql.spring_admin.RequestDto.RequestPaperQuestions;
import org.clzql.spring_admin.dto.ResultBoolean;

import java.util.List;

public interface TeacherService {
    /*
    增删改查试卷包含的题目
     */
    public ResultBoolean getPaperQuestions(long paperId);
    public ResultBoolean getPaperList(String CreatorId);
    public ResultBoolean createPaper(RequestPaperQuestions requestPaperQuestions);
    public ResultBoolean updatePaper(RequestPaperQuestions requestPaperQuestions);
    public ResultBoolean deletePaper(long paperId);
    public ResultBoolean getTest(long examId,String creatorStaffId);
    public ResultBoolean getAllTests(String creatorStaffId);
    public ResultBoolean getDraft(String creatorStaffId);
    public ResultBoolean getFinishedTest(String creatorStaffId);
    public ResultBoolean getUnfinishedTest(String creatorStaffId);
    public ResultBoolean createTest(RequestExam requestExam);
    public ResultBoolean updateTest(RequestExam requestExam);
    public ResultBoolean deleteTest(long examId);
    public ResultBoolean publish(long examId);
    public ResultBoolean getStatistics(long examId, List<Long> classId);
    public ResultBoolean getPersonalStatistics(long examId,String studentId);
    public ResultBoolean getClasses(String teacherId);
    public ResultBoolean getStudents(String teacherId);
    public ResultBoolean getInTestList(long examId);

    ResultBoolean comment(RequestComment requestComment);
    ResultBoolean getComment(RequestComment requestComment);
    ResultBoolean changeScore(RequestChangeScore requestChangeScore);
}
