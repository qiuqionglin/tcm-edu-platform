package org.clzql.spring_admin.dto;

import java.util.Map;

public class ChatExamMessage {

    private Integer questionId;
    private Integer questionTypeId;
    private String description;
    private Map<String, Object> studentAnswer;
    private Map<String, Object> correctAnswer;
    private Map<String, Object> score;

    // Getters and Setters

    public Integer getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Integer questionId) {
        this.questionId = questionId;
    }

    public Integer getQuestionTypeId() {
        return questionTypeId;
    }

    public void setQuestionTypeId(Integer questionTypeId) {
        this.questionTypeId = questionTypeId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Map<String, Object> getStudentAnswer() {
        return studentAnswer;
    }

    public void setStudentAnswer(Map<String, Object> studentAnswer) {
        this.studentAnswer = studentAnswer;
    }

    public Map<String, Object> getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(Map<String, Object> correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public Map<String, Object> getScore() {
        return score;
    }

    public void setScore(Map<String, Object> score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return "ChatExamMessage{" +
                "questionId=" + questionId +
                ", questionTypeId=" + questionTypeId +
                ", description='" + description + '\'' +
                ", studentAnswer=" + studentAnswer +
                ", correctAnswer=" + correctAnswer +
                ", score=" + score +
                '}';
    }
}

