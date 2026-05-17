package org.clzql.spring_admin.RequestDto;

import lombok.Data;
import org.clzql.spring_admin.dto.questionBankPk;
import org.clzql.spring_admin.entity.QuestionBank;


import java.util.List;

@Data
public class RequestPaperQuestions {
    private long paperId;
    private String paperName;
    String totalScore;
    private List<questionBankPk> questions;
    private List<QuestionBank> questionBankList;
    private String creatorId;

}
