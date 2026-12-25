<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%-- 本项目 web.xml 是 Servlet 2.3 描述符，JSP 的 EL 默认被忽略，
     所以用到 ${...} 的页面必须显式声明 isELIgnored="false" --%>
<html>
<head>
    <title>注册医生</title>
    <link rel="icon" href="/images/favicon.ico" sizes="32x32"/>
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
            box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
            max-width: 500px;
            margin: 50px auto;
        }

        /* 性别单选框：不依赖 layui 渲染，自己控制显示，保证一定可见可点 */
        .radio-group {
            display: flex;
            align-items: center;
            gap: 24px;
            height: 38px;
        }

        .radio-group label {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            margin: 0;
            font-size: 14px;
            color: #333;
            cursor: pointer;
        }

        .radio-group input[type="radio"] {
            /* 显式声明原生样式，避免被其他全局样式隐藏 */
            -webkit-appearance: radio;
            appearance: auto;
            display: inline-block !important;
            width: 16px !important;
            height: 16px !important;
            margin: 0;
            opacity: 1 !important;
            cursor: pointer;
        }

        /* 职称下拉框：与输入框保持同样的高度和边框；
           layui.css 里有 .layui-form select{display:none}，这里强制恢复原生下拉框显示 */
        .layui-form select.layui-input {
            display: block !important;
            height: 38px;
            line-height: 38px;
            padding: 0 10px;
            background-color: #fff;
        }

        /* 校验提示文字 */
        .tip {
            display: block;
            padding-top: 4px;
            font-size: 12px;
            line-height: 18px;
            color: #999;
        }

        .tip.err {
            color: #FF5722;
        }

        .tip.ok {
            color: #009688;
        }

        /* 照片预览框：尺寸固定、圆角，图片等比缩放不拉伸 */
        .photo-box {
            display: none; /* 未选择图片时隐藏 */
            width: 120px;
            height: 150px;
            margin-top: 10px;
            overflow: hidden;
            border: 1px solid #e6e6e6;
            border-radius: 10px;
            background: #fafafa;
        }

        .photo-box img {
            display: block;
            width: 100%;
            height: 100%;
            /* 等比缩放：短边填满、长边裁剪，图片不会被拉伸变形 */
            object-fit: cover;
        }
    </style>
</head>

<body>
<div class="x-body">
    <div class="card">
        <%-- 表单提交到控制器的注册方法；enctype 必须是 multipart/form-data 才能传文件 --%>
        <form class="layui-form" id="f_auto" method="post" enctype="multipart/form-data">
            <div class="layui-form-item">
                <label for="d_account" class="layui-form-label">
                    <span class="">注册账号</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="d_account" name="d_account" autocomplete="off" class="layui-input"
                           placeholder="请输入账号（不少于 6 位）">
                    <span id="accountTip" class="tip"></span>
                </div>
            </div>
            <div class="layui-form-item">
                <label for="d_pwd" class="layui-form-label">
                    <span class="">注册密码</span>
                </label>
                <div class="layui-input-inline">
                    <input type="password" id="d_pwd" name="d_pwd" autocomplete="off" class="layui-input"
                           placeholder="请输入密码（不少于 6 位）">
                    <span id="pwdTip" class="tip"></span>
                </div>
            </div>
            <div class="layui-form-item">
                <label for="d_name" class="layui-form-label">
                    <span class="">姓名</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="d_name" name="d_name" autocomplete="off" class="layui-input"
                           placeholder="请输入姓名（至少 2 个汉字）">
                    <span id="nameTip" class="tip"></span>
                </div>
            </div>
            <div class="layui-form-item">
                <label for="pro_title" class="layui-form-label">
                    <span class="">医生职称</span>
                </label>
                <div class="layui-input-inline">
                    <select id="pro_title" name="pro_title" class="layui-input">
                        <option value="">请选择职称</option>
                        <option value="助理医师">助理医师</option>
                        <option value="住院医师">住院医师</option>
                        <option value="主治医师">主治医师</option>
                        <option value="副主任医师">副主任医师</option>
                        <option value="主任医师">主任医师</option>
                    </select>
                    <span id="titleTip" class="tip"></span>
                </div>
            </div>
            <div class="layui-form-item">
                <label class="layui-form-label">
                    <span class="">性别</span>
                </label>
                <div class="layui-input-inline">
                    <%-- 原生单选框，不依赖 layui 渲染，打开页面就能看到 --%>
                    <div class="radio-group">
                        <label>
                            <input type="radio" id="zy" name="gender" value="男" checked>
                            <span>男</span>
                        </label>
                        <label>
                            <input type="radio" id="wzy" name="gender" value="女">
                            <span>女</span>
                        </label>
                    </div>
                    <span id="genderTip" class="tip"></span>
                </div>
            </div>
            <div class="layui-form-item">
                <label for="age" class="layui-form-label">
                    <span class="">年龄</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="age" name="age" autocomplete="off" class="layui-input"
                           placeholder="请输入年龄（0-150）">
                    <span id="ageTip" class="tip"></span>
                </div>
            </div>
            <div class="layui-form-item">
                <label for="phone" class="layui-form-label">
                    <span class="">电话</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="phone" name="phone" autocomplete="off" class="layui-input"
                           placeholder="请输入 11 位手机号">
                    <span id="phoneTip" class="tip"></span>
                </div>
            </div>
            <div class="layui-form-item">
                <label for="email" class="layui-form-label">
                    <span class="">邮箱</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="email" name="email" autocomplete="off" class="layui-input"
                           placeholder="例如 doctor@example.com">
                    <span id="emailTip" class="tip"></span>
                </div>
            </div>
            <div class="layui-form-item">
                <label for="id_card" class="layui-form-label">
                    <span class="">身份证号</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="id_card" name="id_card" autocomplete="off" maxlength="18"
                           class="layui-input" placeholder="请输入 18 位身份证号">
                    <span id="idCardTip" class="tip"></span>
                </div>
            </div>
            <div class="layui-form-item">
                <label for="photo" class="layui-form-label">
                    <span class="">照片</span>
                </label>
                <div class="layui-input-inline">
                    <%-- onchange：选择文件后立即用 FileReader 读取并预览 --%>
                    <input type="file" id="photo" name="photofile" accept="image/*"
                           class="layui-input" onchange="previewPhoto(this)">
                    <div class="photo-box" id="photoBox">
                        <img id="photoImg" alt="照片预览">
                    </div>
                    <span id="photoTip" class="tip"></span>
                </div>
            </div>
            <div class="layui-form-item" id="btn_d_zc">
                <div class="layui-input-block">
                    <button class="layui-btn" type="button" id="btnRegister">注册</button>
                    <button class="layui-btn" type="button" onclick="history.back()">返回</button>
                </div>
            </div>
        </form>
    </div>
</div>
<link rel="stylesheet" media="screen" href="/css/style.css">
<script>
    var contextPath = '${pageContext.request.contextPath}';

    // 设置某个输入框下的提示文字：ok=true 绿色，false 红色，空为灰色
    function setTip(id, msg, ok) {
        var $tip = $('#' + id);
        $tip.text(msg || '');
        $tip.removeClass('err ok');
        if (msg && ok === true) {
            $tip.addClass('ok');
        } else if (msg && ok === false) {
            $tip.addClass('err');
        }
    }

    // ---------- 照片预览 ----------
    function previewPhoto(input) {
        var box = document.getElementById('photoBox');
        var img = document.getElementById('photoImg');
        var file = input.files && input.files[0];
        if (!file) {
            // 未选择（或清空选择）时隐藏预览框
            box.style.display = 'none';
            img.src = '';
            return;
        }
        if (!/^image\//.test(file.type)) {
            setTip('photoTip', '请选择图片文件', false);
            box.style.display = 'none';
            input.value = '';
            return;
        }
        if (file.size > 5 * 1024 * 1024) {
            setTip('photoTip', '照片图片不能超过 5MB', false);
            box.style.display = 'none';
            input.value = '';
            return;
        }
        var reader = new FileReader();
        reader.onload = function (e) {
            img.src = e.target.result;
            box.style.display = 'block'; // 有图片才显示
        };
        reader.readAsDataURL(file);
        setTip('photoTip', '');
    }

    // ---------- 各字段校验：返回 null 表示通过，否则返回提示文字 ----------
    function checkAccount() {
        var v = $.trim($('#d_account').val());
        if (v === '') {
            return '注册账号不能为空';
        }
        if (v.length < 6) {
            return '注册账号不得低于 6 位';
        }
        return null;
    }

    function checkPwd() {
        var v = $.trim($('#d_pwd').val());
        if (v === '') {
            return '注册密码不能为空';
        }
        if (v.length < 6) {
            return '注册密码不得低于 6 位';
        }
        return null;
    }

    function checkName() {
        var v = $.trim($('#d_name').val());
        if (v === '') {
            return '姓名不能为空';
        }
        // 至少 2 个汉字
        if (!/^[\u4e00-\u9fa5]{2,}$/.test(v)) {
            return '姓名至少 2 个汉字';
        }
        return null;
    }

    function checkTitle() {
        var v = $.trim($('#pro_title').val());
        if (v === '') {
            return '请选择医生职称';
        }
        return null;
    }

    function checkGender() {
        if (!$('input[name="gender"]:checked').length) {
            return '请选择性别';
        }
        return null;
    }

    function checkAge() {
        var v = $.trim($('#age').val());
        if (v === '') {
            return '年龄不能为空';
        }
        if (!/^\d+$/.test(v)) {
            return '年龄必须是整数';
        }
        var n = parseInt(v, 10);
        if (n < 0 || n > 150) {
            return '年龄不得低于 0 岁且不得超过 150 岁';
        }
        return null;
    }

    function checkPhone() {
        var v = $.trim($('#phone').val());
        if (v === '') {
            return '电话不能为空';
        }
        if (!/^1[3-9]\d{9}$/.test(v)) {
            return '请输入正确的 11 位手机号';
        }
        return null;
    }

    function checkEmail() {
        var v = $.trim($('#email').val());
        if (v === '') {
            return '邮箱不能为空';
        }
        if (!/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(v)) {
            return '邮箱格式不正确，例如 doctor@example.com';
        }
        return null;
    }

    // 18 位身份证：格式（17 位数字 + 数字或 X）+ 出生日期 + 末位校验码
    function checkIdCard() {
        var v = $.trim($('#id_card').val()).toUpperCase();
        if (v === '') {
            return '身份证号不能为空';
        }
        if (!/^\d{17}[\dX]$/.test(v)) {
            return '身份证号必须是 18 位，前 17 位为数字，最后一位为数字或 X';
        }
        // 出生日期段（第 7-14 位）必须是真实存在的日期
        var y = parseInt(v.substr(6, 4), 10);
        var m = parseInt(v.substr(10, 2), 10);
        var d = parseInt(v.substr(12, 2), 10);
        var dt = new Date(y, m - 1, d);
        if (y < 1900 || dt.getFullYear() !== y || dt.getMonth() !== m - 1 || dt.getDate() !== d) {
            return '身份证号中的出生日期不合法';
        }
        // 校验码：前 17 位加权求和后取模，与最后一位比对
        var weight = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2];
        var checkCode = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'];
        var sum = 0;
        for (var i = 0; i < 17; i++) {
            sum += parseInt(v.charAt(i), 10) * weight[i];
        }
        if (checkCode[sum % 11] !== v.charAt(17)) {
            return '身份证号校验码不正确，请检查后重新输入';
        }
        return null;
    }

    function checkPhoto() {
        var input = document.getElementById('photo');
        var file = input.files && input.files[0];
        if (!file) {
            return '请选择照片图片';
        }
        return null;
    }

    // ---------- 失焦即时校验，体验更好 ----------
    $('#d_account').on('blur', function () {
        var err = checkAccount();
        if (err) {
            setTip('accountTip', err, false);
            return;
        }
        // 长度合规后再问服务端账号是否被注册
        $.ajax({
            url: contextPath + '/doctor/getDoctorByAcc.do',
            type: 'GET',
            data: {account: $.trim($('#d_account').val())},
            dataType: 'json',
            success: function (data) {
                setTip('accountTip', data.msg, !data.exists);
            }
        });
    });
    $('#d_pwd').on('blur', function () {
        var err = checkPwd();
        setTip('pwdTip', err, err ? false : true);
    });
    $('#d_name').on('blur', function () {
        var err = checkName();
        setTip('nameTip', err, err ? false : true);
    });
    $('#pro_title').on('change', function () {
        var err = checkTitle();
        setTip('titleTip', err, err ? false : true);
    });
    $('#age').on('blur', function () {
        var err = checkAge();
        setTip('ageTip', err, err ? false : true);
    });
    $('#phone').on('blur', function () {
        var err = checkPhone();
        setTip('phoneTip', err, err ? false : true);
    });
    $('#email').on('blur', function () {
        var err = checkEmail();
        setTip('emailTip', err, err ? false : true);
    });
    $('#id_card').on('blur', function () {
        var err = checkIdCard();
        setTip('idCardTip', err, err ? false : true);
    });

    // ---------- 点击注册：先查空项，再逐项校验，全部通过才提交 ----------
    $('#btnRegister').on('click', function () {
        // 1.非空检查：所有项都必填，有空项直接弹窗提醒，并聚焦第一个空项
        var required = [
            {id: 'd_account', label: '注册账号'},
            {id: 'd_pwd', label: '注册密码'},
            {id: 'd_name', label: '姓名'},
            {id: 'age', label: '年龄'},
            {id: 'phone', label: '电话'},
            {id: 'email', label: '邮箱'},
            {id: 'id_card', label: '身份证号'}
        ];
        var emptyLabels = [];
        var firstEmpty = null;
        for (var i = 0; i < required.length; i++) {
            if ($.trim($('#' + required[i].id).val()) === '') {
                emptyLabels.push(required[i].label);
                if (!firstEmpty) {
                    firstEmpty = $('#' + required[i].id);
                }
            }
        }
        // 校验函数返回 null 表示通过，返回文字表示未填/不合规
        if (checkTitle() !== null) {
            emptyLabels.push('医生职称');
        }
        if (checkGender() !== null) {
            emptyLabels.push('性别');
        }
        if (checkPhoto() !== null) {
            emptyLabels.push('照片');
        }
        if (emptyLabels.length > 0) {
            alert('还有必填项没有填写：' + emptyLabels.join('、'));
            if (firstEmpty) {
                firstEmpty.focus();
            }
            return;
        }

        // 2.逐项格式校验，把提示显示在对应输入框下方
        var checks = [
            {tip: 'accountTip', err: checkAccount()},
            {tip: 'pwdTip', err: checkPwd()},
            {tip: 'nameTip', err: checkName()},
            {tip: 'titleTip', err: checkTitle()},
            {tip: 'genderTip', err: checkGender()},
            {tip: 'ageTip', err: checkAge()},
            {tip: 'phoneTip', err: checkPhone()},
            {tip: 'emailTip', err: checkEmail()},
            {tip: 'idCardTip', err: checkIdCard()},
            {tip: 'photoTip', err: checkPhoto()}
        ];
        var firstError = null;
        for (var j = 0; j < checks.length; j++) {
            setTip(checks[j].tip, checks[j].err, checks[j].err ? false : true);
            if (checks[j].err && !firstError) {
                firstError = checks[j].err;
            }
        }
        if (firstError) {
            alert(firstError);
            return;
        }

        // 3.提交前再确认一次账号是否已被注册，避免失焦检测之后被人抢先注册
        $.ajax({
            url: contextPath + '/doctor/getDoctorByAcc.do',
            type: 'GET',
            data: {account: $.trim($('#d_account').val())},
            dataType: 'json',
            success: function (data) {
                if (data.exists) {
                    setTip('accountTip', data.msg, false);
                    alert(data.msg);
                    return;
                }
                submitRegister();
            },
            error: function () {
                alert('账号验证失败，请稍后重试');
            }
        });
    });

    // 用 FormData 打包表单（含文件），以 multipart/form-data 发送
    function submitRegister() {
        var formData = new FormData(document.getElementById('f_auto'));
        var $btn = $('#btnRegister').prop('disabled', true);
        $.ajax({
            url: contextPath + '/doctor/register.do',
            type: 'POST',
            data: formData,
            processData: false, // 不要让 jQuery 处理 FormData
            contentType: false, // 交给浏览器自动设置 multipart 边界
            dataType: 'json',
            success: function (result) {
                $btn.prop('disabled', false);
                if (result.success) {
                    alert('注册成功，即将返回登录页');
                    window.location.href = contextPath + '/index.jsp';
                } else {
                    alert(result.msg || '注册失败');
                }
            },
            error: function () {
                $btn.prop('disabled', false);
                alert('注册失败，请检查网络后重试');
            }
        });
    }
</script>
</body>
</html>
