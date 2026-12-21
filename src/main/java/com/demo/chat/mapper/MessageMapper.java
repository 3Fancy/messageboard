package com.demo.chat.mapper;

import com.demo.chat.entity.Message;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MessageMapper {

    @Select("select * from c_message order by update_time desc")
    List<Message> selectAll();

    @Select("select * from c_message where id = #{id}")
    Message selectById(Long id);

    @Insert("insert into c_message(content, name) values(#{content}, #{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Message message);

    @Update("update c_message set content = #{content} where id = #{id}")
    int update(Message message);

    @Delete("delete from c_message where id = #{id}")
    int deleteById(Long id);
}