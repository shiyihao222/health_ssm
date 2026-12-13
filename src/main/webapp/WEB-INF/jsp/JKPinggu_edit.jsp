<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>修改健康评估</title>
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
            <input type="hidden" name="id" value="">
            <input type="hidden" name="pageNow" value="">
            <input type="hidden" name="uid" value="">
            <input type="hidden" name="d_id" value="">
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
                <label for="doctor.d_id" class="layui-form-label">
                    <span class="">医生编号：</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="doctor.d_id" name="doctor.d_id" autocomplete="off" value="" class="layui-input" readonly>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="doctor.d_name" class="layui-form-label">
                    <span class="">诊断医生：</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="doctor.d_name" name="doctor.d_name" autocomplete="off" value="" class="layui-input" readonly>
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">身体状况：</label>
                <div class="layui-input-block">
                    <select name="physical_state" class="layui-input">
                        <option value="稳定" >稳定</option>
                        <option value="危急" >危急</option>
                        <option value="恢复中" >恢复中</option>
                    </select>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="diagnostic_report" class="layui-form-label">
                    <span class="">诊断报告：</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="diagnostic_report" name="diagnostic_report" autocomplete="off" value="" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="analyse" class="layui-form-label">
                    <span class="">分析：</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="analyse" name="analyse" autocomplete="off" value="" class="layui-input">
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
