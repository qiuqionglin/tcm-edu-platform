package org.clzql.spring_admin.RequestDto;

import lombok.Data;

@Data
public class RequestQuestionBank {
    private long oldQuestionTypeId;
    private long oldQuestionId;
    private String questionTypeName;
    private String stem;
    private String diagnosisAnswer;
    private String prescriptionAnswer;
    private long diagnosisScore;
    private long prescriptionScore;
    private long score;
    private long isEnabled;


}