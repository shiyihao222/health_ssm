<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>修改密码</title>
    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <link rel="stylesheet" href="/css/pg_btn.css">
    <script type="text/javascript" src="/js/jquery-3.6.0.min.js"></script>
    <style>
        .layui-input-block {
            display: flex;
            justify-content: start; /* 使按钮排列在一行 */
        }

        .layui-btn {
            margin-right: 10px; /* 设置按钮之间的间距 */
        }
        body {
            font-family: Arial, sans-serif;
            background-color: #f2f2f2;
            margin: 0;
            padding: 0;
            background-image: url('/img/lengjing.jpeg');
            background-size: cover;
            background-repeat: no-repeat;
            background-attachment: fixed;
        }

        .card {
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
            max-width: 600px;
            margin: 50px auto;
        }
    </style>
    <script src="/lib/layui/layui.js"></script>
    <script type="text/javascript" src="/js/xadmin.js"></script>
    
</head>
<body>

<div class="x-body">
    <div class="card">
    <%--把表单封装成一个Admin对象传给服务端--%>
    <form class="layui-form"  id="f_auto"  method="post">
        <input type="hidden" value="" name="d_id" id="d_id" class="layui-input"/>
        <div class="layui-form-item">
            <label for="d_name" class="layui-form-label">
                <span class="">姓名</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="d_name" name="d_name" autocomplete="off" value="" class="layui-input" readonly>
            </div>
        </div>

        <div class="layui-form-item">
            <label for="d_pwd" class="layui-form-label">
                <span class="">旧密码</span>
            </label>
            <div class="layui-input-inline">
                <input type="password" id="d_pwd" name="d_pwd" autocomplete="off"  onfocus="this.placeholder=''" onblur="this.placeholder='请输入您的密码'" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item">
            <label for="newDoctorPwd" class="layui-form-label">
                <span class="">新密码</span>
            </label>
            <div class="layui-input-inline">
                <input type="password" id="newDoctorPwd" name="newDoctorPwd" autocomplete="off" onfocus="this.placeholder=''" onblur="this.placeholder='请输入您的新密码'" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item">
            <label for="r_newDoctorPwd" class="layui-form-label">
                <span class="">确认新密码</span>
            </label>
            <div class="layui-input-inline">
                <input type="password" id="r_newDoctorPwd" name="r_newDoctorPwd" autocomplete="off" onfocus="this.placeholder=''" onblur="this.placeholder='请再次输入您的新密码'" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item" id="btn_xg">
            <div class="layui-input-block">
                <button class="layui-btn" type="submit">修改</button>
                <button class="layui-btn" type="button" onclick="history.back()">返回</button>
            </div>
        </div>
    </form>
    </div>
</div>

</body>
</html>
