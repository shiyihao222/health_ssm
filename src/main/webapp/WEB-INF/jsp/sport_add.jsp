<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>添加运动记录</title>
    <meta name="renderer" content="webkit|ie-comp|ie-stand">
    <meta http-equiv="X-UA-Compatible" content="IE=edge,chrome=1">
    <meta name="viewport" content="width=device-width,user-scalable=yes, minimum-scale=0.4, initial-scale=0.8,target-densitydpi=low-dpi" />

    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <script type="text/javascript" src="/js/jquery-3.6.0.min.js"></script>

    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f2f2f2;
            margin: 0;
            padding: 0;
            background-image: url('/img/mibai2.jpeg');
            background-size: cover;
            background-repeat: no-repeat;
            background-attachment: fixed;
        }
        .providerView {
            margin: 30px 0;
            font-size: 30px;
            line-height: 45px;
            padding-top: 30px;
            border: 1px dashed #3d4f1b;
        }

        .providerView strong {
            display: inline-block;
            width: 45%;
            text-align: right;
        }

        .providerView span {
            color: #bd644e;
        }

        .providerView a {
            margin-left: 520px;
            position: relative;
            top: 60px;
        }
        .id {
            display: none;
        }
        .page-go-form {
            width: 200px;
            display: flex;
            align-items: center;
            justify-content: flex-end;
        }

        .page-bar {
            display: flex;
            justify-content: space-between;
            align-items: center;
            width: 100%;
            height: 30px;
        }

        .page-num-ul {
            display: flex;
            align-items: center;
            font-size: 14px;
            margin: 0;
            padding-left: 20px;
            list-style: none;
        }

        .pg_a {
            margin: 0 5px;
            text-decoration: none;
        }

        .pg_a:hover {
            color: #00a4ac;
        }

        #inputPage {
            width: 50px;
        }

        .page-btn {
            margin: 0 3px;
            width: 50px;
            cursor: pointer;
            color: #ffffff;
            background-color: #009688;
            border: none;
        }

        .page-btn:hover {
            opacity: 0.7;
            background-color: #009688;
        }

        #f_auto {
            margin: 0 auto;
            margin-top: 40px;
            width: 400px;
        }

        #btn_on {
            width: 260px;
            margin-left: 45px;
        }

        .f_sp {
            letter-spacing: 16px;
        }
    </style>
    <style type="text/css">
        .layui-table{
            text-align: center;
        }
        .layui-table th{
            text-align: center;
        }
    </style>
</head>

<body>

<div class="right">
    <div class="location">
        <span>运动管理页面 >> 运动添加页面</span>
    </div>
    <br>
    <br>
    <div class="providerAdd">
        <form id="sportForm" name="sportForm" method="post">
            <div class="layui-form-item">
                <label for="user.uid" class="layui-form-label">
                    <span class="">UID</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="user.uid" name="user.uid" value="" class="layui-input" required>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="user.name" class="layui-form-label">
                    <span class="">姓名</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="user.name" name="user.name" value="" class="layui-input" required>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="exercise_event" class="layui-form-label">
                    <span class="">运动事件</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="exercise_event" name="exercise_event" class="layui-input" required>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="exercise_duration" class="layui-form-label">
                    <span class="">运动时长</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="exercise_duration" name="exercise_duration" class="layui-input" required>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="exercise_content" class="layui-form-label">
                    <span class="">运动内容</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="exercise_content" name="exercise_content" class="layui-input" required>
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">时间</label>
                <div class="layui-input-inline">
                    <input type="datetime-local" id="addtime" name="addtime" class="layui-input" required>
                </div>
            </div>

            <div class="layui-form-item">
                <button type="submit" id="add" name="add" class="layui-btn">
                    <i class="layui-icon">&#xe654;</i>
                    提交
                </button>

                <button id="addAppartusBtn" class="layui-btn">
                    <a>
                        <i class="layui-icon">&#xe654;</i>
                        返回
                    </a>
                </button>
<%--                <a class="layui-btn layui-btn-small" style="line-height:1.6em;margin-top:3px;float:right" title="刷新">
                    <i class="layui-icon" style="line-height:30px">ဂ</i>
                </a>--%>
            </div>
        </form>
    </div>
</div>
</section>
</body>
</html>
