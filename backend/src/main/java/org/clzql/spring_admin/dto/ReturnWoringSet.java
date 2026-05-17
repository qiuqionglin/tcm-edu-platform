package org.clzql.spring_admin.dto;

import lombok.Data;

@Data
public class ReturnWoringSet {
    private int questionTypeId;
    private int questionId;
    private String diagnosisAnswer;
    private String prescriptionAnswer;
    private int diagnosisScore;
    private int prescriptionScore;
    private String stem;
    private String rightDiagnosisAnswer;
    private String rightPrescriptionAnswer;
    private int rightDiagnosisScore;
    private int rightPrescriptionScore;


}

