package com.shanzhong.shanzhongprojectback.constant;

public interface UserConstant {

    /**
     * 用户登录态键
     */
    String USER_LOGIN_STATE = "user_login";

    //  region 权限

    /**
     * 管理员角色
     */
    String ADMIN_ROLE = "admin";

    /**
     * 财务角色
     */
    String FINANCE_ROLE = "finance";

    /**
     * 网点角色
     */
    String OUTLET_ROLE = "outlet";
    
    // endregion

    // region 用户状态

    /**
     * 正常启用状态
     */
    Integer USER_STATUS_ENABLED = 1;

    /**
     * 冻结/禁用状态
     */
    Integer USER_STATUS_DISABLED = 0;

    // endregion
}
