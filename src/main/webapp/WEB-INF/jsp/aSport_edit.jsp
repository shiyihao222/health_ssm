<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>修改运动信息</title>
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
<%--    <script>
        layui.use(['form'], function(){
            var form = layui.form;
            // 假设这是从数据库获取的已选择锻炼项目的数组
            var selectedExerciseEvents = ['篮球','跑步','游泳'];
            // 遍历复选框并设置选中状态
            $('input[name="exercise_event"]').each(function() {
                var checkboxValue = $(this).val(); // 获取复选框的值（锻炼项目名称）
                // 检查数据库中是否有此项目，并设置选中状态
                if (selectedExerciseEvents.includes(checkboxValue)) {
                    $(this).prop('checked', true); // 设置checked属性为true
                }
            });
            // 渲染复选框，确保样式正确显示
            form.render('checkbox');
        });
    </script>--%>
</head>
<body>
<div class="x-body">
    <div class="card">
    <form class="layui-form" id="f_auto" method="post">
        <input type="hidden" value="" name="id" id="id" class="layui-input"/>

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

<%--        <div class="layui-form-item">
            <label class="layui-form-label">锻炼项目</label>
            <input type="text" id="exercise_event" name="exercise_event" value="">
        </div>--%>
        <div class="layui-form-item">
            <label for="exercise_event" class="layui-form-label">
                <span class="">锻炼项目</span>
            </label>
            <div class="layui-input-inline">
                <textarea id="exercise_event" name="exercise_event" autocomplete="off" class="layui-textarea"></textarea>
            </div>
        </div>
        <div class="layui-form-item">
            <label for="exercise_content" class="layui-form-label">
                <span class="">锻炼内容</span>
            </label>
            <div class="layui-input-inline">
                <textarea id="exercise_content" name="exercise_content" autocomplete="off" class="layui-textarea"></textarea>
            </div>
        </div>

        <div class="layui-form-item">
            <label for="exercise_duration" class="layui-form-label">
                <span class="">锻炼时长</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="exercise_duration" name="exercise_duration" autocomplete="off" value="" class="layui-input">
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
