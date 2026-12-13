<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"  %>
<html>
<head>
    <title>用户个人信息</title>
    <meta name="renderer" content="webkit|ie-comp|ie-stand">
    <meta http-equiv="X-UA-Compatible" content="IE=edge,chrome=1">
    <meta name="viewport" content="width=device-width, user-scalable=yes, minimum-scale=0.4, initial-scale=0.8, target-densitydpi=low-dpi" />
    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <%--<link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/css/xadmin.css">--%>
    <link rel="stylesheet" href="/css/pg_btn.css">
    <script type="text/javascript" src="/js/jquery-3.6.0.min.js"></script>
    <script src="/lib/layui/layui.js"></script>
    <script type="text/javascript" src="/js/xadmin.js"></script>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f2f2f2;
            margin: 0;
            padding: 0;
            background-image: url('/img/mibai.jpeg');
            background-size: cover;
            background-repeat: no-repeat;
            background-attachment: fixed;
        }
        .container {
            max-width: 800px;
            margin: 50px auto;
            background-color: #fff;
            padding: 20px;
            box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
            border-radius: 10px;
        }
        .user-info {
            margin-bottom: 20px;
        }
        .user-info p {
            margin: 0;
            padding: 10px;
            border-bottom: 1px solid #eaeaea;
            font-size: 16px;
        }
        .user-info p strong {
            display: inline-block;
            width: 150px;
            color: #333;
        }
        .user-photo {
            text-align: center;
            margin-top: 20px;
        }
        .user-photo img {
            border-radius: 10px;
        }
        .btn-container {
            text-align: center;
            margin-top: 20px;
        }
        .btn-container .layui-btn {
            background-color: #1E9FFF;
            color: #fff;
        }
    </style>
</head>
<body>
<div class="container">
    <div class="user-info">
        <p><strong>用户账号：</strong></p>
        <p><strong>用户姓名：</strong></p>
        <p><strong>用户性别：</strong></p>
        <p><strong>用户年龄：</strong></p>
        <p><strong>用户电话：</strong></p>
        <p><strong>用户邮箱：</strong></p>
        <p><strong>用户身份号码：</strong></p>
    </div>
    <div class="user-photo">
        <p><img width="200" height="230" src="/upload/" alt="用户照片"></p>
    </div>
    <div class="btn-container">
        <button class="layui-btn" id="btn_on" type="button">修改</button>
    </div>
</div>

</body>
</html>
