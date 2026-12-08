package org.csu.mypetstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.csu.mypetstore.entity.User;

/**
 * store_user 表的数据访问接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
