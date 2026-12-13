<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>修改医生个人信息</title>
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

</head>

<body>

<div class="x-body">
    <div class="card">
        <%--把表单封装成一个Admin对象传给服务端--%>
        <form class="layui-form"  id="f_auto" method="post" enctype="multipart/form-data">
            <input type="hidden" value="" name="d_id" id="d_id" class="layui-input"/>
            <div class="layui-form-item">
                <label for="d_name" class="layui-form-label">
                    <span class="">姓名</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="d_name" name="d_name"
                           autocomplete="off" value="" class="layui-input">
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
           <%-- <div class="layui-form-item">
                <label for="pro_title" class="layui-form-label">
                    <span class="">职称</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="pro_title" name="pro_title"
                           autocomplete="off" value="" class="layui-input">
                </div>
            </div>--%>
            <div class="layui-form-item">
                <label class="layui-form-label">
                    <span>性别</span>
                </label>
                <div class="layui-input-inline">
                    <!-- 性别单选按钮 -->
                    <input type="radio" name="gender" value="男" title="男"
                           checked class="layui-input">
                    <input type="radio" name="gender" value="女" title="女"
                           checked class="layui-input">
                </div>
            </div>
            <div class="layui-form-item">
                <label for="age" class="layui-form-label">
                    <span class="">年龄</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="age" name="age"
                           autocomplete="off" value="" class="layui-input">
                </div>
            </div>
            <div class="layui-form-item">
                <label for="phone" class="layui-form-label">
                    <span class="">电话</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="phone" name="phone"
                           autocomplete="off" value="" class="layui-input">
                </div>
            </div>
            <div class="layui-form-item">
                <label for="email" class="layui-form-label">
                    <span class="">邮箱</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="email" name="email"
                           autocomplete="off" value="" class="layui-input">
                </div>
            </div>
            <div class="layui-form-item">
                <label for="id_card" class="layui-form-label">
                    <span class="">身份证号</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="id_card" name="id_card"
                           autocomplete="off" value="" class="layui-input">
                </div>
            </div>
            <div class="layui-form-item">
                <label for="photofile" class="layui-form-label">
                    <span class="">照片</span>
                </label>
                <div class="layui-input-inline">
                    <p><span><img width="200" height="230" src="/upload/"></span></p>
                    <input type="hidden" name="currentPhoto" value="">
                    <div class="layui-input-inline">
                        <input type="file" id="photofile" name="photofile" autocomplete="off" value=""multiple class="layui-input">
                    </div>
                </div>
            </div>
            <div class="layui-form-item" id="btn_d_xg">
                <div class="layui-input-block">
                    <button class="layui-btn" type="submit">修改</button>
                    <button class="layui-btn" type="button" onclick="history.back()">返回</button>
                </div>
            </div>
        </form>
    </div>
</div>
</body>
</html>
