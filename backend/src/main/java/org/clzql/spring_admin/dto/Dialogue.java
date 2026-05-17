package org.clzql.spring_admin.dto;

public class Dialogue {
    private String userId;      // 对应 student_id
    private int newDialogueId;  // 用于接收生成的主键

    // Getter 和 Setter
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getNewDialogueId() {
        return newDialogueId;
    }

    public void setNewDialogueId(int newDialogueId) {
        this.newDialogueId = newDialogueId;
    }
}

