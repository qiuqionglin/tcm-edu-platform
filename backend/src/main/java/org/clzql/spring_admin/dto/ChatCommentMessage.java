package org.clzql.spring_admin.dto;

public class ChatCommentMessage {
    private String questionTypeName;
    private String questionDetail;
    private String studentDiagnosisAnswer;
    private String studentPrescriptionAnswer;
    private String correctDiagnosisAnswer;
    private String correctPrescriptionAnswer;
    private int studentTotalScore;
    private int correctTotalScore;
    private int studentDiagnosisScore;
    private int studentPrescriptionScore;
    private int correctDiagnosisScore;
    private int correctPrescriptionScore;

    // Getter 和 Setter 方法
    public String getQuestionTypeName() {
        return questionTypeName;
    }

    public void setQuestionTypeName(String questionTypeName) {
        this.questionTypeName = questionTypeName;
    }

    public String getQuestionDetail() {
        return questionDetail;
    }

    public void setQuestionDetail(String questionDetail) {
        this.questionDetail = questionDetail;
    }

    public String getStudentDiagnosisAnswer() {
        return studentDiagnosisAnswer;
    }

    public void setStudentDiagnosisAnswer(String studentDiagnosisAnswer) {
        this.studentDiagnosisAnswer = studentDiagnosisAnswer;
    }

    public String getStudentPrescriptionAnswer() {
        return studentPrescriptionAnswer;
    }

    public void setStudentPrescriptionAnswer(String studentPrescriptionAnswer) {
        this.studentPrescriptionAnswer = studentPrescriptionAnswer;
    }

    public String getCorrectDiagnosisAnswer() {
        return correctDiagnosisAnswer;
    }

    public void setCorrectDiagnosisAnswer(String correctDiagnosisAnswer) {
        this.correctDiagnosisAnswer = correctDiagnosisAnswer;
    }

    public String getCorrectPrescriptionAnswer() {
        return correctPrescriptionAnswer;
    }

    public void setCorrectPrescriptionAnswer(String correctPrescriptionAnswer) {
        this.correctPrescriptionAnswer = correctPrescriptionAnswer;
    }

    public int getStudentTotalScore() {
        return studentTotalScore;
    }

    public void setStudentTotalScore(int studentTotalScore) {
        this.studentTotalScore = studentTotalScore;
    }

    public int getCorrectTotalScore() {
        return correctTotalScore;
    }

    public void setCorrectTotalScore(int correctTotalScore) {
        this.correctTotalScore = correctTotalScore;
    }

    public int getStudentDiagnosisScore() {
        return studentDiagnosisScore;
    }

    public void setStudentDiagnosisScore(int studentDiagnosisScore) {
        this.studentDiagnosisScore = studentDiagnosisScore;
    }

    public int getStudentPrescriptionScore() {
        return studentPrescriptionScore;
    }

    public void setStudentPrescriptionScore(int studentPrescriptionScore) {
        this.studentPrescriptionScore = studentPrescriptionScore;
    }

    public int getCorrectDiagnosisScore() {
        return correctDiagnosisScore;
    }

    public void setCorrectDiagnosisScore(int correctDiagnosisScore) {
        this.correctDiagnosisScore = correctDiagnosisScore;
    }

    public int getCorrectPrescriptionScore() {
        return correctPrescriptionScore;
    }

    public void setCorrectPrescriptionScore(int correctPrescriptionScore) {
        this.correctPrescriptionScore = correctPrescriptionScore;
    }

    @Override
    public String toString() {
        return "ChatCommentMessage{" +
                "questionTypeName='" + questionTypeName + '\'' +
                ", questionDetail='" + questionDetail + '\'' +
                ", studentDiagnosisAnswer='" + studentDiagnosisAnswer + '\'' +
                ", studentPrescriptionAnswer='" + studentPrescriptionAnswer + '\'' +
                ", correctDiagnosisAnswer='" + correctDiagnosisAnswer + '\'' +
                ", correctPrescriptionAnswer='" + correctPrescriptionAnswer + '\'' +
                ", studentTotalScore=" + studentTotalScore +
                ", correctTotalScore=" + correctTotalScore +
                ", studentDiagnosisScore=" + studentDiagnosisScore +
                ", studentPrescriptionScore=" + studentPrescriptionScore +
                ", correctDiagnosisScore=" + correctDiagnosisScore +
                ", correctPrescriptionScore=" + correctPrescriptionScore +
                '}';
    }
}
