package com.syh.interceptor;

import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 登录拦截器：未登录的请求一律重定向回登录页面，已登录则放行。
 * 三个方法分别对应 Controller 执行前、执行后、请求结束时的回调。
 */
public class LoginInterceptor implements HandlerInterceptor {

    /** session 中保存登录账号的 key，登录成功时由 LoginInController 写入 */
    public static final String LOGIN_USER = "loginUser";

    /** session 中保存登录角色的 key（1 管理员 2 用户 3 医生） */
    public static final String LOGIN_TYPE = "loginType";

    /** session 中保存登录对象的 key（用户/医生登录后为对应实体，首页显示个人信息用） */
    public static final String LOGIN_OBJECT = "loginObject";

    /** 1. Controller 执行前：登录校验 */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        // 已登录：放行
        if (session != null && session.getAttribute(LOGIN_USER) != null) {
            return true;
        }
        // 未登录：重定向回登录页，中断请求
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return false;
    }

    /** 2. Controller 执行后、视图渲染前 */
    @Override
    public void postHandle(HttpServletRequest request,
                           HttpServletResponse response,
                           Object handler,
                           ModelAndView modelAndView) throws Exception {
        System.out.println("postHandle：Controller 执行后、视图渲染前");
    }

    /** 3. 视图渲染完成后（请求结束） */
    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) throws Exception {
        System.out.println("afterCompletion：请求处理完成");
    }
}
