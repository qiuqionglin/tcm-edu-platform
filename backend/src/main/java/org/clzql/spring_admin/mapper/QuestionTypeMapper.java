package org.clzql.spring_admin.mapper;

import org.apache.ibatis.annotations.*;
import org.clzql.spring_admin.entity.QuestionTypes;

import java.util.List;


@Mapper
public interface QuestionTypeMapper {

    /**
     * 根据问题类型名称获取问题类型信息
     * 此方法使用MyBatis的注解来映射SQL查询和结果处理
     *
     * @param name 问题类型名称，用于查询特定的问题类型
     * @return 返回一个QuestionTypes对象，包含匹配名称的问题类型信息如果不存在匹配的记录，则返回null
     */
    @Select("select * from question_types where question_type_name = #{name}")
    @Results(id="QuestionTypes", value={
            @Result(column="question_type_id", property="questionTypeId", id=true),
            @Result(column="question_type_name", property="questionTypeName"),
            @Result(column="question_count", property="questionCount"),
            @Result(column="is_enabled", property="isEnabled"),
    })
    QuestionTypes getQuestionTypeByName(String name);

    /**
     * 根据问题类型名称获取问题类型Id
     *
     * @param name 问题类型名称，用于查询特定的问题类型
     * @return 返回一个QuestionTypes对象，包含匹配名称的问题类型信息如果不存在匹配的记录，则返回null
     */
    @Select("select count(question_type_id) from question_types where question_type_name = #{name}")
    int getQuestionIdTypeByName(String name);

    /**
     * 获取最大的问题类型Id
     *
     * @return 最大的问题类型Id如果系统中没有问题类型，则返回0
     */
    long getMaxQuestionTypeId();

    /**
     * 添加问题类型
     *
     * @param QuestionTypeName 问题类型名称，描述了问题类型的特性或用途
     * @return 返回整型值，表示添加操作的结果若添加成功，返回值为0；否则，返回非零值
     */
    int addQuestionType(String QuestionTypeName);

    /**
     * 删除问题类型
     *
     * @param questionTypeId 问题类型Id，用于指定要删除的问题类型
     * @return 返回整型值，表示删除操作的结果若删除成功，返回值为0；否则，返回非零值
     */
    @Delete("delete from question_types where question_type_id = #{questionTypeId}")
    int deleteQuestionType(long questionTypeId);

    /**
     * 更新问题类型的启用状态
     *
     * @param questionTypeId 问题类型Id，用于指定要更新的问题类型
     * @return 返回整型值
     */
    int updateQuestionTypeIsEnabled(long questionTypeId);

    /**
     * 更新问题类型的问题数量
     *
     * @param QuestionTypeId 问题类型Id，用于指定要更新的问题类型
     * @param count 问题数量，用于更新问题类型的问题数量
     * @return 返回整型值
     */
    int updateQuestionTypeCount(long QuestionTypeId,long count);

    /**
     * 获取所有问题类型
     *
     * @return 返回一个包含所有问题类型的列表，列表中的元素是QuestionTypes对象，包含问题类型的详细信息
     */
    @Select("select *from question_types")
    @ResultMap("QuestionTypes")
    List<QuestionTypes> showQuestionType();



}
