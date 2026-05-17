package org.clzql.spring_admin.dto;

import java.util.List;

import lombok.Data;
import org.clzql.spring_admin.entity.QuestionBank;

@Data
public class ExamInfo {

    private String paperId;
    private String paperName;
    private String totalScore;
    private String creatorId;

    // 以下字段未使用，已注释掉
    // private String questionID;
    // private String questionTypeID;
    // private String stem;
    // private String diagnosisAnswer;
    // private String prescriptionAnswer;
    // private int diagnosisScore;
    // private int prescriptionScore;

    /**
     * 试题库列表
     */
    private List<QuestionBank> questionBanks;

    public String getPaperId() {
        return paperId;
    }

    public void setPaperId(String paperId) {
        this.paperId = paperId;
    }

    public String getPaperName() {
        return paperName;
    }

    public void setPaperName(String paperName) {
        this.paperName = paperName;
    }

    public String getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(String totalScore) {
        this.totalScore = totalScore;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    public List<QuestionBank> getQuestionBanks() {
        return questionBanks;
    }

    public void setQuestionBanks(List<QuestionBank> questionBanks) {
        this.questionBanks = questionBanks;
    }
}
