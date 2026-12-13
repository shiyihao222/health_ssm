<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>问题回复</title>
    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <link rel="stylesheet" href="/css/pg_btn.css">
    <script type="text/javascript" src="/js/jquery-1.3.2.min.js"></script>
    <script src="/lib/layui/layui.js"></script>
    <script type="text/javascript" src="/js/xadmin.js"></script>
    <style>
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
            box-shadow: 0 4px 8px rgba(0,0,0,0.1);
            max-width: 600px;
            margin: 50px auto;
        }
    </style>
    <script>
        layui.use('form', function() {
            var form = layui.form;
            form.render();
            var addTimeInput = document.getElementById('AddTime');
            var now = new Date();
            var formattedTime = now.getFullYear() + '-' +
                ('0' + (now.getMonth() + 1)).slice(-2) + '-' +
                ('0' + now.getDate()).slice(-2) + ' ' +
                ('0' + now.getHours()).slice(-2) + ':' +
                ('0' + now.getMinutes()).slice(-2) + ':' +
                ('0' + now.getSeconds()).slice(-2);
            addTimeInput.value = formattedTime;
            restrictInput();
        });
    </script>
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
                <label for="ask" class="layui-form-label">
                    <span class="">问题描述</span>
                </label>
                <div class="layui-input-inline">
                    <textarea id="ask" name="ask" autocomplete="off" class="layui-textarea" readonly></textarea>
                </div>
            </div>

            <div class="layui-form-item" style="display: none;">
                <label for="doctor.d_id" class="layui-form-label">
                    <span class="">医生编号</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="doctor.d_id" name="doctor.d_id" autocomplete="off" value="" class="layui-input" readonly>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="reply" class="layui-form-label">
                    <span class="">问题回复</span>
                </label>
                <div class="layui-input-inline">
                    <textarea id="reply" name="reply" autocomplete="off" class="layui-textarea"></textarea>
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">回复时间</label>
                <div class="layui-input-inline">
                    <input type="text" id="AddTime" name="AddTime" class="layui-input" readonly>
                </div>
            </div>

            <div class="layui-form-item">
                <div class="layui-input-block">
                    <button class="layui-btn" type="submit">提交</button>
                </div>
            </div>
        </form>
    </div>
</div>

</body>
</html>
