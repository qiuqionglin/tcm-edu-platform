package org.clzql.spring_admin.service.impl;


import lombok.extern.slf4j.Slf4j;
import org.clzql.spring_admin.exception.DatabaseConnectionException;
import org.clzql.spring_admin.dto.ExcelClassStudent;
import org.clzql.spring_admin.dto.ExcelTeacher;
import org.clzql.spring_admin.entity.Classes;
import org.clzql.spring_admin.dto.ResultBoolean;
import org.clzql.spring_admin.entity.Students;
import org.clzql.spring_admin.entity.Teachers;
import org.clzql.spring_admin.mapper.AcademicStaffMapper;
import org.clzql.spring_admin.service.AcademicStaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class AcademicStaffServiceImpl implements AcademicStaffService {
    @Autowired
    private AcademicStaffMapper academicStaffMapper;
    @Override
   public ResultBoolean  getClassList(){
        try {
            // 从数据库获取班级信息列表
            List<Classes> classList = academicStaffMapper.findAll();
            if (classList.isEmpty()) {
                return new ResultBoolean(false, null);
            }
            log.info("你好");
            return new ResultBoolean(true, classList);
        } catch (Exception e) {
            return new ResultBoolean(false, "获取班级信息失败");
        }

    }

    @Override
    public ResultBoolean updateClassInfo(long classId,String className,String teacherId,String subject,String semester){
        try {
            // 获取班级信息
            Classes existingClass = academicStaffMapper.findByClassId(classId);
            if (existingClass == null) {
                System.out.println("班级信息未找到");
                return new ResultBoolean(false, "班级信息未找到");
            }
           //System.out.println("获取到的班级信息: " + existingClass);
            // 更新班级信息
            existingClass.setClassName(className);
            existingClass.setTeacherId(teacherId);
            existingClass.setSubject(subject);
            existingClass.setSemester(semester);
            //System.out.println("更新后的班级信息: " + existingClass);
            academicStaffMapper.save(existingClass);  // 保存更新后的班级信息
            List<Classes> list = academicStaffMapper.findAll();
            return new ResultBoolean(true, list);
        }
        catch (Exception e) {
            System.out.println("修改班级信息失败");
            return new ResultBoolean(false, "修改班级信息失败");
        }
    };
    /*
    删除班级
     */
    @Override
    public ResultBoolean deleteClass(long classId){
        try {
            // 获取班级信息
            Classes existingClass = academicStaffMapper.findByClassId(classId);
            if (existingClass == null) {
                System.out.println("班级信息未找到");
                return new ResultBoolean(false, "班级信息未找到");
            }

            // 删除班级信息
            academicStaffMapper.deleteClass(classId);
            return new ResultBoolean(true, "班级信息删除成功");
        } catch (Exception e) {
            System.out.println("删除班级信息失败");
        }
        return new ResultBoolean(false, "删除班级信息失败");
    }
    /*
    获取班级学生信息
     */
    public ResultBoolean getStudentList(long classId){
        try {
            // 从数据库获取学生信息列表
            List<Map<String,Object>> studentList = academicStaffMapper.getStudentList(classId);
            if (studentList.isEmpty()) {
                return new ResultBoolean(false, null);
            }
//            for(Map<String, Object> student : studentList){
//                LocalDate enrollmentDate = (LocalDate) student.get("enrollmentYear");
//                int enrollmentYear = enrollmentDate.getYear();
//                student.put("enrollmentYear", enrollmentYear);
//            }

            return new ResultBoolean(true, studentList);
        } catch (Exception e) {
            log.error("发生异常,获取班级学生信息失败: {}", e.getMessage(), e);
            return new ResultBoolean(false, "获取学生信息失败");
        }
    }

    @Override
    public ResultBoolean searchStudent(String studentId,String name){
        try {
            // 根据学生ID或姓名搜索学生
            List<Students> students = new ArrayList<>();
            if (studentId != null && !studentId.isEmpty()) {
                Students studentByID = academicStaffMapper.findByStudentId(studentId);
                if (studentByID != null) {
                    students.add(studentByID);
                }
            }
            if (name != null && !name.isEmpty()) {
                List<Students> studentsByName = academicStaffMapper.findByNameContainingIgnoreCase(name);
                students.addAll(studentsByName);
            }

            if (students.isEmpty()) {
                return new ResultBoolean(false, "没有找到学生");
            }

            return new ResultBoolean(true, students);
        } catch (Exception e) {
            return new ResultBoolean(false, "搜索学生失败");
        }
    }

    @Override
    public ResultBoolean findExistingStudents(List<Students> studentsFromExcel) {
        try {
            List<Students> existingStudents = new ArrayList<>();
            for (Students student : studentsFromExcel) {
                Students existingStudent = academicStaffMapper.findByStudentId(student.getStudentId());
                if (existingStudent != null) {
                    existingStudents.add(existingStudent);
                }
            }
            return new ResultBoolean(true, existingStudents);
        } catch (Exception e) {
            return new ResultBoolean(false, "查找已存在的学生失败");
        }
    }

    /*
    获取所有老师信息
     */
    public ResultBoolean  getTeacherList(){
        try {
            // 从数据库获取老师信息列表
            List<Map<String, Object>> teacherList = academicStaffMapper.getTeacherList();
            if (teacherList.isEmpty()) {
                return new ResultBoolean(false, null);
            }
            return new ResultBoolean(true, teacherList);
        } catch (Exception e) {
            return new ResultBoolean(false, "获取老师信息失败");
        }
    }
    @Override
    public ResultBoolean addClassNotFile(String className,String teacherId,String subject,String semester){
        long classId = academicStaffMapper.getMaxClassId();
        if(classId==0){
            classId=1;
        }else{
            classId+=1;
        }
        int flag =academicStaffMapper.addClassNotFile(className,teacherId,subject,semester,classId);
        if(flag==1){
            try {
                // 从数据库获取班级信息列表
                List<Classes> classList = academicStaffMapper.findAll();
                if (classList.isEmpty()) {
                    return new ResultBoolean(false, null);
                }
                log.info("你好");
                return new ResultBoolean(true, classList);
            } catch (Exception e) {
                return new ResultBoolean(false, "获取班级信息失败");
            }
        }else{
            return new ResultBoolean(false,"添加失败");
        }
    }

    /*
    获取专业信息
     */
    @Override
    public ResultBoolean getMajorList(){
        try {
            // 从数据库获取专业信息列表
            List<Map<String, Object>> majorList = academicStaffMapper.getMajorList();
            if (majorList.isEmpty()) {
                return new ResultBoolean(false, null);
            }
            return new ResultBoolean(true, majorList);
        } catch (Exception e) {
            return new ResultBoolean(false, "获取专业信息失败");
        }
    }
    @Override
    public ResultBoolean getTeacherInfoList(){
        try {
            // 从数据库获取老师信息列表
            List<Map<String, Object>> teacherList = academicStaffMapper.getTeacherInfoList();
            if (teacherList.isEmpty()) {
                return new ResultBoolean(false, null);
            }
            return new ResultBoolean(true, teacherList);
        } catch (Exception e) {
            return new ResultBoolean(false, "获取老师信息失败");
        }

    }

    @Override
    public ResultBoolean getStudentInfoList(){
        try {
            // 从数据库获取学生信息列表
            List<Students> studentList = academicStaffMapper.getStudentInfoList();
            if (studentList.isEmpty()) {
                return new ResultBoolean(false, null);
            }
            return new ResultBoolean(true, studentList);
        } catch (Exception e) {
            return new ResultBoolean(false, "获取学生信息失败");
        }
    }



    /*
    批量导入学生班级信息
     */
    @Override
    public ResultBoolean addClassFile(String className, String teacherId, String subject, String semester,List<ExcelClassStudent> list){
        long classId=academicStaffMapper.getMaxClassId();
        if(classId==0){
            classId=1;
        }else{
            classId+=1;
        }
        int flag=academicStaffMapper.addClassNotFile(className,teacherId,subject,semester,classId);
        if(flag>=1){
            for(ExcelClassStudent excelClassStudent:list){
                academicStaffMapper.addStudent(excelClassStudent.getStudentId(),classId);
            }
            List<Classes> classList=academicStaffMapper.findAll();
            return new ResultBoolean(true, classList);

        }else{
            return new ResultBoolean(false, "添加失败");
        }
    }
    @Override
    public ResultBoolean addTeacherFile(List<ExcelTeacher> list) {
        try {
            int count=0;
            List<ExcelTeacher> excelTeacherList = new ArrayList<>();
            for (ExcelTeacher excelTeacher : list) {
                count++;
                String teacherId = validateAndSanitize(excelTeacher.getTeacherId());
                String name = validateAndSanitize(excelTeacher.getName());
                String contact = validateAndSanitize(excelTeacher.getContact());
                String password = validateAndSanitize(excelTeacher.getPassword());
                String gender = validateAndSanitize(excelTeacher.getGender());
                String birthDateStr = validateAndSanitize(excelTeacher.getBirthDate().toString());
                String majorIdStr = validateAndSanitize(excelTeacher.getMajorId());
                String avatarPath = validateAndSanitize(excelTeacher.getAvatarPath());
                if(!StringUtils.hasText(teacherId) || !StringUtils.hasText(name) ||
                        !StringUtils.hasText(gender) || !StringUtils.hasText(birthDateStr)
                || !StringUtils.hasText(majorIdStr)){
                    return new ResultBoolean(false, "第"+count+"行老师学工号为空");
                }
                System.out.println(teacherId);
                System.out.println(name);
                System.out.println(contact);
                System.out.println(password);
                System.out.println(gender);
                System.out.println(birthDateStr);
                System.out.println(majorIdStr);
                System.out.println(avatarPath);

                long majorId = 0L;
                if (majorIdStr != null && !majorIdStr.isEmpty()) {
                    try {
                        majorId = Long.parseLong(majorIdStr);
                    } catch (NumberFormatException e) {
                        log.warn("Invalid major ID format: {}", majorIdStr);
                    }
                }
                ExcelTeacher teacher = new ExcelTeacher();
                teacher.setTeacherId(teacherId);
                teacher.setName(name);
                teacher.setContact(contact);
                teacher.setPassword(password);
                teacher.setGender(gender);
                teacher.setBirthDate(excelTeacher.getBirthDate()
                );
                teacher.setMajorId(String.valueOf(majorId));
                teacher.setAvatarPath(avatarPath);

                excelTeacherList.add(teacher);
            }
            int result = academicStaffMapper.addTeacherFile(excelTeacherList);
            if(result<=0) return new ResultBoolean(false, "添加失败");
            List<Map<String, Object>> lists = academicStaffMapper.getTeacherInfoList();
            log.info("成功", list.size());
            return new ResultBoolean(true, lists);
        } catch (DatabaseConnectionException e) {
            log.error("失败: {}", e.getMessage(), e);
            return new ResultBoolean(false, "失败添加教师: " + e.getMessage()+"请检查数据是否正确");
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultBoolean(false, "请检查excel表字段，添加教师失败");
        }
    }

    private String validateAndSanitize(String input) {
        if (input == null) {
            return "";
        }else{
            return input;
        }
    }
    @Override
    public ResultBoolean addStudentFile(List<ExcelClassStudent> list) {
        try {
            List<ExcelClassStudent> excelStudentList = new ArrayList<>();
            int count = 0;
            for (ExcelClassStudent excelClassStudent : list) {
                count++;
                String studentId = validateAndSanitize(excelClassStudent.getStudentId());
                String name = validateAndSanitize(excelClassStudent.getName());
                String contact = validateAndSanitize(excelClassStudent.getContact());
                String password = validateAndSanitize(excelClassStudent.getPassword());
                String gender = validateAndSanitize(excelClassStudent.getGender());
                String birthDateStr = validateAndSanitize(String.valueOf(excelClassStudent.getBirthDate()));
                String majorIdStr = validateAndSanitize(excelClassStudent.getMajorId());
                String enrollmentYear = validateAndSanitize(excelClassStudent.getEnrollmentYear().toString());
                String avatarPath = validateAndSanitize(excelClassStudent.getAvatarPath());

                // 将 birthDateStr 转换为 java.sql.Date
                java.sql.Date birthDate = null;
                if (birthDateStr != null && !birthDateStr.isEmpty()) {
                    try {
                        birthDate = java.sql.Date.valueOf(birthDateStr);
                    } catch (IllegalArgumentException e) {
                        log.warn("无效的出生日期格式: {}", birthDateStr);
                    }
                }

                // 将 majorIdStr 转换为 long
                long majorId = 0L;
                if (majorIdStr != null && !majorIdStr.isEmpty()) {
                    try {
                        majorId = Long.parseLong(majorIdStr);
                    } catch (NumberFormatException e) {
                        log.warn("无效的专业ID格式: {}", majorIdStr);
                    }
                }
                if(!StringUtils.hasText(studentId) || !StringUtils.hasText(name) ||
                !StringUtils.hasText(gender) || !StringUtils.hasText(birthDateStr)
                || !StringUtils.hasText(majorIdStr)){
                    return new ResultBoolean(false, "第"+count+"行学生信息错误");
                }

                ExcelClassStudent student = new ExcelClassStudent();
                student.setStudentId(studentId);
                student.setName(name);
                student.setContact(contact);
                student.setPassword(password);
                student.setGender(gender);
                student.setBirthDate(birthDate); // 使用转换后的 birthDate
                student.setMajorId(String.valueOf(majorId)); // 使用转换后的 majorId
                student.setEnrollmentYear(excelClassStudent.getEnrollmentYear());
                student.setAvatarPath(avatarPath);
                excelStudentList.add(student);
            }
            int result = academicStaffMapper.addStudentFile(excelStudentList);
            if(result<=0) return new ResultBoolean(false, "添加失败");
            log.info("成功添加 {} 条学生记录", list.size());
            return new ResultBoolean(true, "添加成功");
        } catch (Exception e) {
            log.error("添加学生记录失败: {}", e.getMessage(), e);
            return new ResultBoolean(false, "添加失败: " + e.getMessage());
        }
    }

    @Override
    public ResultBoolean addStudent(String studentId,String name,long classId){
        try {
            String idName=academicStaffMapper.getStudentNameByStudentId(studentId);
            if(idName.equals(name)) {
                int flag1 = academicStaffMapper.findStudentInClass(studentId, classId);
                if (flag1 < 1) {
                    int flag = academicStaffMapper.addStudent(studentId, classId);
                    Students students = academicStaffMapper.findByStudentId(studentId);
                    students.setMajorName(academicStaffMapper.getMajorNameByMajorId(students.getMajorId()));
                    if (flag >= 1) {
                        return new ResultBoolean(true, students);
                    } else {
                        return new ResultBoolean(false, "添加失败");
                    }
                }
                else{
                    return new ResultBoolean(false, "该学生已存在于该班级中，无法添加");
                }
            }
            else{
                return new ResultBoolean(false, "学生ID与学生姓名不匹配，请检查数据是否正确");
            }
        }
        catch (Exception e){
            return new ResultBoolean(false, "添加失败");
        }
    }

    @Override
    public ResultBoolean deleteStudent(String studentId,long classId){
        try {
            int flag=academicStaffMapper.deleteStudent(studentId,classId);
            if(flag>=1){
                return new ResultBoolean(true, "删除成功");
            }else{
                return new ResultBoolean(false, "删除失败");
            }
        }
        catch (Exception e){
            return new ResultBoolean(false, "删除失败");
        }
    }

    @Override
    public ResultBoolean addStudentAccount(Students students){
        Long majorID=academicStaffMapper.getMajorIdByMajorName(students.getMajorName());
        if (majorID == null) {
            // 处理未找到专业的情况，例如抛出异常或设置默认值
            throw new RuntimeException("未找到专业名称对应的 ID");
        }
        students.setMajorId(majorID);
        if(Objects.equals(students.getPassword(), "") || students.getPassword()==null){
            students.setPassword("demo_password");
        }
        if(Objects.equals(students.getAvatarPath(), "") || students.getAvatarPath()==null){
            students.setAvatarPath("/images/default-avatar.png");
        }
        int flag=academicStaffMapper.addStudentAccount(students);
        List<Students> list=academicStaffMapper.getStudentInfoList();

        if(flag>=1){
            return new ResultBoolean(true, list);
        }else{
            return new ResultBoolean(false, "添加失败");
        }
    }

    @Override
    public ResultBoolean addTeacherAccount(Teachers teachers){
        Long majorID=academicStaffMapper.getMajorIdByMajorName(teachers.getMajorName());
        if (majorID == null) {
            // 处理未找到专业的情况，例如抛出异常或设置默认值
            throw new RuntimeException("未找到专业名称对应的 ID");
        }
        teachers.setMajorId(majorID);
        if(Objects.equals(teachers.getPassword(), "") || teachers.getPassword()==null){
            teachers.setPassword("demo_password");
        }
        if(Objects.equals(teachers.getAvatarPath(), "") || teachers.getAvatarPath()==null){
            teachers.setAvatarPath("/images/default-avatar.png");
        }
        int flag=academicStaffMapper.addTeacherAccount(teachers);
        List< Map<String,Object>> list=academicStaffMapper.getTeacherInfoList();
        if(flag>=1){
            return new ResultBoolean(true, list);
        }else{
            return new ResultBoolean(false, "添加失败");
        }
    }

    @Override
    public ResultBoolean deleteAccount(String userType,String userId){
        if(userType.equals("学生")){
            int flag=academicStaffMapper.deleteStudentAccount(userId);
            if(flag>=1){
                return new ResultBoolean(true, "删除学生成功");
            }else{
                return new ResultBoolean(false, "删除学生失败");
            }
        }else if(userType.equals("教师")){
            int flag=academicStaffMapper.deleteTeacherAccount(userId);
            if(flag>=1){
                return new ResultBoolean(true, "删除教师成功");
            }else{
                return new ResultBoolean(false, "删除教师失败");
            }
        }
        return new ResultBoolean(false, "不存在该种身份");
    }

    @Override
    public ResultBoolean updateStudentAccount(Students students){
        Long majorID=academicStaffMapper.getMajorIdByMajorName(students.getMajorName());
        if (majorID == null) {
            // 处理未找到专业的情况，例如抛出异常或设置默认值
            throw new RuntimeException("未找到专业名称对应的 ID");
        }
        students.setMajorId(majorID);
        int flag=academicStaffMapper.updateStudentAccount(students);
        if(flag>=1){
            students.setMajorName(academicStaffMapper.getMajorNameByMajorId(students.getMajorId()));
            return new ResultBoolean(true, students);
        }
        return new ResultBoolean(false, "修改失败");
    }

    @Override
    public ResultBoolean updateTeacherAccount(Teachers teachers){
        Long majorID=academicStaffMapper.getMajorIdByMajorName(teachers.getMajorName());
        if (majorID == null) {
            // 处理未找到专业的情况，例如抛出异常或设置默认值
            log.error("未找到专业名称对应的 ID");
            throw new RuntimeException("未找到专业名称对应的 ID");
        }
        teachers.setMajorId(majorID);
        int flag=academicStaffMapper.updateTeacherAccount(teachers);
       if(flag>=1){
           teachers.setMajorName(academicStaffMapper.getMajorNameByMajorId(teachers.getMajorId()));
           return new ResultBoolean(true, teachers);
       }else{
           return new ResultBoolean(false, "修改失败");
       }
    }


}
