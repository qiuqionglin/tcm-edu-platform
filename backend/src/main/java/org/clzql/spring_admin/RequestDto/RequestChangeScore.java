package org.clzql.spring_admin.RequestDto;

import lombok.Data;

@Data
public class RequestChangeScore {
    long examId;
    String studentId;
    long questionId;
    long questionTypeId;
    long diagnosisScore;
    long prescriptionScore;
}
