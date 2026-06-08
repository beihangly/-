package com.library.common.constant;

/**
 * 系统常量
 */
public class SystemConstants {

    /** JWT token 前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** JWT 请求头 */
    public static final String HEADER_AUTHORIZATION = "Authorization";

    /** 用户ID请求头（网关解析后透传） */
    public static final String HEADER_USER_ID = "X-User-Id";

    /** 用户名请求头 */
    public static final String HEADER_USERNAME = "X-Username";

    /** 用户角色请求头 */
    public static final String HEADER_USER_ROLE = "X-User-Role";

    /** 管理员角色 */
    public static final String ROLE_ADMIN = "ADMIN";

    /** 作者角色 */
    public static final String ROLE_AUTHOR = "AUTHOR";

    /** 读者角色 */
    public static final String ROLE_READER = "READER";

    /** 借阅中 */
    public static final int BORROW_STATUS_ACTIVE = 0;

    /** 已归还 */
    public static final int BORROW_STATUS_RETURNED = 1;

    /** 已逾期 */
    public static final int BORROW_STATUS_OVERDUE = 2;

    /** 借阅天数 */
    public static final int BORROW_DAYS = 30;

    /** 最大借阅数 */
    public static final int MAX_BORROW_COUNT = 5;
}
