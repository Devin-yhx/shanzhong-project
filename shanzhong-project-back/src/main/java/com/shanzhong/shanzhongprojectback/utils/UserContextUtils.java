package com.shanzhong.shanzhongprojectback.utils;

import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.model.entity.User;
import com.shanzhong.shanzhongprojectback.service.UserService;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@Component
public class UserContextUtils {

    @Resource
    private UserService userService;

    /**
     * 获取当前登录用户
     */
    public User getCurrentUser() {
        HttpServletRequest request = getCurrentRequest();
        if (request == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR, "未登录");
        }
        return userService.getLoginUser(request);
    }

    /**
     * 获取当前用户角色
     */
    public String getCurrentUserRole() {
        User currentUser = getCurrentUser();
        return currentUser.getUserRole();
    }

    /**
     * 获取当前用户网点ID（如果是网点角色）
     */
    public Long getCurrentUserOutletId() {
        User currentUser = getCurrentUser();
        return currentUser.getOutletId();
    }

    /**
     * 获取当前请求
     */
    private HttpServletRequest getCurrentRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes instanceof ServletRequestAttributes) {
            return ((ServletRequestAttributes) requestAttributes).getRequest();
        }
        return null;
    }
}