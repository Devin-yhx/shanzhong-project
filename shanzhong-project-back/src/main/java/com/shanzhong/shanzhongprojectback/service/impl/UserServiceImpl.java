package com.shanzhong.shanzhongprojectback.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.mapper.UserMapper;
import com.shanzhong.shanzhongprojectback.model.dto.user.UserQueryRequest;
import com.shanzhong.shanzhongprojectback.model.dto.user.UserResetPasswordRequest;
import com.shanzhong.shanzhongprojectback.model.dto.user.UserUpdateRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Outlet;
import com.shanzhong.shanzhongprojectback.model.entity.User;
import com.shanzhong.shanzhongprojectback.model.enums.UserRoleEnum;
import com.shanzhong.shanzhongprojectback.model.vo.LoginUserVO;
import com.shanzhong.shanzhongprojectback.model.vo.UserVO;
import com.shanzhong.shanzhongprojectback.service.OutletService;
import com.shanzhong.shanzhongprojectback.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.shanzhong.shanzhongprojectback.constant.UserConstant.*;

/**
* @author 19148
* @description 针对表【user(用户)】的数据库操作Service实现
* @createDate 2026-03-02 12:51:26
*/
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{

    @Resource
    private OutletService outletService;

    @Override
    public long userRegister(String userPhone, String userPassword, String checkPassword, String userName, String userRole, Long outletId) {
        // 1. 校验
        if (StrUtil.hasBlank(userPhone, userPassword, checkPassword, userName)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userPhone.length() < 11) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "手机号格式不正确");
        }
        if (userPassword.length() < 8 || checkPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户密码过短");
        }
        if (!userPassword.equals(checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次输入的密码不一致");
        }
        if (outletId == null || outletId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择所属网点");
        }
        // 2. 检查手机号是否重复
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userPhone", userPhone);
        long count = this.baseMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "手机号已被注册");
        }
        // 3. 加密
        String encryptPassword = getEncryptPassword(userPassword);
        // 4. 设置默认角色（如果未提供角色，则默认为网点级别）
        String finalUserRole = userRole;
        if (StrUtil.isBlank(finalUserRole)) {
            finalUserRole = UserRoleEnum.OUTLET.getValue();
        }
        // 5. 插入数据
        User user = new User();
        user.setUserPhone(userPhone);
        user.setUserPassword(encryptPassword);
        user.setUserName(userName);
        user.setUserRole(finalUserRole);
        user.setOutletId(outletId);
        // 默认状态为启用
        user.setStatus(USER_STATUS_ENABLED);
        boolean saveResult = this.save(user);
        if (!saveResult) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "注册失败，数据库错误");
        }
        return user.getId();
    }


    @Override
    public String getEncryptPassword(String userPassword) {
        // 盐值，混淆密码
        final String SALT = "shanzhong";
        return DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
    }

    @Override
    public LoginUserVO userLogin(String userPhone, String userPassword, HttpServletRequest request) {
        // 1. 校验
        if (StrUtil.hasBlank(userPhone, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userPhone.length() < 11) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "手机号格式不正确");
        }
        if (userPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码错误");
        }
        // 2. 加密
        String encryptPassword = getEncryptPassword(userPassword);
        // 查询用户是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userPhone", userPhone);
        queryWrapper.eq("userPassword", encryptPassword);
        User user = this.baseMapper.selectOne(queryWrapper);
        // 用户不存在
        if (user == null) {
            log.info("user login failed, userPhone cannot match userPassword");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户不存在或密码错误");
        }
        // 检查用户状态
        if (USER_STATUS_DISABLED.equals(user.getStatus())) {
            log.info("user login failed, user is disabled, userPhone: {}", userPhone);
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户已被禁用");
        }
        // 3. 记录用户的登录态
        request.getSession().setAttribute(USER_LOGIN_STATE, user);
        return this.getLoginUserVO(user);
    }


    @Override
    public User getLoginUser(HttpServletRequest request) {
        // 先判断是否已登录
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null || currentUser.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        // 从数据库查询（追求性能的话可以注释，直接返回上述结果）
        long userId = currentUser.getId();
        currentUser = this.getById(userId);
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return currentUser;
    }


    @Override
    public LoginUserVO getLoginUserVO(User user) {
        if (user == null) {
            return null;
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtils.copyProperties(user, loginUserVO);
        return loginUserVO;
    }

    @Override
    public boolean userLogout(HttpServletRequest request) {
        // 先判断是否已登录
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        if (userObj == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "未登录");
        }
        // 移除登录态
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return true;
    }

    @Override
    public UserVO getUserVO(User user) {
        if (user == null) {
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        // 设置网点名称
        if (user.getOutletId() != null) {
            Outlet outlet = outletService.getById(user.getOutletId());
            if (outlet != null) {
                userVO.setOutletName(outlet.getOutletName());
            }
        }
        return userVO;
    }

    @Override
    public List<UserVO> getUserVOList(List<User> userList) {
        if (CollUtil.isEmpty(userList)) {
            return new ArrayList<>();
        }
        return userList.stream().map(this::getUserVO).collect(Collectors.toList());
    }

    @Override
    public long addUser(String userPhone, String userPassword, String checkPassword, String userName, String userRole, Long outletId) {
        // 1. 校验
        if (StrUtil.hasBlank(userPhone, userPassword, checkPassword, userName)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userPhone.length() < 11) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "手机号格式不正确");
        }
        if (userPassword.length() < 8 || checkPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户密码过短");
        }
        if (!userPassword.equals(checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次输入的密码不一致");
        }
        if (outletId == null || outletId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择所属网点");
        }
        // 2. 检查手机号是否重复
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userPhone", userPhone);
        long count = this.baseMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "手机号已被注册");
        }
        // 3. 加密
        String encryptPassword = getEncryptPassword(userPassword);
        // 4. 设置默认角色（如果未提供角色，则默认为网点级别）
        String finalUserRole = userRole;
        if (StrUtil.isBlank(finalUserRole)) {
            finalUserRole = UserRoleEnum.OUTLET.getValue();
        }
        // 5. 插入数据
        User user = new User();
        user.setUserPhone(userPhone);
        user.setUserPassword(encryptPassword);
        user.setUserName(userName);
        user.setUserRole(finalUserRole);
        user.setOutletId(outletId);
        // 默认状态为启用
        user.setStatus(USER_STATUS_ENABLED);
        boolean saveResult = this.save(user);
        if (!saveResult) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "添加用户失败，数据库错误");
        }
        return user.getId();
    }

    @Override
    public QueryWrapper<User> getQueryWrapper(UserQueryRequest userQueryRequest) {
        if (userQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        Long id = userQueryRequest.getId();
        String userPhone = userQueryRequest.getUserPhone();
        String userName = userQueryRequest.getUserName();
        String userProfile = userQueryRequest.getUserProfile();
        String userRole = userQueryRequest.getUserRole();
        Long outletId = userQueryRequest.getOutletId();
        String outletName = userQueryRequest.getOutletName();
        Integer status = userQueryRequest.getStatus();
        String sortField = userQueryRequest.getSortField();
        String sortOrder = userQueryRequest.getSortOrder();
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ObjUtil.isNotNull(id), "id", id);
        queryWrapper.eq(StrUtil.isNotBlank(userRole), "userRole", userRole);
        queryWrapper.eq(ObjUtil.isNotNull(status), "status", status);
        // 手机号模糊搜索
        queryWrapper.like(StrUtil.isNotBlank(userPhone), "userPhone", userPhone);
        // 用户名模糊搜索
        queryWrapper.like(StrUtil.isNotBlank(userName), "userName", userName);
        queryWrapper.like(StrUtil.isNotBlank(userProfile), "userProfile", userProfile);
        // 网点ID精确匹配
        queryWrapper.eq(ObjUtil.isNotNull(outletId), "outletId", outletId);
        // 网点名称模糊搜索（使用子查询）
        if (StrUtil.isNotBlank(outletName)) {
            QueryWrapper<Outlet> outletQueryWrapper = new QueryWrapper<>();
            outletQueryWrapper.like("outletName", outletName);
            List<Outlet> outlets = outletService.list(outletQueryWrapper);
            List<Long> outletIds = outlets.stream().map(Outlet::getId).collect(Collectors.toList());
            if (!outletIds.isEmpty()) {
                queryWrapper.in("outletId", outletIds);
            } else {
                // 如果没有匹配的网点，返回空结果
                queryWrapper.eq("id", -1);
            }
        }
        // 默认按时间倒序排序（最新的在最上面）
        if (StrUtil.isEmpty(sortField)) {
            queryWrapper.orderBy(true, true, "createTime");
        } else {
            queryWrapper.orderBy(StrUtil.isNotEmpty(sortField), sortOrder.equals("ascend"), sortField);
        }
        return queryWrapper;
    }

    @Override
    public boolean resetPassword(UserResetPasswordRequest userResetPasswordRequest, HttpServletRequest request) {
        if (userResetPasswordRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }

        Long userId = userResetPasswordRequest.getId();
        String newPassword = userResetPasswordRequest.getNewPassword();
        String checkNewPassword = userResetPasswordRequest.getCheckNewPassword();

        // 校验参数
        if (userId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户ID不能为空");
        }
        if (StrUtil.hasBlank(newPassword, checkNewPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "新密码不能为空");
        }
        if (!newPassword.equals(checkNewPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次输入的新密码不一致");
        }

        // 查询用户
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }

        // 更新密码
        String encryptNewPassword = getEncryptPassword(newPassword);
        user.setUserPassword(encryptNewPassword);
        boolean result = this.updateById(user);

        if (!result) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "密码重置失败");
        }

        // 如果当前登录用户是被修改密码的用户，需要清除其登录状态
        if (request != null) {
            User userObj = (User) request.getSession().getAttribute(USER_LOGIN_STATE);
            if (userObj != null && userObj.getId() != null && userObj.getId().equals(user.getId())) {
                request.getSession().removeAttribute(USER_LOGIN_STATE);
            }
        }

        return true;
    }

    @Override
    public boolean updateUser(UserUpdateRequest userUpdateRequest) {
        if (userUpdateRequest == null || userUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }

        Long userId = userUpdateRequest.getId();
        String userPhone = userUpdateRequest.getUserPhone();

        // 如果手机号有修改，检查是否重复
        if (StrUtil.isNotBlank(userPhone)) {
            // 检查手机号是否已被其他用户使用
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("userPhone", userPhone);
            queryWrapper.ne("id", userId); // 排除当前用户
            long count = this.baseMapper.selectCount(queryWrapper);
            if (count > 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "手机号已被其他用户使用");
            }
        }

        // 更新用户信息
        User user = new User();
        BeanUtils.copyProperties(userUpdateRequest, user);
        boolean result = this.updateById(user);
        
        if (!result) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "更新用户失败");
        }

        return true;
    }


}
