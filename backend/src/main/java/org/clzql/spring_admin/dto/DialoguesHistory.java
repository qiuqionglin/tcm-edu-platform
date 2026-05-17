package org.clzql.spring_admin.dto;

import lombok.Data;

/**
 * 对话历史记录类
 */
@Data
public class DialoguesHistory {

    private String question;

    private String answer;

    private String startTime;

    /**
     * 获取问题
     *
     * @return 问题
     */
    public String getQuestion() {
        return question;
    }

    /**
     * 设置问题
     *
     * @param question 问题
     */
    public void setQuestion(String question) {
        this.question = question;
    }

    /**
     * 获取答案
     *
     * @return 答案
     */
    public String getAnswer() {
        return answer;
    }

    /**
     * 设置答案
     *
     * @param answer 答案
     */
    public void setAnswer(String answer) {
        this.answer = answer;
    }

    /**
     * 获取开始时间
     *
     * @return 开始时间
     */
    public String getStartTime() {
        return startTime;
    }

    /**
     * 设置开始时间
     *
     * @param startTime 开始时间
     */
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
}
