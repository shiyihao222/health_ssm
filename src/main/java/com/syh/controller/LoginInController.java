package com.syh.controller;

import com.syh.interceptor.LoginInterceptor;
import com.syh.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.Controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

//控制器类:
public class LoginInController implements Controller {

    //声明一个管理员的业务对象:
    @Autowired
    private AdminService as;

    //handleRequest:请求处理器,处理请求.
    @Nullable
    @Override
    public ModelAndView handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
//        System.out.println("===> LoginInController");
        //创建模型和视图的对象:
        ModelAndView mav = new ModelAndView();
        //获取请求当中的数据:
        String userName = request.getParameter("account");
        String pwd = request.getParameter("pwd");
        String type = request.getParameter("type");
        //判断登录的角色:
        if ("1".equals(type)) {//管理员
            //调用管理员的登录业务:
            boolean flag = as.login(userName, pwd);
            String view = flag ? "a_homepage" : "login";
            if (flag) {
                // 登录成功：把登录信息存入 session，拦截器据此放行后续请求
                HttpSession session = request.getSession();
                session.setAttribute(LoginInterceptor.LOGIN_USER, userName);
                session.setAttribute(LoginInterceptor.LOGIN_TYPE, type);
            }
            mav.setViewName(view);
        } else if ("2".equals(type)) {//用户
            //调用用户的登录业务:
        } else if ("3".equals(type)) {//医生
            //调用医生的登录业务:
        } else {
            mav.setViewName("login");
        }
//        System.out.println("===> 返回视图名=" + mav.getViewName());
        return mav;
    }


}