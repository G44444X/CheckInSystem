package com.gx.checkinsystemboot.mapper;

import com.gx.checkinsystemboot.entity.GroupTask;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface GroupTaskMapper {

    // 👇 加上 useGeneratedKeys + keyProperty = "id"
    @Insert("INSERT INTO group_task(group_code, title, start_date, end_date, creator_id) " +
            "VALUES(#{groupCode}, #{title}, #{startDate}, #{endDate}, #{creatorId})")
    @Options(useGeneratedKeys = true, keyProperty = "id") // 👈 必须加这个
    int insert(GroupTask task);

    @Select("SELECT * FROM group_task WHERE group_code = #{groupCode}")
    GroupTask selectByGroupCode(String groupCode);
}