package com.gx.checkinsystemboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gx.checkinsystemboot.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    @Select("select * from user where openid = #{openid}")
    User selectByOpenid(String openid);
}