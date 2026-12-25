<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" isELIgnored="false"%>
<html>
<head>
    <meta charset="utf-8">
    <title>康同e家</title>
    <meta name="description" content="particles.js is a lightweight JavaScript library for creating particles.">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, minimum-scale=1.0, maximum-scale=1.0, user-scalable=no">
    <link rel="icon" href="/images/favicon03.ico" sizes="32x32" />
    <script src="/js/jquery-3.6.0.min.js"></script>
    <script src="/js/login.js"></script>
    <style>
        .login-links {
            text-align: center;
            margin-top: 20px;
        }
        .login-links a {
            color: dodgerblue;
            text-decoration: none;
            margin: 0 15px;
        }
        .login-links a:hover {
            text-decoration: underline;
        }
        body {
            background: url('/img/slide1.jpg') no-repeat center center fixed; /* 设置背景图片 */
            background-size: cover; /* 背景图片覆盖整个页面 */
        }
        .login {
            z-index: 2;
            position: absolute;
            width: 350px;
            border-radius: 5px;
            height: 500px;
            background: white;
            box-shadow: 0px 0px 5px #333333;
            top: 50%;
            right: 10%; /* 将登录框体移动到页面右边 */
            transform: translateY(-50%);
            transition: all 1s;
            -moz-transition: all 1s;
            -webkit-transition: all 1s;
            -o-transition: all 1s;
        }
        .login-top {
            font-size: 24px;
            margin-top: 10px;
            padding-left: 50px;
            box-sizing: border-box;
            color: #333333;
            margin-bottom: 50px;
            text-align: center;
        }
        .login-top2 {
            font-size: 24px;
            margin-top: 20px;
            box-sizing: border-box;
            color: #333333;
            margin-bottom: 50px;
            text-align: center;
        }
        .login-center {
            width: 100%;
            box-sizing: border-box;
            padding: 0 40px;
            margin-bottom: 30px;
        }
        .login-center-img {
            width: 20px;
            height: 20px;
            float: left;
            margin-top: 5px;
        }
        .login-center-img>img {
            width: 100%;
        }
        .login-center-input {
            float: left;
            width: 230px;
            margin-left: 15px;
            height: 30px;
            position: relative;
        }
        .login-center-input input {
            z-index: 2;
            transition: all 0.5s;
            padding-left: 10px;
            color: #333333;
            width: 100%;
            height: 30px;
            border: 0;
            border-bottom: 1px solid #cccccc;
            border-top: 1px solid #ffffff;
            border-left: 1px solid #ffffff;
            border-right: 1px solid #ffffff;
            box-sizing: border-box;
            outline: none;
            position: relative;
        }
        .login-center-input input:focus {
            border: 1px solid dodgerblue;
        }
        .login-center-input-text {
            background: white;
            padding: 0 5px;
            position: absolute;
            z-index: 0;
            opacity: 0;
            height: 20px;
            top: 50%;
            margin-top: -10px;
            font-size: 14px;
            left: 5px;
            color: dodgerblue;
            line-height: 20px;
            transition: all 0.5s;
            -moz-transition: all 0.5s;
            -webkit-transition: all 0.5s;
            -o-transition: all 0.5s;
        }
        .login-center-input input:focus~.login-center-input-text {
            top: 0;
            z-index: 3;
            opacity: 1;
            margin-top: -15px;
        }
        .login.active {
            -webkit-animation: login-small 0.8s;
            animation: login-small 0.8s;
            animation-fill-mode: forwards;
            -webkit-animation-fill-mode: forwards;
        }
        .login-button {
            cursor: pointer;
            width: 250px;
            text-align: center;
            height: 40px;
            line-height: 40px;
            background-color: dodgerblue;
            border-radius: 5px;
            margin: 0 auto;
            margin-top: 50px;
            color: white;
        }
        .login-button2 {
            cursor: pointer;
            width: 150px;
            height: 40px;
            background-color: dodgerblue;
            border-radius: 5px;
            margin: 0 auto;
            color: white;
            align-items: center;
            text-align: center;
        }
        .clearfix:after {
            visibility: hidden;
            display: block;
            font-size: 0;
            content: " ";
            clear: both;
            height: 0;
        }
    </style>
</head>
<body>

<div id="particles-js">
    <div class="login">
        <form id="myform" action="/loginIn.do" method="post">
            <div class="login-top2" style="color: #0C0C0C;">康同e家</div>
            <div class="login-center clearfix">
                <div class="login-center-img"><img src="/img/name.png"/></div>
                <div class="login-center-input">
                    <input type="text" id="account" name="account" value="" placeholder="请输入您的用户名" onfocus="this.placeholder=''" onblur="this.placeholder='请输入您的用户名'" required/>
                    <div class="login-center-input-text">用户名</div>
                </div>
            </div>
            <div class="login-center clearfix">
                <div class="login-center-img"><img src="/img/password.png"/></div>
                <div class="login-center-input">
                    <input type="password" id="pwd" name="pwd" value="" placeholder="请输入您的密码" onfocus="this.placeholder=''" onblur="this.placeholder='请输入您的密码'" required/>
                    <div class="login-center-input-text">密码</div>
                </div>
            </div>
            <div class="login-center clearfix">
                <div class="login-center-input">
                    <select name="type" lay-verify="required" class="login-center-input">
                        <option value="">请选择用户类型</option>
                        <option value="1">管理员</option>
                        <option value="2">用户</option>
                        <option value="3">医生</option>
                    </select>
                </div>
            </div>
            <span style="color: red">${error}</span>
            <div class="layui-form-item" id="btn_dl" style="text-align: center;">
                <button class="login-button2" type="submit" >登录</button>
            </div>
            <br>
            <center class="login-links">
                <a href="${pageContext.request.contextPath}/user/toZhuCe.do">用户注册</a>&nbsp;&nbsp;&nbsp;&nbsp;<a href="${pageContext.request.contextPath}/doctor/toZhuCe.do">医生注册</a>
            </center>
        </form>
    </div>

</div>
<script src="/js/particles.min.js"></script>
<script src="/js/app.js"></script>
<script src="/lib/layui/layui.js"></script>
<script type="text/javascript">
    layui.use(['form'], function () {
        var form = layui.form,
            layer = layui.layer;
        form.on('submit(login)', function (data) {
            data = data.field;
            if (data.name == '') {
                layer.msg('用户名不能为空');
                return false;
            }
            if (data.pwd == '') {
                layer.msg('密码不能为空');
                return false;
            }
            if (data.type == '') {
                layer.msg('类型不能为空');
                return false;
            }
        });
    });
</script>
</body>
</html>
