package com.gx.checkinsystemboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gx.checkinsystemboot.entity.SysLog;
import com.gx.checkinsystemboot.mapper.SysLogMapper;
import com.gx.checkinsystemboot.service.SysLogService;
import org.springframework.stereotype.Service;

@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {
}