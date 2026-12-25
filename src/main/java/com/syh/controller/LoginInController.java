package com.syh.controller;

import com.syh.interceptor.LoginInterceptor;
import com.syh.pojo.Doctor;
import com.syh.pojo.User;
import com.syh.service.AdminService;
import com.syh.service.DoctorService;
import com.syh.service.UserService;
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

    //声明一个用户的业务对象:
    @Autowired
    private UserService us;

    //声明一个医生的业务对象:
    @Autowired
    private DoctorService ds;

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
            if (flag) {
                // 登录成功：把登录信息存入 session，拦截器据此放行后续请求
                HttpSession session = request.getSession();
                session.setAttribute(LoginInterceptor.LOGIN_USER, userName);
                session.setAttribute(LoginInterceptor.LOGIN_TYPE, type);
                mav.setViewName("a_homepage");
            } else {
                // 登录失败：回到登录页，并把失败原因给页面显示
                mav.addObject("error", "账号或密码错误");
                mav.setViewName("login");
            }
        } else if ("2".equals(type)) {//用户
            //调用用户的登录业务:
            User user = us.login(userName, pwd);
            if (user != null) {
                // 登录成功：session 记录登录账号、角色（2=用户）和用户信息，
                // 用户首页据此显示“个人信息”卡片
                HttpSession session = request.getSession();
                session.setAttribute(LoginInterceptor.LOGIN_USER, user.getAccount());
                session.setAttribute(LoginInterceptor.LOGIN_TYPE, type);
                session.setAttribute(LoginInterceptor.LOGIN_OBJECT, user);
                mav.setViewName("u_homepage");
            } else {
                mav.addObject("error", "账号或密码错误");
                mav.setViewName("login");
            }
        } else if ("3".equals(type)) {//医生
            //调用医生的登录业务:
            Doctor doctor = ds.login(userName, pwd);
            if (doctor != null) {
                // 登录成功：session 记录登录账号、角色（3=医生）和医生信息，
                // 医生首页据此显示“个人信息”卡片
                HttpSession session = request.getSession();
                session.setAttribute(LoginInterceptor.LOGIN_USER, doctor.getD_account());
                session.setAttribute(LoginInterceptor.LOGIN_TYPE, type);
                session.setAttribute(LoginInterceptor.LOGIN_OBJECT, doctor);
                mav.setViewName("d_homepage");
            } else {
                mav.addObject("error", "账号或密码错误");
                mav.setViewName("login");
            }
        } else {
            mav.addObject("error", "请选择用户类型");
            mav.setViewName("login");
        }
//        System.out.println("===> 返回视图名=" + mav.getViewName());
        return mav;
    }


}
