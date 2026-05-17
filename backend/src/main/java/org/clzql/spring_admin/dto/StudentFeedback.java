package org.clzql.spring_admin.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class StudentFeedback {

    private String comment; // 评论

    @JsonProperty("masteryOfQuestionBank")
    private List<QuestionBank> masteryOfQuestionBank; // 题库掌握情况

    // Getter 和 Setter 方法
    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public List<QuestionBank> getMasteryOfQuestionBank() {
        return masteryOfQuestionBank;
    }

    public void setMasteryOfQuestionBank(List<QuestionBank> masteryOfQuestionBank) {
        this.masteryOfQuestionBank = masteryOfQuestionBank;
    }

    // 内部类表示 masteryOfQuestionBank 数组中的每一个对象
    public static class QuestionBank {
        private String questionTypeName; // 题库类型名称
        private int percent; // 掌握百分比

        // Getter 和 Setter 方法
        public String getQuestionTypeName() {
            return questionTypeName;
        }

        public void setQuestionTypeName(String questionTypeName) {
            this.questionTypeName = questionTypeName;
        }

        public int getPercent() {
            return percent;
        }

        public void setPercent(int percent) {
            this.percent = percent;
        }
    }
}
