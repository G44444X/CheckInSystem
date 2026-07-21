package com.gx.checkinsystemboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gx.checkinsystemboot.entity.Task;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {
}