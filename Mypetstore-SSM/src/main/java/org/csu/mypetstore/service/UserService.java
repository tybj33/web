package org.csu.mypetstore.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.csu.mypetstore.dto.UserReadResult;
import org.csu.mypetstore.entity.User;
import org.csu.mypetstore.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 用户读取服务：仅依赖 Mapper，不涉及 HTTP 对象。
 * 数据访问异常不在此层吞掉，继续向上抛出。
 */
@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 按登录名查询用户展示信息。
     * 只投影 id、username、display_name、role、status 五列，不读取 password_hash。
     * 未找到时返回空 Optional。
     */
    public Optional<UserReadResult> findByUsername(String username) {
        User user = userMapper.selectOne(
                Wrappers.<User>lambdaQuery()
                        .select(User::getId,
                                User::getUsername,
                                User::getDisplayName,
                                User::getRole,
                                User::getStatus)
                        .eq(User::getUsername, username)
        );
        if (user == null) {
            return Optional.empty();
        }
        return Optional.of(new UserReadResult(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getRole(),
                user.getStatus()
        ));
    }
}
