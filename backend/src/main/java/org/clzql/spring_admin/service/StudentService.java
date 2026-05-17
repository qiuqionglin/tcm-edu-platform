package org.clzql.spring_admin.service;

import jakarta.persistence.criteria.CriteriaBuilder;
import org.clzql.spring_admin.dto.Answer;
import org.clzql.spring_admin.dto.ResultBoolean;

import java.util.List;

public interface StudentService {

    // 获取用户相关的考试列表
    ResultBoolean getExamList(String userId);

    // 获取用户的已完成考试详情
    ResultBoolean getCompletedDetails(String userId, long examId);

    // 获取用户的未完成考试详情
    ResultBoolean getIncompletedDetails(String userId, long examId);

    // 获取特定考试的信息
    ResultBoolean getExamInfo(long examId);

    // 获取用户的考试结果
    ResultBoolean getExamResult(String userId, long examId);

    // 获取题库
    ResultBoolean getQuestionBank(String userId);

    // 获取特定类型的题库信息
    ResultBoolean getQuestionBankInfo(String userId, int questionTypeId);

    // 获取特定题目
    ResultBoolean getQuestion(String userId, int questionTypeId, int questionId);

    // 更新训练记录
    ResultBoolean updateTrainingRecord(String studentId, int questionTypeId, int questionId, String diagonsisAnswer, String prescriptionAnswer);

    // 获取用户的错题集
    ResultBoolean getWrongSet(String studentId);

    // 提交考试
    ResultBoolean submitExam(String userId, long examId, String startExamTime, String endExamTime, List<Answer> answerList);

    ResultBoolean submitTrainingRecord(String userId, int questionTypeId, int questionId, String diagonsisAnswer, String prescriptionAnswer);
    //智能分析
    ResultBoolean getComment(String userId, long examId);

    ResultBoolean deleteDialogues(String userId, Integer userType,Integer dialogueId);

    ResultBoolean changePassword(String userId, Integer userType, String  oldPassword, String newPassword);
}
