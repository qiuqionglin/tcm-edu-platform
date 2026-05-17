package org.clzql.spring_admin.mapper;


import org.apache.ibatis.annotations.*;
import org.clzql.spring_admin.dto.Dialogue;
import org.clzql.spring_admin.entity.*;
import java.util.List;
import java.util.Map;
/*
映射关系可以在xml中或者interface中写，这里只写接口
 */
@Mapper
public interface UserMapper {
    //获取信息
    @Select("select * from students where student_id = #{userId}")
    @Results( value ={
            @org.apache.ibatis.annotations.Result(column = "student_id", property = "studentId"),
            @org.apache.ibatis.annotations.Result(column = "name", property = "name"),
            @org.apache.ibatis.annotations.Result(column = "birth_date", property = "birthDate"),
            @org.apache.ibatis.annotations.Result(column = "gender", property = "gender"),
            @org.apache.ibatis.annotations.Result(column = "password", property = "password"),
            @org.apache.ibatis.annotations.Result(column = "major_id", property= "majorId"),
            @org.apache.ibatis.annotations.Result(column = "enrollment_year", property = "enrollmentYear"),
            @org.apache.ibatis.annotations.Result(column = "avatar_path", property = "avatarPath"),
            @org.apache.ibatis.annotations.Result(column = "contact", property = "contact"),
            @org.apache.ibatis.annotations.Result(column = "major_name", property = "majorName")

    })
    Students getStudentInfo(String userId);

    @Select("select * from teachers where teacher_id = #{userId}")
    @Results(value = {
            @org.apache.ibatis.annotations.Result(column = "teacher_id", property = "teacherId"),
            @org.apache.ibatis.annotations.Result(column = "name", property = "name"),
            @org.apache.ibatis.annotations.Result(column = "birth_date", property = "birthDate"),
            @org.apache.ibatis.annotations.Result(column = "gender", property = "gender"),
            @org.apache.ibatis.annotations.Result(column = "password", property = "password"),
            @org.apache.ibatis.annotations.Result(column = "major_id", property = "majorId"),
            @org.apache.ibatis.annotations.Result(column = "avatar_path", property = "avatarPath"),
            @org.apache.ibatis.annotations.Result(column = "contact", property = "contact")
    })
    Teachers getTeacherInfo(String userId);

    @Select("select * from academic_staff where account = #{userId}")
    @Results(value = {
            @org.apache.ibatis.annotations.Result(column = "account", property = "account"),
            @org.apache.ibatis.annotations.Result(column = "password", property = "password"),
            @org.apache.ibatis.annotations.Result(column = "avatar_path", property = "avatarPath")
    })
    AcademicStaff getAcademicStaffInfo(String userId);

    //获取最新对话栏
    @Select("select MAX(dialogue_id) from dialogues where student_id = #{userId}")
    Integer  getDialoguesNewByStudent(String userId);

    @Select("select MAX(dialogue_id) from dialogues where teacher_id = #{userId}")
    Integer  getDialoguesNewByTeacher(String userId);

    //获取对话栏
    @Select("SELECT d.dialogue_id, " +
            "       d.create_time AS Time, " +
            "       MIN(hq.question_id) AS minQuestionId, " +
            "       (SELECT hq_sub.question_content " +
            "        FROM historical_questions hq_sub " +
            "        WHERE hq_sub.question_id = MIN(hq.question_id) " +
            "        LIMIT 1) AS preview " +
            "FROM dialogues d " +
            "JOIN historical_questions hq ON d.dialogue_id = hq.dialogue_id " +
            "WHERE d.teacher_id = #{userId} " +
            "  AND d.account_type = 1 " +
            "GROUP BY d.dialogue_id, d.create_time " +
            "ORDER BY d.create_time DESC")
    @Results(value = {
            @org.apache.ibatis.annotations.Result(column = "dialogue_id", property = "dialogueId"),
            @org.apache.ibatis.annotations.Result(column = "minQuestionId", property = "minQuestionId"),
            @org.apache.ibatis.annotations.Result(column = "preview", property = "preview"),
            @org.apache.ibatis.annotations.Result(column = "Time", property = "startTime")
    })
    List<Map<String,Object>> getDialoguesByTeacher(String userId);

    @Select("SELECT d.dialogue_id, " +
            "       d.create_time AS Time, " +
            "       MIN(hq.question_id) AS minQuestionId, " +
            "       (SELECT hq_sub.question_content " +
            "        FROM historical_questions hq_sub " +
            "        WHERE hq_sub.question_id = MIN(hq.question_id) " +
            "        LIMIT 1) AS preview " +
            "FROM dialogues d " +
            "JOIN historical_questions hq ON d.dialogue_id = hq.dialogue_id " +
            "WHERE d.student_id = #{userId} " +
            "  AND d.account_type = 0 " +
            "GROUP BY d.dialogue_id, d.create_time " +
            "ORDER BY d.create_time DESC")
    @Results(value = {
            @org.apache.ibatis.annotations.Result(column = "dialogue_id", property = "dialogueId"),
            @org.apache.ibatis.annotations.Result(column = "minQuestionId", property = "minQuestionId"),
            @org.apache.ibatis.annotations.Result(column = "preview", property = "preview"),
            @org.apache.ibatis.annotations.Result(column = "Time", property = "startTime")
    })
    List<Map<String, Object>> getDialoguesByStudent(@Param("userId") String userId);

    //List<Long> getDialoguesByStudent(String userId);

    //获取对话记录,注意Result注解别导成entity包里面的了，查了20分钟才解决
    @Select("select question_content, question_answer, time, question_id " +
            "from historical_questions " +
            "where dialogue_id = #{dialogueId} " +
            "AND student_id=#{userId} AND account_type=0")
    @Results( value = {
            @org.apache.ibatis.annotations.Result(column = "question_id", property = "questionId",id =true),
            @org.apache.ibatis.annotations.Result(column = "question_content", property = "question"),
            @org.apache.ibatis.annotations.Result(column = "question_answer", property = "answer"),
            @org.apache.ibatis.annotations.Result(column = "time", property = "startTime"),

    })
    List<Map<String, Object>> getDialoguesHistoryByStudent(int dialogueId, String userId);

    @Select("select question_content, question_answer, time, question_id " +
            "from historical_questions where dialogue_id = #{dialogueId} " +
            "And historical_questions.teacher_id=#{userId} AND account_type=1")
    @Results( value = {
            @org.apache.ibatis.annotations.Result(column = "question_id", property = "questionId",id =true),
            @org.apache.ibatis.annotations.Result(column = "question_content", property = "question"),
            @org.apache.ibatis.annotations.Result(column = "question_answer", property = "answer"),
            @org.apache.ibatis.annotations.Result(column = "time", property = "startTime"),

    })
    List<Map<String, Object>> getDialoguesHistoryByTeacher(int dialogueId,String userId);

    //获取手机号
    @Select("select contact from teachers where teacher_id = #{userId}")
    @Results(value = {
            @org.apache.ibatis.annotations.Result(column = "contact", property = "contact")
    })
    String getPhoneByTeacher(String userId);

    @Select("select contact from students where student_id = #{userId}")
    @Results(value = {
            @org.apache.ibatis.annotations.Result(column = "contact", property = "contact")
    })
    String getPhoneByStudent(String userId);

    @Select("select phone_number from academic_staff where account = #{userId}")
    @Results(value = {
            @org.apache.ibatis.annotations.Result(column = "phone_number", property = "contact")
    })
    String getPhoneByAcademicStaff(String userId);

    @Select("select avatar_path from teachers where teacher_id = #{userId}")
    @Results(value = {
            @org.apache.ibatis.annotations.Result(column = "avatar_path", property = "avatarPath")
    })
     String getTeacherAvatar(String userId);

    @Select("select avatar_path from students where student_id = #{userId}")
    @Results(value = {
            @org.apache.ibatis.annotations.Result(column = "avatar_path", property = "avatarPath")
    })
    String getStudentAvatar(String userId);

    @Select("select avatar_path from academic_staff where account = #{userId}")
    @Results(value = {
            @org.apache.ibatis.annotations.Result(column = "avatar_path", property = "avatarPath")
    })
     String getAcademicStaffAvatar(String userId);


    //更新用户
    @Update("update students set contact = #{phone} where student_id = #{userId}")
    int updatePhoneByStudentId(String userId, String phone);

    @Update("update teachers set contact = #{phone} where teacher_id = #{userId}")
    int updatePhoneByTeacherId(String userId, String phone);

    //修改密码
    @Update("update students set password = #{newPassword} where student_id = #{userId}")
    int modifyPasswordByStudent(String userId,String newPassword);

    @Update("update teachers set password = #{newPassword} where teacher_id = #{userId}")
    int modifyPasswordByTeacher(String userId,String newPassword);

    @Update("update academic_staff set password = #{newPassword} where account = #{userId}")
    int modifyPasswordByAcademicStaff(String userId,String newPassword);

    //更新头像
    @Update("update teachers set avatar_path = #{avatarPath} where teacher_id = #{userId}")
    Integer updateTeacherAvatar(String userId, String avatarPath);

    @Update("update students set avatar_path = #{avatarPath} where student_id = #{userId}")
    Integer updateStudentAvatar(String userId,String avatarPath);

    @Update("update academic_staff set avatar_path = #{avatarPath} where academic_staff.account = #{userId}")
    Integer updateAcademicStaffAvatar(String userId,String avatarPath);


    //插入对话栏
    @Insert("INSERT INTO dialogues (teacher_id, create_time, account_type) VALUES (#{userId}, NOW(), 1)")
    @Options(useGeneratedKeys = true, keyProperty = "newDialogueId", keyColumn = "dialogue_id")
    int insertDialoguesByTeacher(Dialogue dialogue);

    @Insert("INSERT INTO dialogues (student_id, create_time, account_type) VALUES (#{userId}, NOW(), 0)")
    @Options(useGeneratedKeys = true, keyProperty = "newDialogueId", keyColumn = "dialogue_id")
    int insertDialoguesByStudent(Dialogue dialogue);


    //保存对话记录
    @Insert("insert into historical_questions(question_content, question_answer, time, dialogue_id, teacher_id, account_type) " +
            "values(#{question}, #{answer}, NOW(), #{dialogueId}, #{userId}, 1)")
    int dialoguesQuestionsByTeacher(String userId, int dialogueId, String question, String answer);

    @Insert("insert into historical_questions(question_content, question_answer, time, dialogue_id, student_id, account_type) " +
            "values(#{question}, #{answer}, NOW(), #{dialogueId}, #{userId}, 0)")
    int dialoguesQuestionsByStudent(String userId, int dialogueId, String question, String answer);
}
