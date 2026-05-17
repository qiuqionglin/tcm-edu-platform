package org.clzql.spring_admin.mapper;

import org.apache.ibatis.annotations.*;
import org.clzql.spring_admin.dto.ExcelClassStudent;
import org.clzql.spring_admin.dto.ExcelTeacher;
import org.clzql.spring_admin.entity.AcademicStaff;
import org.clzql.spring_admin.entity.Classes;
import org.clzql.spring_admin.entity.Students;
import org.clzql.spring_admin.entity.Teachers;
import org.hibernate.annotations.DynamicInsert;

import java.util.List;
import java.util.Map;

@Mapper
public interface AcademicStaffMapper {

    @Select("select class_id,class_name,classes.teacher_id,teachers.name,semester,subject from classes join teachers on classes.teacher_id = teachers.teacher_id ")
    @Results(id="classListResultMap", value={
            @Result(column="class_id", property="classId", id=true),
            @Result(column="class_name", property="className"),
            @Result(column="teacher_id", property="teacherId"),
            @Result(column="semester", property="semester"),
            @Result(column="subject", property="subject"),
            @Result(column="name", property="teacherName"),
    })
    public List<Classes> findAll();

    /*
    获取所有老师
     */
    @Select("select teacher_id,name from teachers")
    @Results(id="TeacherListResultMap", value={
            @Result(column="teacher_id", property="teacherId", id=true),
            @Result(column="name", property="name"),
    })
    public List<Map<String,Object>> getTeacherList();

    /*
新建班级无文件
 */
    @Insert("INSERT INTO classes (class_name, teacher_id, subject, semester,class_id) " +
            "VALUES (#{className}, #{teacherId}, #{subject}, #{semester},#{classId})")
    int addClassNotFile(String className, String teacherId, String subject, String semester,long classId);




    @Select("select * from classes where class_id = #{classId}")
     Classes findByClassId(long classId);


    @Update("update classes set class_name = #{className}, teacher_id = #{teacherId}, subject = #{subject},semester = #{semester} where class_id = #{classId}")
     int save(Classes classes);

    /*
    删除班级
     */
    @Delete("delete from classes where class_id = #{classId}")
    int deleteClass(long classId);

    /*
    获取班级学生信息
     */
    @Select("select student_compositions.student_id,name,gender,birth_date,contact,CAST(enrollment_year as CHAR ) as enrollment_year, majors.major_id,avatar_path,major_name " +
            "from students join clzql.student_compositions on students.student_id = student_compositions.student_id " +
            "join clzql.majors on students.major_id = majors.major_id" +
            " where class_id = #{classId}")
    @Results(id="StudentListResultMap", value={
            @Result(column="student_id", property="studentId", id=true),
            @Result(column="name", property="name"),
            @Result(column="gender", property="gender"),
            @Result(column="birth_date", property="birthDate"),
            @Result(column="contact", property="contact"),
            @Result(column="enrollment_year", property="enrollmentYear"),
            @Result(column="major_id", property="majorId"),
            @Result(column="avatar_path", property="avatarPath"),
            @Result(column="major_name", property="majorName"),
    })
    List<Map<String,Object>> getStudentList(long classId);


    /*
    获取专业信息
     */
    @Select("select major_id,major_name from majors")
    @Results(id="MajorListResultMap", value={
            @Result(column="major_id", property="majorId", id=true),
            @Result(column="major_name", property="majorName"),
    })
    List<Map<String,Object>> getMajorList();

    /*
    获取所有老师信息
    */
    @Select("select teacher_id, name, contact, password, gender, birth_date, majors.major_id, avatar_path,major_name from teachers join majors on teachers.major_id = majors.major_id order by teacher_id asc")
    @Results(value = {
            @Result(property = "teacher_id", column = "teacher_id"),
            @Result(property = "name", column = "name"),
            @Result(property = "contact", column = "contact"),
            @Result(property = "password", column = "password"),
            @Result(property = "gender", column = "gender"),
            @Result(property = "birth_date", column = "birth_date"),
            @Result(property = "major_id", column = "major_id"),
            @Result(property = "avatar_path", column = "avatar_path"),
            @Result(property = "majorName", column = "major_name")
    })
    List<Map<String, Object>> getTeacherInfoList();

    /*
    获取所有学生信息
     */

    @Select("SELECT student_id, name, gender, birth_date, contact,CAST(enrollment_year AS CHAR) AS enrollment_year, majors.major_id, avatar_path, password, majors.major_name " +
            "FROM students " +
            "JOIN majors ON students.major_id = majors.major_id " +
            "ORDER BY student_id ASC")
    @Results(id="StudentInfoListResultMap", value={
            @Result(column="student_id", property="studentId", id=true),
            @Result(column="name", property="name"),
            @Result(column="gender", property="gender"),
            @Result(column="birth_date", property="birthDate"),
            @Result(column="contact", property="contact"),
            @Result(column="enrollment_year", property="enrollmentYear"),  // 确保这里使用别名
            @Result(column="major_id", property="majorId"),
            @Result(column="avatar_path", property="avatarPath"),
            @Result(column="password", property="password"),
            @Result(column="major_name", property="majorName")
    })
    List<Students> getStudentInfoList();



    // 根据学生Id查询学生
    @Select("select * from students where student_id = #{studentId}")
    Students findByStudentId(String studentId);

    // 根据学生姓名进行模糊搜索
    @Select("select * from students where students.name like concat('%',#{name},'%')")
    List<Students> findByNameContainingIgnoreCase(String name);

    /*

     */
    @Select("select * from academic_staff where account=#{Id}")
    @Results(
            value = {
                    @Result(column = "account", property = "account"),
                    @Result(column = "name", property = "name"),
                    @Result(column = "contact", property = "contact"),
                    @Result(column = "password", property = "password"),
                    @Result(column = "gender", property = "gender"),
                    @Result(column = "birth_date", property = "birthDate"),
                    @Result(column = "major_id", property = "majorId"),
                    @Result(column = "avatar_path", property = "avatarPath")
            }
    )
    AcademicStaff getInfoByAcademicStaff(String Id);

    @Insert("insert into student_compositions(student_id, class_id) " +
            "values(#{studentId}, #{classId})")
    int addStudent(@Param("studentId") String studentId, @Param("classId") long classId);

    // 插入新班级并返回插入结果
    @Insert("INSERT INTO classes (class_name, teacher_id, subject, semester, class_id) VALUES (#{className}, #{teacherId}, #{subject}, #{semester}, #{classId})")
    int insertAndGetClassId(
            @Param("className") String className,
            @Param("teacherId") String teacherId,
            @Param("subject") String subject,
            @Param("semester") String semester,
            @Param("classId") long classId
    );

    // 获取最大的 class_id
    @Select("SELECT COALESCE(MAX(class_id), 0) FROM classes")
    long getMaxClassId();

    /*
批量插入学生信息
*/
    @Insert("<script>" +
            "INSERT INTO student_compositions (student_id, class_id) VALUES " +
            "<foreach item='studentId' collection='studentIds' separator=','>" +
            "  (#{studentId}, #{classId})" +
            "</foreach>" +
            "</script>")
     int batchAddStudents(@Param("classId") long classId, @Param("studentIds") List<String> studentIds);

    @Delete("delete from student_compositions " +
            "where student_id = #{studentId} and class_id = #{classId}")
    int deleteStudent(@Param("studentId") String studentId, @Param("classId") long classId);


    @Insert("insert into students (student_id, name, contact, password, gender, birth_date, major_id, enrollment_year,avatar_path)" +
            " values(#{studentId},#{name},#{contact},#{password},#{gender},#{birthDate},#{majorId},#{enrollmentYear},#{avatarPath})")
    int addStudentAccount(Students students);

    @Insert("insert into teachers (teacher_id, name, contact, password, gender, birth_date, major_id,avatar_path) " +
            "values(#{teacherId},#{name},#{contact},#{password},#{gender},#{birthDate},#{majorId},#{avatarPath})")
    int addTeacherAccount(Teachers teachers);

    @Select("select major_id from majors where major_name = #{majorName}")
    Long getMajorIdByMajorName(String majorName);

    @Select("select major_name from majors where major_id = #{majorId}")
    String getMajorNameByMajorId(long majorId);

    @Delete("delete from students where student_id = #{studentId}")
    int deleteStudentAccount(String studentId);

    @Delete("delete from teachers where teacher_id = #{teacherId}")
    int deleteTeacherAccount(String teacherId);

    @Update({
            "update students " +
                    "set student_id = #{studentId}, " +
                    "name = #{name}, " +
                    "contact = #{contact}, " +
                    "password = #{password}, " +
                    "gender = #{gender}, " +
                    "birth_date = #{birthDate}, " +
                    "major_id = #{majorId} , " +
                    "enrollment_year=#{enrollmentYear} " +
                    "where student_id = #{studentId}"
    })
    int updateStudentAccount(Students students);

    @Update({
            "update teachers " +
                    "set teacher_id = #{teacherId}, " +
                    "name = #{name}, " +
                    "contact = #{contact}, " +
                    "password = #{password}, " +
                    "gender = #{gender}, " +
                    "birth_date = #{birthDate}, " +
                    "major_id = #{majorId} " +
                    "where teacher_id = #{teacherId}"
    })
    int updateTeacherAccount(Teachers teachers);

    @Select("select name from students where student_id = #{studentId}")
    String getStudentNameByStudentId(String studentId);

    @Select("select count(*) from student_compositions where student_id = #{studentId} And class_id=#{classId}")
    int findStudentInClass(String studentId, long classId);


    /*
    添加学生
     */
    @Insert({
            "insert into students ("+
            "  student_id, name, contact, gender, birth_date, major_id, enrollment_year"+
            ") values ("+
            "  #{studentId}, #{name}, #{contact}, #{gender}, #{birthDate}, #{majorId}, #{enrollmentYear}"+
            ")"
    })
    int addStudents(ExcelClassStudent student);

    /*
    添加教师
     */
    @Insert({
            "insert into teachers ("+
            "  teacher_id, name, contact, gender, birth_date, major_id"+
            ") values ("+
            "  #{teacherId}, #{name}, #{contact},  #{gender}, #{birthDate}, #{majorId}"+
            ")"
    })
    int addTeachers(ExcelTeacher teacher);

    @Insert(
            "<script>"
            +"INSERT IGNORE  INTO teachers (teacher_id, name, contact, password, gender, birth_date, major_id) VALUES "
            +"<foreach collection='list' item='teacher' separator=','>"
            +"(#{teacher.teacherId}, #{teacher.name}, #{teacher.contact}, "
            +"#{teacher.password}, #{teacher.gender}, #{teacher.birthDate}, #{teacher.majorId})"
            +"</foreach>"
            +"</script>"
    )
    int addTeacherFile(@Param("list") List<ExcelTeacher> list);

    @Insert({
            "<script>",
            "INSERT IGNORE INTO students (student_id, name, contact, gender, birth_date, major_id) ",
            "VALUES ",
            "<foreach collection='list' item='student' separator=','>",
            "(#{student.studentId}, #{student.name}, #{student.contact}, ",
            "#{student.gender}, #{student.birthDate}, #{student.majorId})",
            "</foreach>",
            "</script>"
    })
    int addStudentFile(@Param("list") List<ExcelClassStudent> list);



    /*
    查询教师Id是否存在
     */
    @Select({ "select count(*) from teachers where teacher_id = #{teacherId}"})
    int  findByTeacherId(String teacherId);
    /*
    查询学生Id是否存在
     */
    @Select({ "select count(*) from students where student_id = #{studentId}"})
    int  findByStudentIds(String studentId);


}
