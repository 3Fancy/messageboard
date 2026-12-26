package com.demo.chat.mapper;

import com.demo.chat.entity.Message;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MessageMapper {

    @Select("select * from c_message order by id asc")
    List<Message> selectAll();

    @Select("select * from c_message where id = #{id}")
    Message selectById(Long id);

    @Insert("insert into c_message(content, name,parent_id,update_time) values(#{content},#{name},#{parentId},NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Message message);

    @Update("update c_message set content = #{content} where id = #{id}")
    int update(Message message);

    @Delete("delete from c_message where id = #{id}")
    int deleteById(Long id);
    // 查主留言（parent_id 为空），分页；按 id 排序，改旧留言不会跳到最前
    @Select("select * from c_message where parent_id is null " +
            "order by id desc limit #{offset}, #{size}")
    List<Message> selectRootPage(@Param("offset") int offset, @Param("size") int size);

    // 查某条留言的直接回复（递归删除时用）
    @Select("select * from c_message where parent_id = #{parentId} " +
            "order by id asc")
    List<Message> selectByParentId(@Param("parentId") Long parentId);

    // 一次查出所有回复，供 Service 在内存里递归组装整棵树
    @Select("select * from c_message where parent_id is not null order by id asc")
    List<Message> selectReplies();

    // 主留言总数
    @Select("select count(*) from c_message where parent_id is null")
    long countRoot();
}