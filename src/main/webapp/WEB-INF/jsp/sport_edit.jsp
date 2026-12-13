<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html>
<head>
    <title>修改运动记录</title>
    <meta name="renderer" content="webkit|ie-comp|ie-stand">
    <meta http-equiv="X-UA-Compatible" content="IE=edge,chrome=1">
    <meta name="viewport" content="width=device-width,user-scalable=yes, minimum-scale=0.4, initial-scale=0.8,target-densitydpi=low-dpi" />

    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <script type="text/javascript" src="/js/jquery-3.6.0.min.js"></script>
    <script src="/lib/layui/layui.js"></script>
    <script type="text/javascript" src="/js/xadmin.js"></script>
    <script src="/layui_exts/excel.js"></script>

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
        .form-container {
            margin: 50px auto;
            padding: 20px;
            border: 1px solid #ddd;
            border-radius: 5px;
            width: 50%;
            background-color: #f9f9f9;
        }

        .form-container h2 {
            text-align: center;
            margin-bottom: 20px;
        }

        .form-container .form-group {
            margin-bottom: 15px;
        }

        .form-container label {
            display: block;
            margin-bottom: 5px;
        }

        .form-container input[type="text"],
        .form-container input[type="date"],
        .form-container input[type="time"],
        .form-container textarea {
            width: 100%;
            padding: 8px;
            border: 1px solid #ccc;
            border-radius: 4px;
            box-sizing: border-box;
        }

        .form-container button {
            width: 100%;
            padding: 10px;
            background-color: #009688;
            border: none;
            border-radius: 4px;
            color: white;
            font-size: 16px;
            cursor: pointer;
        }

        .form-container button:hover {
            background-color: #00796b;
        }

        .form-container .cancel-btn {
            background-color: #f44336;
        }

        .form-container .cancel-btn:hover {
            background-color: #d32f2f;
        }
    </style>
</head>
<body>
<div class="form-container">
    <h2>修改运动记录</h2>
    <form method="post">
        <input type="hidden" name="id" value="">

        <div class="form-group">
            <label for="user.uid">用户ID：</label>
            <input type="text" id="user.uid" name="user.uid" value="" readonly>
        </div>

        <div class="form-group">
            <label for="user.name">用户名称：</label>
            <input type="text" id="user.name" name="user.name" value="" readonly>
        </div>

        <div class="form-group">
            <label for="exercise_event">运动事件：</label>
            <input type="text" id="exercise_event" name="exercise_event" value="">
        </div>

        <div class="form-group">
            <label for="exercise_duration">运动时长：</label>
            <input type="text" id="exercise_duration" name="exercise_duration" value="">
        </div>

        <div class="form-group">
            <label for="exercise_content">运动内容：</label>
            <input type="text" id="exercise_content" name="exercise_content" value="">
        </div>

        <div class="form-group">
            <label for="addtime">时间：</label>
            <input type="text" id="addtime" name="addtime" value="" readonly>
        </div>

        <button type="submit">提交修改</button>
        <button type="button" class="cancel-btn" onclick="window.history.back();">取消</button>
    </form>
</div>
</body>
</html>
