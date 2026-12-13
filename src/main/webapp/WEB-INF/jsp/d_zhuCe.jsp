<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>注册医生</title>
    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <link rel="stylesheet" href="/css/pg_btn.css">
    <script type="text/javascript" src="/js/jquery-3.6.0.min.js"></script>
    <style>
        .layui-input-block {
            display: flex;
            justify-content: start; /* 使按钮排列在一行 */
        }

        .layui-btn {
            margin-right: 10px; /* 设置按钮之间的间距 */
        }
        body {
            background-image: url('/img/blue.jpeg');
            background-size: cover;
            background-repeat: no-repeat;
            background-attachment: fixed;
        }

        .card {
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 4px 8px rgba(0,0,0,0.1);
            max-width: 500px;
            margin: 50px auto;
        }
    </style>
    <script src="/lib/layui/layui.js"></script>
    <script type="text/javascript" src="/js/xadmin.js"></script>
    
    <%--引入juery文件--%>
    <script src="/js/jquery-3.6.0.min.js"></script>
    
</head>

<body>

<div class="x-body">
    <div class="card">
        <%--把表单封装成一个Admin对象传给服务端--%>
        <form class="layui-form"  id="f_auto" method="post" enctype="multipart/form-data">
            <div class="layui-form-item">
                <label class="layui-form-label">注册时间：</label>
                <div class="layui-input-inline">
                    <input type="text" id="AddTime" name="AddTime" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="d_account" class="layui-form-label">
                    <span id="d_acc" class="">注册账号</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="d_account" name="d_account" autocomplete="off"  class="layui-input" placeholder="请输入账号">
                    <span id="div"></span>
                </div>
            </div>
            <div class="layui-form-item">
                <label for="d_pwd" class="layui-form-label">
                    <span class="">注册密码</span>
                </label>
                <div class="layui-input-inline">
                    <input type="password" id="d_pwd" name="d_pwd" autocomplete="off"  class="layui-input" placeholder="请输入密码">
                </div>
            </div>
            <div class="layui-form-item">
                <label for="d_name" class="layui-form-label">
                    <span class="">姓名</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="d_name" name="d_name" autocomplete="off"  class="layui-input" placeholder="请输入姓名">
                </div>
            </div>
            <div class="layui-form-item">
                <label class="layui-form-label">医生职称：</label>
                <div class="layui-input-block">
                    <select name="pro_title" class="layui-select">
                        <option value="">请选择职称</option>
                        <option value="助理医师">助理医师</option>
                        <option value="住院医师">住院医师</option>
                        <option value="主治医师">主治医师</option>
                        <option value="副主任医师">副主任医师</option>
                        <option value="主任医师">主任医师</option>
                    </select>
                </div>
            </div>
            <div class="layui-form-item">
                <label class="layui-form-label">
                    <span class="">性别</span>
                </label>
                <div class="layui-input-inline">
                    <input type="radio" id="zy" name="gender" value="男" title="男">
                    <input type="radio" id="wzy" name="gender" value="女" title="女">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="age" class="layui-form-label">
                    <span class="">年龄</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="age" name="age" autocomplete="off"  class="layui-input" placeholder="请输入年龄">
                </div>
            </div>
            <div class="layui-form-item">
                <label for="phone" class="layui-form-label">
                    <span class="">电话</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="phone" name="phone" autocomplete="off"  class="layui-input" placeholder="请输入电话">
                </div>
            </div>
            <div class="layui-form-item">
                <label for="email" class="layui-form-label">
                    <span class="">邮箱</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="email" name="email" autocomplete="off"  class="layui-input" placeholder="请输入邮箱">
                </div>
            </div>
            <div class="layui-form-item">
                <label for="id_card" class="layui-form-label">
                    <span class="">身份证号</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="id_card" name="id_card" autocomplete="off"  class="layui-input" placeholder="请输入身份证">
                </div>
            </div>
            <div class="layui-form-item">
                <label for="photo" class="layui-form-label">
                    <span class="">照片</span>
                </label>
                <div class="layui-input-inline">
                    <input type="file" id="photo" name="photofile" autocomplete="off"  class="layui-input">
                </div>
            </div>

            <div class="layui-form-item" id="btn_d_zc">
                <div class="layui-input-block">
                    <button class="layui-btn" type="submit">注册</button>
                    <button class="layui-btn" type="button" onclick="history.back()">返回</button>
                </div>
            </div>
        </form>
    </div>
</div>
   <script>
    window.onload = function(){
        var d = "";
        var ele;
        if (d == "男"){
            ele = document.querySelector("input[type='radio'][id='zy']");
        } else if (d == "女"){
            ele = document.querySelector("input[type='radio'][id='wzy']");
        }
        if (ele){
            ele.checked = true;
        }
    }
</script>
</body>
</html>
