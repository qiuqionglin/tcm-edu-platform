package org.clzql.spring_admin.service;

import org.clzql.spring_admin.dto.ExcelClassStudent;
import org.clzql.spring_admin.dto.ExcelTeacher;
import org.clzql.spring_admin.dto.ResultBoolean;
import org.clzql.spring_admin.entity.Students;
import org.clzql.spring_admin.entity.Teachers;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface AcademicStaffService {

        ResultBoolean  getClassList();

        ResultBoolean  getTeacherList();

        ResultBoolean addClassNotFile(String className, String teacherId, String subject, String semester);

        ResultBoolean updateClassInfo(long classId, String className, String teacherId, String subject, String semester);

        ResultBoolean deleteClass(long classId);

        ResultBoolean getStudentList(long classId);

        ResultBoolean getTeacherInfoList();

        ResultBoolean getStudentInfoList();

        ResultBoolean getMajorList();

        ResultBoolean addClassFile(String classId, String teacherId, String subject, String semester,List<ExcelClassStudent> list);

        ResultBoolean addTeacherFile(List<ExcelTeacher> list);
        ResultBoolean addStudentFile(List<ExcelClassStudent> list);
        ResultBoolean searchStudent(String studentID,String name);

        ResultBoolean findExistingStudents(List<Students> studentsFromExcel);
        ResultBoolean addStudent(String studentID,String name,long classId);
        ResultBoolean deleteStudent(String studentID,long classId);

        ResultBoolean addStudentAccount(Students students);
        ResultBoolean addTeacherAccount(Teachers teachers);
        ResultBoolean deleteAccount(String userType,String userId);

        ResultBoolean updateStudentAccount(Students students);
        ResultBoolean updateTeacherAccount(Teachers teachers);

}
