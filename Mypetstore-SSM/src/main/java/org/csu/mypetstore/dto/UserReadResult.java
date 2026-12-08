package org.csu.mypetstore.dto;

/**
 * 用户读取展示结果，仅暴露前端需要的五个字段，不含 password_hash 等敏感列。
 *
 * @param id           store_user.id
 * @param username     登录名
 * @param displayName  显示名称
 * @param role         CUSTOMER / ADMIN
 * @param status       ENABLED / DISABLED
 */
public record UserReadResult(
        Long id,
        String username,
        String displayName,
        String role,
        String status
) {
}
