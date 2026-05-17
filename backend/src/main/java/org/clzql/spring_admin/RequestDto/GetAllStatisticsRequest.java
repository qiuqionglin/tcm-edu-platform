package org.clzql.spring_admin.RequestDto;

import lombok.Data;
import java.util.List;

@Data
public class GetAllStatisticsRequest {
    private long examId;
    private List<Long> classId;

}