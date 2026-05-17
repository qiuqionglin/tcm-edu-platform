package org.clzql.spring_admin.RequestDto;

import lombok.Data;
import org.clzql.spring_admin.entity.Classes;
import org.clzql.spring_admin.entity.Students;

import java.sql.Timestamp;
import java.util.List;

@Data
public class RequestExam {
    private long examId;
    private String examName;
    private java.sql.Timestamp startTime;
    private java.sql.Timestamp endTime;
    private long paperId;
    private List<Classes> classes;
    private List<Students> students;
    private long status;
    private String creatorStaffId;

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public long getPaperId() {
        return paperId;
    }

    public void setPaperId(long paperId) {
        this.paperId = paperId;
    }

    public List<Classes> getClasses() {
        return classes;
    }

    public void setClasses(List<Classes> classes) {
        this.classes = classes;
    }

    public List<Students> getStudents() {
        return students;
    }

    public void setStudents(List<Students> students) {
        this.students = students;
    }

    public Timestamp getStartTime() {
        return startTime;
    }

    public void setStartTime(Timestamp startTime) {
        this.startTime = startTime;
    }

    public Timestamp getEndTime() {
        return endTime;
    }

    public void setEndTime(Timestamp endTime) {
        this.endTime = endTime;
    }
}