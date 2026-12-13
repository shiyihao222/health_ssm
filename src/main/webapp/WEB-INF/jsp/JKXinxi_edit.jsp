<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>修改健康信息</title>
    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <link rel="stylesheet" href="/css/pg_btn.css">
    <script type="text/javascript" src="/js/jquery-3.6.0.min.js"></script>
    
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

    <script src="/lib/layui/layui.js"></script>
    <script type="text/javascript" src="/js/xadmin.js"></script>
    <script>
        layui.use('form', function() {
            var form = layui.form;
            form.render();
            var updateTimeInput = document.getElementById('updatetime');
            var now = new Date();
            var formattedTime = now.getFullYear() + '-' +
                ('0' + (now.getMonth() + 1)).slice(-2) + '-' +
                ('0' + now.getDate()).slice(-2) + ' ' +
                ('0' + now.getHours()).slice(-2) + ':' +
                ('0' + now.getMinutes()).slice(-2) + ':' +
                ('0' + now.getSeconds()).slice(-2);
            updateTimeInput.value = formattedTime;
        });
    </script>
</head>
<body>
<div class="x-body">
    <div class="card">
        <form class="layui-form" id="f_auto" method="post">
            <input type="hidden" value="" name="id" id="id" class="layui-input"/>
            <input type="hidden" value="" name="pageNow" id="pageNow" class="layui-input"/>

            <div class="layui-form-item">
                <label for="user.uid" class="layui-form-label">
                    <span class="">用户编号</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="user.uid" name="user.uid" autocomplete="off" value="" class="layui-input" readonly>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="user.name" class="layui-form-label">
                    <span class="">用户姓名</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="user.name" name="user.name" autocomplete="off" value="" class="layui-input" readonly>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="height" class="layui-form-label">
                    <span class="">身高(cm)：</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="height" name="height" autocomplete="off" value="" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="weight" class="layui-form-label">
                    <span class="">体重(kg)：</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="weight" name="weight" autocomplete="off" value="" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="blood_pressure" class="layui-form-label">
                    <span class="">血压</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="blood_pressure" name="blood_pressure" autocomplete="off" value="" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="heart_rate" class="layui-form-label">
                    <span class="">心率</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="heart_rate" name="heart_rate" autocomplete="off" value="" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="updatetime" class="layui-form-label">
                    <span class="">更新时间</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="updatetime" name="updatetime" autocomplete="off" class="layui-input" readonly>
                </div>
            </div>

            <div class="layui-form-item">
                <div class="layui-input-block">
                    <button class="layui-btn" type="submit">提交</button>
                    <button class="layui-btn layui-btn-primary" type="button" onclick="history.back()">返回</button>
                </div>
            </div>
        </form>
    </div>
</div>

</body>
</html>
