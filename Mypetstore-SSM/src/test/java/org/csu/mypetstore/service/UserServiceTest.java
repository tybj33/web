package org.csu.mypetstore.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.csu.mypetstore.dto.UserReadResult;
import org.csu.mypetstore.entity.User;
import org.csu.mypetstore.mapper.UserMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.DataAccessResourceFailureException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 纯单元测试：Mockito 模拟 UserMapper，直接 new 真实 UserService；
 * 不启动 Spring 上下文、不启 Web、不连数据库。
 */
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    private UserService userService;

    /**
     * UserService 内部使用 Wrappers.lambdaQuery().select(User::getXxx) /
     * .eq(User::getUsername, ...)，SFunction→列名解析依赖 MyBatis-Plus
     * TableInfo 缓存。这里仅手动注册用户实体的元数据，避免启动整个应用。
     */
    @BeforeAll
    static void initTableInfoCache() {
        MapperBuilderAssistant assistant =
                new MapperBuilderAssistant(new MybatisConfiguration(), "");
        assistant.setCurrentNamespace(UserMapper.class.getName());
        TableInfoHelper.initTableInfo(assistant, User.class);
    }

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService(userMapper);
    }

    @Test
    void findByUsernameReturnsReadResultWhenUserExists() {
        User stored = new User();
        stored.setId(1L);
        stored.setUsername("alice");
        stored.setPasswordHash("$2a$10$SENSITIVE_SHOULD_NOT_LEAK");
        stored.setDisplayName("林同学");
        stored.setRole("CUSTOMER");
        stored.setStatus("ENABLED");
        stored.setEmail("alice@example.test");
        stored.setPhone("13800000001");
        stored.setCreatedAt(LocalDateTime.now());
        stored.setUpdatedAt(LocalDateTime.now());

        when(userMapper.selectOne(any())).thenReturn(stored);

        Optional<UserReadResult> result = userService.findByUsername("alice");

        assertThat(result).isPresent();
        UserReadResult dto = result.get();
        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.username()).isEqualTo("alice");
        assertThat(dto.displayName()).isEqualTo("林同学");
        assertThat(dto.role()).isEqualTo("CUSTOMER");
        assertThat(dto.status()).isEqualTo("ENABLED");
        // record 只声明了 5 个字段；toString 兜底确保未来新增字段时也不会漏掉敏感值。
        assertThat(dto.toString())
                .doesNotContain("SENSITIVE_SHOULD_NOT_LEAK")
                .doesNotContain("alice@example.test")
                .doesNotContain("13800000001");
    }

    @Test
    void findByUsernameReturnsEmptyWhenUserNotFound() {
        when(userMapper.selectOne(any())).thenReturn(null);

        Optional<UserReadResult> result = userService.findByUsername("not-exists");

        assertThat(result).isEmpty();
    }

    @Test
    void findByUsernamePropagatesDataAccessExceptionUnchanged() {
        DataAccessResourceFailureException boom =
                new DataAccessResourceFailureException("db down");
        when(userMapper.selectOne(any())).thenThrow(boom);

        // 期望：同一个异常实例继续向上抛，Service 层不做 catch/降级/包装。
        assertThatThrownBy(() -> userService.findByUsername("alice"))
                .isSameAs(boom);
    }
}
