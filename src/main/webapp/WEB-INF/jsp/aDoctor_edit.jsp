<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    // 查询条件：编辑完成后要回到带条件的列表，条件需要 URL 编码
    Object editKeywordAttr = request.getAttribute("keyword");
    String editKeyword = (editKeywordAttr == null) ? "" : editKeywordAttr.toString().trim();
    String editKeywordPath = "";
    if (!editKeyword.isEmpty()) {
        editKeywordPath = "/" + java.net.URLEncoder.encode(editKeyword, "UTF-8").replace("+", "%20");
    }
    request.setAttribute("keywordPath", editKeywordPath);

    // 照片访问路径：新注册医生存的是 /upload/xxx，旧数据可能只存文件名
    com.syh.pojo.Doctor editDoctor = (com.syh.pojo.Doctor) request.getAttribute("doctor");
    String photo = (editDoctor == null || editDoctor.getPhoto() == null) ? "" : editDoctor.getPhoto().trim();
    String photoUrl = "";
    if (!photo.isEmpty()) {
        if (photo.startsWith("http://") || photo.startsWith("https://") || photo.startsWith("/")) {
            photoUrl = photo;
        } else {
            photoUrl = "/upload/" + photo;
        }
    }
    request.setAttribute("photoUrl", photoUrl);
%>
<html>
<head>
    <title>修改医生信息</title>
    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/layui/css/layui.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <link rel="stylesheet" href="/css/pg_btn.css">
    <script type="text/javascript" src="/js/jquery-1.3.2.min.js"></script>
    <script src="/layui/layui.js"></script>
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

        /* 职称下拉框：layui 全局样式会隐藏原生 select，这里强制显示并与输入框样式统一 */
        .layui-form select.layui-input {
            display: block !important;
            height: 38px;
            line-height: 38px;
            padding: 0 10px;
            background-color: #fff;
        }

        /* 头像预览框：与注册页一致，尺寸固定、圆角，图片等比缩放不拉伸 */
        .photo-box {
            display: none; /* 没有头像时隐藏 */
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
    <script>
        // 18 位身份证校验：格式 + 出生日期 + 校验码
        function isValidIdCard(v) {
            v = $.trim(v).toUpperCase();
            if (!/^\d{17}[\dX]$/.test(v)) {
                return false;
            }
            var y = parseInt(v.substr(6, 4), 10);
            var m = parseInt(v.substr(10, 2), 10);
            var d = parseInt(v.substr(12, 2), 10);
            var dt = new Date(y, m - 1, d);
            if (y < 1900 || dt.getFullYear() !== y || dt.getMonth() !== m - 1 || dt.getDate() !== d) {
                return false;
            }
            var weight = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2];
            var checkCode = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'];
            var sum = 0;
            for (var i = 0; i < 17; i++) {
                sum += parseInt(v.charAt(i), 10) * weight[i];
            }
            return checkCode[sum % 11] === v.charAt(17);
        }

        // 头像预览：选择文件后立即用 FileReader 读取并显示在预览框（与注册页逻辑一致）
        // 编辑时取消选择或选到非法文件，保留原有头像预览
        function previewPhoto(input) {
            var box = document.getElementById('photoBox');
            var img = document.getElementById('photoImg');
            var file = input.files && input.files[0];
            if (!file) {
                return;
            }
            if (!/^image\//.test(file.type)) {
                alert('请选择图片文件');
                input.value = '';
                return;
            }
            if (file.size > 5 * 1024 * 1024) {
                alert('头像图片不能超过 5MB');
                input.value = '';
                return;
            }
            var reader = new FileReader();
            reader.onload = function (e) {
                img.src = e.target.result;
                box.style.display = 'block'; // 有图片才显示
            };
            reader.readAsDataURL(file);
        }

        $(function () {
            // 渲染性别单选框（layui 会隐藏原生单选框并生成自定义样式）
            layui.use('form', function () {
                layui.form.render('radio');
            });

            // 服务端校验失败时会带回提示消息（flash 属性），直接弹出来
            var msg = '<c:out value="${msg}"/>';
            if (msg) {
                alert(msg);
            }

            // 提交前做非空和格式校验
            $('#f_auto').submit(function () {
                var account = $.trim($('#d_account').val());
                var name = $.trim($('#d_name').val());
                var pwd = $.trim($('#d_pwd').val());
                var gender = $('input[name="gender"]:checked').val();
                var title = $.trim($('#pro_title').val());
                var age = $.trim($('#age').val());
                var idCard = $.trim($('#id_card').val());
                var phone = $.trim($('#phone').val());
                var email = $.trim($('#email').val());
                var fileInput = document.getElementById('photofile');
                var file = fileInput.files && fileInput.files[0];

                if (!account) { alert('请输入医生账号'); return false; }
                if (account.length < 6) { alert('医生账号不得低于 6 位'); return false; }
                if (!name) { alert('请输入医生姓名'); return false; }
                if (!/^[\u4e00-\u9fa5]{2,}$/.test(name)) { alert('姓名至少 2 个汉字'); return false; }
                if (!gender) { alert('请选择医生性别'); return false; }
                if (!pwd) { alert('请输入医生密码'); return false; }
                if (pwd.length < 6) { alert('医生密码不得低于 6 位'); return false; }
                if (!title) { alert('请选择医生职称'); return false; }
                if (!age) { alert('请输入医生年龄'); return false; }
                if (!/^\d+$/.test(age) || parseInt(age, 10) < 0 || parseInt(age, 10) > 150) {
                    alert('年龄不得低于 0 岁且不得超过 150 岁'); return false;
                }
                if (!idCard) { alert('请输入身份证号'); return false; }
                if (!isValidIdCard(idCard)) { alert('身份证号不合规，请检查后重新输入'); return false; }
                if (!phone) { alert('请输入联系电话'); return false; }
                if (!/^1[3-9]\d{9}$/.test(phone)) { alert('请输入正确的 11 位手机号码'); return false; }
                if (!email) { alert('请输入电子邮箱'); return false; }
                if (!/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(email)) {
                    alert('请输入正确的邮箱地址'); return false;
                }
                if (file) {
                    if (!/^image\//.test(file.type)) { alert('请选择图片文件'); return false; }
                    if (file.size > 5 * 1024 * 1024) { alert('头像图片不能超过 5MB'); return false; }
                }
                return true;
            });
        });
    </script>
</head>
<body>
<div class="x-body">
    <div class="card">
    <form class="layui-form" id="f_auto" method="post" enctype="multipart/form-data"
          action="${pageContext.request.contextPath}/doctor/updateDoctor/${pageNum}${keywordPath}.do">
        <input type="hidden" value="${doctor.d_id}" name="d_id" id="id" class="layui-input"/>

        <div class="layui-form-item">
            <label for="d_id" class="layui-form-label">
                <span class="">医生编号</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="d_id" value="${doctor.d_id}" autocomplete="off" class="layui-input" readonly>
            </div>
        </div>

        <div class="layui-form-item">
            <label for="d_account" class="layui-form-label">
                <span class="">医生账号</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="d_account" name="d_account" autocomplete="off"
                       value="<c:out value='${doctor.d_account}'/>" class="layui-input" >
            </div>
        </div>

        <div class="layui-form-item">
            <label for="d_name" class="layui-form-label">
                <span class="">医生姓名</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="d_name" name="d_name" autocomplete="off"
                       value="<c:out value='${doctor.d_name}'/>" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item" pane="">
            <label class="layui-form-label">医生性别</label>
            <div class="layui-input-block">
                <input type="radio" name="gender" value="男" title="男"
                       <c:if test="${doctor.gender == '男'}">checked</c:if>>
                <input type="radio" name="gender" value="女" title="女"
                       <c:if test="${doctor.gender == '女'}">checked</c:if>>
            </div>
        </div>

        <div class="layui-form-item">
            <label for="d_pwd" class="layui-form-label">
                <span class="">医生密码</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="d_pwd" name="d_pwd" autocomplete="off"
                       value="<c:out value='${doctor.d_pwd}'/>" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item">
            <label for="pro_title" class="layui-form-label">
                <span>医生职称</span>
            </label>
            <div class="layui-input-inline">
                <select id="pro_title" name="pro_title" lay-verify="" class="layui-input">
                    <option value="">请选择职称</option>
                    <option value="助理医师" <c:if test="${doctor.pro_title == '助理医师'}">selected</c:if>>助理医师</option>
                    <option value="住院医师" <c:if test="${doctor.pro_title == '住院医师'}">selected</c:if>>住院医师</option>
                    <option value="主治医师" <c:if test="${doctor.pro_title == '主治医师'}">selected</c:if>>主治医师</option>
                    <option value="副主任医师" <c:if test="${doctor.pro_title == '副主任医师'}">selected</c:if>>副主任医师</option>
                    <option value="主任医师" <c:if test="${doctor.pro_title == '主任医师'}">selected</c:if>>主任医师</option>
                </select>
            </div>
        </div>

        <div class="layui-form-item">
            <label for="age" class="layui-form-label">
                <span class="">医生年龄</span>
            </label>
            <div class="layui-input-inline">
                <input type="number" id="age" name="age" autocomplete="off"
                       value="${doctor.age}" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item">
            <label for="id_card" class="layui-form-label">
                <span class="">身份证号</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="id_card" name="id_card" autocomplete="off" maxlength="18"
                       value="<c:out value='${doctor.id_card}'/>" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item">
            <label for="phone" class="layui-form-label">
                <span class="">联系电话</span>
            </label>
            <div class="layui-input-inline">
                <input type="number" id="phone" name="phone" autocomplete="off"
                       value="<c:out value='${doctor.phone}'/>" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item">
            <label for="email" class="layui-form-label">
                <span class="">电子邮箱</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="email" name="email" autocomplete="off"
                       value="<c:out value='${doctor.email}'/>" class="layui-input">
            </div>
        </div>

        <div class="layui-form-item">
            <label for="photofile" class="layui-form-label">
                <span class="">头像</span>
            </label>
            <div class="layui-input-inline">
                <%-- onchange：选择文件后立即用 FileReader 读取并替换预览（与注册页一致） --%>
                <input type="file" id="photofile" name="photofile" accept="image/*" autocomplete="off"
                       class="layui-input" onchange="previewPhoto(this)">
                <div class="photo-box" id="photoBox" <c:if test="${not empty photoUrl}">style="display:block;"</c:if>>
                    <img id="photoImg" alt="头像预览" <c:if test="${not empty photoUrl}">src="<c:out value='${photoUrl}'/>" onerror="this.onerror=null;this.parentNode.style.display='none';"</c:if>>
                </div>
            </div>
        </div>

        <div class="layui-form-item">
            <div class="layui-input-block">
                <button class="layui-btn" type="submit">提交</button>
                <button class="layui-btn" type="button"
                        onclick="location.href='${pageContext.request.contextPath}/doctor/getDoctorPage/${pageNum}${keywordPath}.do'">返回</button>
            </div>
        </div>
    </form>
    </div>
</div>

</body>
</html>
