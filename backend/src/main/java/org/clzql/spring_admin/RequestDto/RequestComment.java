package org.clzql.spring_admin.RequestDto;

import lombok.Data;

@Data
public class RequestComment {
    long examId;
    String studentId;
    long questionId;
    long questionTypeId;
    String comment;
}
