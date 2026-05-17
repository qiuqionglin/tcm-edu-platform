package org.clzql.spring_admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.clzql.spring_admin.entity.QuestionBank;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
public class ReturnPaper {
    private long paperId;
    private String paperName;
    private long totalScore;
    private List<QuestionBank> questionBankList;

    public ReturnPaper() {
        this.questionBankList = new ArrayList<>();
    }

    public void addQuestionBank(QuestionBank questionBank) {
        if (this.questionBankList == null) {
            this.questionBankList = new ArrayList<>();
        }
        this.questionBankList.add(questionBank);
    }
}
