<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>修改饮食信息</title>
    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <link rel="stylesheet" href="/css/pg_btn.css">
    <script type="text/javascript" src="/js/jquery-1.3.2.min.js"></script>
    <script src="/lib/layui/layui.js"></script>
    <script type="text/javascript" src="/js/xadmin.js"></script>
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
            background-image: url('/img/mibai2.jpeg');
            background-size: cover;
            background-repeat: no-repeat;
            background-attachment: fixed;
        }

        .card {
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 4px 8px rgba(0,0,0,0.1);
            max-width: 600px;
            margin: 50px auto;
        }
    </style>
</head>
<body>
<div class="x-body">
    <div class="card">
    <form class="layui-form" id="f_auto" method="post">
        <input type="hidden" value="" name="id" id="id" class="layui-input"/>
        <div class="layui-form-item">
            <label for="user.name" class="layui-form-label">
                <span class="">用户姓名</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="user.name" name="user.name" autocomplete="off" value="" class="layui-input" readonly>
            </div>
        </div>
        <div class="layui-form-item">
            <label for="breakfast" class="layui-form-label">
                <span class="">早餐</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="breakfast" name="breakfast" autocomplete="off" value="" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item">
            <label for="lunch" class="layui-form-label">
                <span class="">午餐</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="lunch" name="lunch" autocomplete="off" value="" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item">
            <label for="dinner" class="layui-form-label">
                <span class="">晚餐</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="dinner" name="dinner" autocomplete="off" value="" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item">
            <div class="layui-input-block">
                <button class="layui-btn" type="submit">提交</button>
                <button class="layui-btn" type="button" onclick="history.back()">返回</button>
            </div>
        </div>
    </form>
</div>
</div>

</body>
</html>
