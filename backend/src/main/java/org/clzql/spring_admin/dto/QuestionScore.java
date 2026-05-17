package org.clzql.spring_admin.dto;

public class QuestionScore {
    private int studentDiagnosisScore;
    private int studentPrescriptionScore;

    public QuestionScore(int studentDiagnosisScore, int studentPrescriptionScore) {
        this.studentDiagnosisScore = studentDiagnosisScore;
        this.studentPrescriptionScore = studentPrescriptionScore;
    }

    public int getStudentDiagnosisScore() {
        return studentDiagnosisScore;
    }

    public int getStudentPrescriptionScore() {
        return studentPrescriptionScore;
    }
}
