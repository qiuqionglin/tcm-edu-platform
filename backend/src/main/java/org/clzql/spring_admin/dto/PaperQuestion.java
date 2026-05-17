package org.clzql.spring_admin.dto;

import lombok.Data;
import org.clzql.spring_admin.entity.QuestionBank;

import java.util.List;

/**
 * 试卷题目类，用于表示试卷及其包含的题目
 */
@Data
public class PaperQuestion {

    private long paperId;
    private String paperName;
    private List<QuestionBank> questionBanks;

    /**
     * 获取试卷名称
     *
     * @return 试卷名称
     */
    public String getPaperName() {
        return paperName;
    }

    /**
     * 设置试卷名称
     *
     * @param paperName 试卷名称
     */
    public void setPaperName(String paperName) {
        this.paperName = paperName;
    }

    /**
     * 获取试卷ID
     *
     * @return 试卷ID
     */
    public long getPaperId() {
        return paperId;
    }

    /**
     * 设置试卷ID
     *
     * @param paperId 试卷ID
     */
    public void setPaperId(long paperId) {
        this.paperId = paperId;
    }

    /**
     * 获取题目列表
     *
     * @return 题目列表
     */
    public List<QuestionBank> getQuestionBanks() {
        return questionBanks;
    }

    /**
     * 设置题目列表
     *
     * @param questionBanks 题目列表
     */
    public void setQuestionBanks(List<QuestionBank> questionBanks) {
        this.questionBanks = questionBanks;
    }
}
