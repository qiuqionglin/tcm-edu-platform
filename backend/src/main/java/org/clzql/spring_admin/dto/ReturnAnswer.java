package org.clzql.spring_admin.dto;

import lombok.Data;

@Data
public class ReturnAnswer {
    private String studentId;
    private String studentName;
    private long questionId;
    private long questionTypeId;
    private String diagnosisAnswer;
    private String prescriptionAnswer;
    private long diagnosisScore;
    private long prescriptionScore;
    private long totalScore;
    private String teacherComment;
}
