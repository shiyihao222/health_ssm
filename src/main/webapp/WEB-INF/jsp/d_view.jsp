<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<html>
<head>
    <title>用户个人信息</title>
    <meta name="renderer" content="webkit|ie-comp|ie-stand">
    <meta http-equiv="X-UA-Compatible" content="IE=edge,chrome=1">
    <meta name="viewport" content="width=device-width,user-scalable=yes, minimum-scale=0.4, initial-scale=0.8,target-densitydpi=low-dpi" />
    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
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

        .card-container {
            padding: 30px;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
        }

        .card {
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 4px 8px rgba(0,0,0,0.1);
            max-width: 600px;
            width: 100%;
        }

        .card-body {
            margin-bottom: 10px;
        }
    </style>
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <link rel="stylesheet" href="/css/pg_btn.css">
    <script type="text/javascript" src="/js/jquery-3.6.0.min.js"></script>
    <script src="/lib/layui/layui.js"></script>
    <script type="text/javascript" src="/js/xadmin.js"></script>
</head>
<body>
<div class="card-container">
    <div class="card">
        <div class="card-body">
            医生账号：
        </div>
        <div class="card-body">
            医生姓名：
        </div>
        <div class="card-body">
            医生职称：
        </div>
        <div class="card-body">
            医生性别：
        </div>
        <div class="card-body">
            用户年龄：
        </div>
        <div class="card-body">
            用户电话：
        </div>
        <div class="card-body">
            用户邮箱：
        </div>
        <div class="card-body">
            用户身份号码：
        </div>
        <div class="card-body">
            用户照片：
            <p><span><img width="200" height="230" src="/upload/"></span></p>
        </div>
        <div class="layui-form-item" id="btn_xg" style="text-align: center; margin-top: 20px;">
            <div class="layui-input-block">
                <button class="layui-btn" id="btn_on" type="submit">修改</button>
            </div>
        </div>
    </div>

</div>

</body>
</html>
