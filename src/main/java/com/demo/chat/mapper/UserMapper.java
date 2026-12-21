package com.demo.chat.mapper;
import com.demo.chat.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
@Mapper
public interface UserMapper {
    @Select("select * from c_user where id = #{id}")
    User selectById(Long id);//声明一个方法
    @Select("select * from c_user where name = #{name} and password = #{password}")
    User login(@Param("name") String name, @Param("password") String password);
    @Select("select * from c_user where name = #{name}")
    User findByUsername(String name);
    @Insert("insert into c_user(name, password) values(#{name}, #{password})")
    int register(@Param("name") String name, @Param("password") String password);//影响行数
}//MyBatis 框架中用于给 Mapper 方法参数命名的注解
