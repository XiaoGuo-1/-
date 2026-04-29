package com.schulte.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schulte.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {

}
