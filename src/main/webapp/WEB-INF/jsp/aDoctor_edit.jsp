<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>修改医生信息</title>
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
</head>
<body>
<div class="x-body">
    <div class="card">
    <form class="layui-form" id="f_auto" method="post" enctype="multipart/form-data">
        <input type="hidden" value="" name="d_id" id="id" class="layui-input"/>

        <div class="layui-form-item">
            <label for="d_id" class="layui-form-label">
                <span class="">医生编号</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="d_id" name="d_id" autocomplete="off" value="" class="layui-input" readonly>
            </div>
        </div>

        <div class="layui-form-item">
            <label for="d_account" class="layui-form-label">
                <span class="">医生账号</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="d_account" name="d_account" autocomplete="off" value="" class="layui-input" >
            </div>
        </div>

        <div class="layui-form-item">
            <label for="d_name" class="layui-form-label">
                <span class="">医生姓名</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="d_name" name="d_name" autocomplete="off" value="" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item" pane="">
            <label class="layui-form-label">医生性别</label>
            <div class="layui-input-block">
                <input type="radio" name="gender" value="男" title="男" checked>
                <input type="radio" name="gender" value="女" title="女" checked>
            </div>
        </div>

        <div class="layui-form-item">
            <label for="d_pwd" class="layui-form-label">
                <span class="">医生密码</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="d_pwd" name="d_pwd" autocomplete="off" value="" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item">
            <label for="pro_title" class="layui-form-label">
                <span>医生职称</span>
            </label>
            <div class="layui-input-inline">
                <select id="pro_title" name="pro_title" lay-verify="">
                    <option value="">请选择职称</option>
                    <option value="助理医师" >助理医师</option>
                    <option value="住院医师" >住院医师</option>
                    <option value="主治医师" >主治医师</option>
                    <option value="副主任医师" >副主任医师</option>
                    <option value="主任医师" >主任医师</option>
                </select>
            </div>
        </div>

        <div class="layui-form-item">
            <label for="age" class="layui-form-label">
                <span class="">医生年龄</span>
            </label>
            <div class="layui-input-inline">
                <input type="number" id="age" name="age" autocomplete="off" value="" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item">
            <label for="id_card" class="layui-form-label">
                <span class="">身份证号</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="id_card" name="id_card" autocomplete="off" value="" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item">
            <label for="phone" class="layui-form-label">
                <span class="">联系电话</span>
            </label>
            <div class="layui-input-inline">
                <input type="number" id="phone" name="phone" autocomplete="off" value="" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item">
            <label for="email" class="layui-form-label">
                <span class="">电子邮箱</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="email" name="email" autocomplete="off" value="" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item">
            <label for="photofile" class="layui-form-label">
                <span class="">个人照片</span>
            </label>
            <div class="layui-input-inline">
                <p><span><img width="200" height="230" src="/upload/"></span></p>
                <input type="hidden" name="currentPhoto" value=""> <!-- 保存当前照片路径 -->
                <div class="layui-input-inline">
                    <input type="file" id="photofile" name="photofile" autocomplete="off" multiple class="layui-input">
                </div>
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
