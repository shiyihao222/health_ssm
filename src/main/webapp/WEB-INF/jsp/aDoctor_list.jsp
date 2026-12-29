<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%
    // 查询条件（医生编号/账号/姓名）：生成 URL 路径片段，供翻页、编辑、删除后的跳转复用
    Object doctorKeywordAttr = request.getAttribute("keyword");
    String doctorKeyword = (doctorKeywordAttr == null) ? "" : doctorKeywordAttr.toString().trim();
    String doctorKeywordPath = "";
    if (!doctorKeyword.isEmpty()) {
        doctorKeywordPath = "/" + java.net.URLEncoder.encode(doctorKeyword, "UTF-8").replace("+", "%20");
    }
    request.setAttribute("keywordPath", doctorKeywordPath);
%>

<html>
<head>
    <title>医生管理</title>
    <meta name="renderer" content="webkit|ie-comp|ie-stand">
    <meta http-equiv="X-UA-Compatible" content="IE=edge,chrome=1">
    <meta name="viewport" content="width=device-width,user-scalable=yes, minimum-scale=0.4, initial-scale=0.8,target-densitydpi=low-dpi" />
    <%--<meta http-equiv="Cache-Control" content="no-siteapp" />--%>

    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/layui/css/layui.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <script type="text/javascript" src="/js/jquery-1.3.2.min.js"></script>
    <script src="/layui/layui.js"></script>
    <script type="text/javascript" src="/js/xadmin.js"></script>
    <script src="/layui_exts/excel.js"></script>
    <style>
        body {
            background-image: url('/img/mibai2.jpeg');
            background-size: cover;
            background-repeat: no-repeat;
            background-attachment: fixed;
        }
        /*分页按钮样式*/
        .page-go-form {
            width: 200px;
            display: flex;
            align-items: center;
            justify-content: flex-end;
        }

        .page-bar {
            display: flex;
            justify-content: space-between;
            align-items: center;
            width: 100%;
            height: 30px;
        }

        .page-num-ul {
            display: flex;
            align-items: center;
            font-size: 14px;
            margin: 0;
            padding-left: 20px;
            list-style: none;
        }

        .pg_a {
            margin: 0 5px;
            text-decoration: none;
        }

        .pg_a:hover {
            color: #00a4ac;
        }

        #inputPage {
            width: 50px;
        }

        .page-btn {
            margin: 0 3px;
            width: 50px;
            cursor: pointer;
            color: #ffffff;
            background-color: #009688;
            border: none;
        }

        .page-btn:hover {
            opacity: 0.7;
            background-color: #009688;
        }

        #f_auto {
            margin: 0 auto;
            margin-top: 40px;
            width: 400px;
        }

        #btn_on {
            width: 260px;
            margin-left: 45px;
        }

        .f_sp {
            letter-spacing: 16px;
        }

        /* 职称下拉框：layui 全局样式会隐藏原生 select，这里强制显示并与输入框样式统一 */
        .layui-form select.layui-input {
            display: block !important;
            height: 38px;
            line-height: 38px;
            padding: 0 10px;
            background-color: #fff;
        }

        /* 头像预览框：与注册页一致，固定尺寸、圆角，图片等比缩放不拉伸 */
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

        /* 列表中头像缩略图 */
        .avatar-thumb {
            width: 50px;
            height: 50px;
            object-fit: cover;
            border-radius: 6px;
            border: 1px solid #e6e6e6;
            cursor: pointer;
            vertical-align: middle;
        }

        .avatar-none {
            color: #999;
            font-size: 12px;
        }

        /* 添加弹框表单区域：内容过多时在弹框内滚动，避免弹框高度超出浏览器视口 */
        .modal-scroll {
            max-height: 64vh;
            overflow-y: auto;
            padding-right: 8px;
        }
    </style>
    <style type="text/css">
        .layui-table{
            text-align: center;
        }
        .layui-table th{
            text-align: center;
        }
    </style>

</head>

<body>
<div class="x-nav">
      <span class="layui-breadcrumb">
        <a href="">首页</a>
        <a>医生列表</a>
      </span>
    <a class="layui-btn layui-btn-small" style="line-height:1.6em;margin-top:3px;float:right" title="刷新">
        <i class="layui-icon" style="line-height:30px">ဂ</i>
    </a>
</div>
<div class="x-body">
    <div class="layui-row">
        <form class="layui-form layui-col-md12 x-so" id="searchForm">
            <input class="layui-input" type="text" placeholder="请输入医生ID" name="d_id" id="d_id"
                   value="<c:out value='${keyword}'/>">
            <button class="layui-btn"  lay-submit="" lay-filter="search"><i class="layui-icon">&#xe615;</i></button>
        </form>
    </div>
    <%-- 保存当前查询条件和页码，供翻页/编辑/删除使用 --%>
    <input type="hidden" id="currentKeyword" value="<c:out value='${keyword}'/>"/>
    <input type="hidden" id="currentPage" value="${page.pageNum}"/>

    <xblock>
        <button id="addAppartusBtn" class="layui-btn layui-btn-normal"> <i class="layui-icon">&#xe654;</i>添加</button>
        <span class="x-right" style="line-height:40px">共有数据： ${page.total} 条，本页显示 ${fn:length(page.list)} 条</span>
    </xblock>

    <%--表格数据--%>
    <table class="layui-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>创建时间</th>
            <th>医生账号</th>
            <th>医生姓名</th>
            <th>头像</th>
            <th>性别</th>
            <th>密码</th>
            <th>职称</th>
            <th>年龄</th>
            <th>联系方式</th>
            <th>电子邮箱</th>
            <th>身份证号</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="d">
            <tr>
                <td class="id">${d.d_id}</td>
                <td><fmt:formatDate value="${d.addtime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                <td><c:out value="${d.d_account}"/></td>
                <td><c:out value="${d.d_name}"/></td>
                <td>
                    <c:choose>
                        <c:when test="${empty d.photo}">
                            <span class="avatar-none">暂无头像</span>
                        </c:when>
                        <c:otherwise>
                            <%-- 头像访问路径：新数据存 /upload/xxx，旧数据可能只存文件名 --%>
                            <c:set var="dPhoto" value="${fn:trim(d.photo)}"/>
                            <c:choose>
                                <c:when test="${fn:startsWith(dPhoto, 'http://') or fn:startsWith(dPhoto, 'https://') or fn:startsWith(dPhoto, '/')}">
                                    <c:set var="dPhotoUrl" value="${dPhoto}"/>
                                </c:when>
                                <c:otherwise>
                                    <c:set var="dPhotoUrl" value="/upload/${dPhoto}"/>
                                </c:otherwise>
                            </c:choose>
                            <img class="avatar-thumb" src="<c:out value='${dPhotoUrl}'/>"
                                 data-src="<c:out value='${dPhotoUrl}'/>" alt="头像" title="点击查看大图"
                                 onerror="this.onerror=null;this.style.display='none';this.nextElementSibling.style.display='inline';">
                            <span class="avatar-none" style="display:none;">暂无头像</span>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td><c:out value="${d.gender}"/></td>
                <td><c:out value="${d.d_pwd}"/></td>
                <td><c:out value="${d.pro_title}"/></td>
                <td>${d.age}</td>
                <td><c:out value="${d.phone}"/></td>
                <td><c:out value="${d.email}"/></td>
                <td><c:out value="${d.id_card}"/></td>
                <td class="td-manage">
                    <a title="AI分析" class="aiAnalyze" href="javascript:;" data-id="${d.d_id}">
                        <i class="layui-icon">&#xe63a;</i>
                    </a>
                    <a title="编辑" class="updateEdit" href="javascript:;"
                       data-id="${d.d_id}" data-page="${page.pageNum}">
                        <i class="layui-icon">&#xe642;</i>
                    </a>
                    <a title="删除" class="deleteDoctor" href="javascript:;" data-id="${d.d_id}">
                        <i class="layui-icon">&#xe640;</i>
                    </a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr>
                <td colspan="13">暂无数据</td>
            </tr>
        </c:if>
        </tbody>
    </table>

    <%--添加模态框--%>
    <div class="layui-row" id="addModal" style="display: none">
        <div class="layui-col-md10 modal-scroll" style="padding: 20px; width: 100%; box-sizing: border-box;">
            <form class="layui-form" id="addPatientForm" method="post" enctype="multipart/form-data">
                <div class="layui-form-item">
                    <label class="layui-form-label">医生账号：</label>
                    <div class="layui-input-block">
                        <input type="text" id="d_account" name="d_account" class="layui-input" placeholder="请输入医生编号">
                        <span id="div"></span>
                    </div>
                </div>
                <div class="layui-form-item">
                    <label class="layui-form-label">医生姓名：</label>
                    <div class="layui-input-block">
                        <input type="text" name="d_name" id="d_name" class="layui-input" placeholder="请输入医生姓名">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">医生性别：</label>
                    <div class="layui-input-block">
                        <input type="radio" name="gender" value="男" title="男">
                        <input type="radio" name="gender" value="女" title="女">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">医生密码：</label>
                    <div class="layui-input-block">
                        <input type="text" name="d_pwd" id="d_pwd" class="layui-input" placeholder="请输入密码">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">医生职称：</label>
                    <div class="layui-input-block">
                        <select name="pro_title" id="pro_title" class="layui-input">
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
                    <label class="layui-form-label">医生年龄：</label>
                    <div class="layui-input-block">
                        <input type="number" name="age" id="age" class="layui-input" placeholder="请输入年龄">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">身份证号：</label>
                    <div class="layui-input-block">
                        <input type="text" name="id_card" id="id_card" maxlength="18" class="layui-input" placeholder="请输入身份证号">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">联系方式：</label>
                    <div class="layui-input-block">
                        <input type="number" name="phone" id="phone" class="layui-input" placeholder="请输入联系方式">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">电子邮箱：</label>
                    <div class="layui-input-block">
                        <input type="text" name="email" id="email" class="layui-input" placeholder="请输入电子邮箱">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">头像：</label>
                    <div class="layui-input-block">
                        <%-- onchange：选择文件后立即用 FileReader 读取并预览（与注册页一致） --%>
                        <input type="file" name="photofile" id="photofile" accept="image/*" class="layui-input"
                               autocomplete="off" onchange="previewAddPhoto(this)">
                        <div class="photo-box" id="addPhotoBox">
                            <img id="addPhotoImg" alt="头像预览">
                        </div>
                        <span id="addPhotoTip" class="tip"></span>
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">创建时间：</label>
                    <div class="layui-input-block">
                        <input type="text" id="AddTime" name="AddTime" class="layui-input">
                    </div>
                </div>

                <div class="layui-form-item" style="text-align: center">
                    <div class="layui-input-block">
                        <!-- 点击按钮时触发表单提交 -->
                        <button type="submit" class="layui-btn layui-btn-normal">提交</button>
                    </div>
                </div>
            </form>
        </div>
    </div>
    <div class="page-bar" id="pg_div">
        <ul class="page-num-ul">
            <li class="pg-li">共 ${page.total} 条记录&nbsp;&nbsp;第 ${page.pageNum}/${page.pages} 页

                    <a class="pg_a" href="${pageContext.request.contextPath}/doctor/getDoctorPage/1${keywordPath}.do">首页</a>
                    <a class="pg_a" href="${pageContext.request.contextPath}/doctor/getDoctorPage/${page.prePage}${keywordPath}.do">上一页</a>

                    <a class="pg_a" href="${pageContext.request.contextPath}/doctor/getDoctorPage/${page.nextPage}${keywordPath}.do">下一页</a>
                    <a class="pg_a" href="${pageContext.request.contextPath}/doctor/getDoctorPage/${page.pages}${keywordPath}.do">最后一页</a>

            </li>
        </ul>
        <ul class="page-go-form"><label>跳转至</label>
            <input type="text" name="inputPage" id="inputPage" class="page-key" />页
            <button type="button" class="page-btn" id="goPageBtn">GO</button>
        </ul>
    </div>
</div>
<script>
    // 项目上下文路径（部署在 ROOT 时为空字符串）
    var contextPath = '${pageContext.request.contextPath}';
    // 当前打开的 layui layer 对象和索引
    var currentLayer = null;
    var currentIndex = null;
    // 防止重复点击“提交”导致插入多条记录
    var submitting = false;

    // ===== 查询条件相关（翻页、编辑、删除都要带上条件） =====
    function currentKeyword() {
        return $.trim($('#currentKeyword').val());
    }

    // 条件对应的路径片段：有条件时返回 “/编码后的条件”，否则返回空串
    function keywordPath() {
        var keyword = currentKeyword();
        return keyword ? '/' + encodeURIComponent(keyword) : '';
    }

    // 拼接分页列表地址（带查询条件）
    function listUrl(pageNum) {
        return contextPath + '/doctor/getDoctorPage/' + pageNum + keywordPath() + '.do';
    }

    $(function () {
        // 1. 编辑：确认后带着查询条件跳到编辑页
        // 注意：页面用的是 jQuery 1.3.2，不支持 $(document).on(...) 和 .data() 读 data-*，
        // 所以直接给已有的行元素绑定 click，并用 attr 取值。
        $('.updateEdit').click(function () {
            editDoctor($(this).attr('data-id'), $(this).attr('data-page'));
        });

        // 2. 删除：确认后用 AJAX 删除，删除后仍停留在当前查询结果页
        $('.deleteDoctor').click(function () {
            deleteDoctor($(this).attr('data-id'));
        });

        // 2.1 AI分析：弹层打开分析页（iframe），展示身份证解析结果与AI面相分析
        $('.aiAnalyze').click(function () {
            aiAnalyze($(this).attr('data-id'));
        });

        // 3. 添加表单提交：先校验，再通过 AJAX 提交到控制器
        $('#addPatientForm').submit(function () {
            submitAdd();
            return false;
        });

        // 4. 页码跳转：点击 GO 或在输入框按回车
        var totalPages = ${page.pages};
        $('#goPageBtn').click(function () {
            goToPage(totalPages);
        });
        $('#inputPage').keydown(function (event) {
            if (event.keyCode === 13) {
                goToPage(totalPages);
            }
        });
    });

    // ===== 添加医生 =====
    layui.use(['layer', 'form'], function () {
        var layer = layui.layer;
        var form = layui.form;

        // 条件查询：按医生编号/账号/姓名筛选，返回第 1 页
        form.on('submit(search)', function () {
            var keyword = $.trim($('#d_id').val());
            window.location.href = contextPath + '/doctor/getDoctorPage/1'
                + (keyword ? '/' + encodeURIComponent(keyword) : '') + '.do';
            return false;
        });

        // 点击“添加”按钮：弹出添加模态框
        $('#addAppartusBtn').click(function () {
            if (currentIndex !== null) {
                return; // 已经打开，避免重复弹层
            }
            // 创建时间由数据库在保存时自动生成，这里只做展示
            $('#AddTime').val(nowText());

            currentLayer = layer;
            currentIndex = layer.open({
                type: 1,                    // 弹框层级：1 表示页面层
                title: '添加医生',            // 标题
                area: ['520px', 'auto'],    // 模态框大小：高度随内容自适应，内容过多时在表单区域内滚动
                content: $('#addModal'),    // 模态框文本内容
                // 关闭弹层后把模态框重新隐藏，避免表单残留在页面上
                end: function () {
                    $('#addModal').hide();
                    $('#addPatientForm')[0].reset();
                    $('#addPhotoBox').hide();
                    $('#addPhotoImg').attr('src', '');
                    $('#addPhotoTip').text('').removeClass('err ok');
                    form.render('radio');
                    currentLayer = null;
                    currentIndex = null;
                }
            });
            // layui 会隐藏原生单选框并渲染自定义样式，这里渲染一次让性别单选框显示出来
            form.render('radio');
        });

        // 点击列表中的头像缩略图，弹出大图预览
        $('.avatar-thumb').click(function () {
            var src = $(this).attr('data-src');
            layer.open({
                type: 1,
                title: '头像预览',
                area: ['auto', 'auto'],
                shadeClose: true,
                content: '<img src="' + src + '" alt="头像预览" '
                    + 'style="display:block;max-width:320px;max-height:400px;">'
            });
        });
    });

    // ===== 头像预览（与注册页 u_zhuCe.jsp 逻辑一致） =====
    function previewAddPhoto(input) {
        var box = document.getElementById('addPhotoBox');
        var img = document.getElementById('addPhotoImg');
        var file = input.files && input.files[0];
        if (!file) {
            // 未选择（或清空选择）时隐藏预览框
            box.style.display = 'none';
            img.src = '';
            return;
        }
        if (!/^image\//.test(file.type)) {
            setAddPhotoTip('请选择图片文件', false);
            box.style.display = 'none';
            input.value = '';
            return;
        }
        if (file.size > 5 * 1024 * 1024) {
            setAddPhotoTip('头像图片不能超过 5MB', false);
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
        setAddPhotoTip('');
    }

    // 设置头像提示文字：ok=true 绿色，false 红色，空为灰色
    function setAddPhotoTip(msg, ok) {
        var $tip = $('#addPhotoTip');
        $tip.text(msg || '');
        $tip.removeClass('err ok');
        if (msg && ok === false) {
            $tip.addClass('err');
        } else if (msg && ok === true) {
            $tip.addClass('ok');
        }
    }

    // 当前时间文本，用于模态框里的“创建时间”展示
    function nowText() {
        var now = new Date();
        var pad = function (n) {
            return n < 10 ? '0' + n : '' + n;
        };
        return now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate())
            + ' ' + pad(now.getHours()) + ':' + pad(now.getMinutes()) + ':' + pad(now.getSeconds());
    }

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

    // 提交添加：非空/格式校验 + AJAX（含文件上传）
    function submitAdd() {
        if (submitting) {
            return;
        }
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

        if (!account) { alert('请输入医生账号'); return; }
        if (account.length < 6) { alert('医生账号不得低于 6 位'); return; }
        if (!name) { alert('请输入医生姓名'); return; }
        if (!/^[\u4e00-\u9fa5]{2,}$/.test(name)) { alert('姓名至少 2 个汉字'); return; }
        if (!gender) { alert('请选择医生性别'); return; }
        if (!pwd) { alert('请输入医生密码'); return; }
        if (pwd.length < 6) { alert('医生密码不得低于 6 位'); return; }
        if (!title) { alert('请选择医生职称'); return; }
        if (!age) { alert('请输入医生年龄'); return; }
        if (!/^\d+$/.test(age) || parseInt(age, 10) < 0 || parseInt(age, 10) > 150) {
            alert('年龄不得低于 0 岁且不得超过 150 岁'); return;
        }
        if (!idCard) { alert('请输入身份证号'); return; }
        if (!isValidIdCard(idCard)) { alert('身份证号不合规，请检查后重新输入'); return; }
        if (!phone) { alert('请输入联系方式'); return; }
        if (!/^1[3-9]\d{9}$/.test(phone)) { alert('请输入正确的 11 位手机号码'); return; }
        if (!email) { alert('请输入电子邮箱'); return; }
        if (!/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(email)) {
            alert('请输入正确的邮箱地址'); return;
        }
        if (!file) { alert('请选择头像'); return; }
        if (!/^image\//.test(file.type)) { alert('请选择图片文件'); return; }
        if (file.size > 5 * 1024 * 1024) { alert('头像图片不能超过 5MB'); return; }

        submitting = true;
        var formData = new FormData(document.getElementById('addPatientForm'));
        var xhr = new XMLHttpRequest();
        xhr.open('POST', contextPath + '/doctor/addDoctor.do', true);
        xhr.onreadystatechange = function () {
            if (xhr.readyState !== 4) {
                return;
            }
            submitting = false;
            if (xhr.status !== 200) {
                alert('添加失败，请检查网络后重试');
                return;
            }
            var result;
            try {
                result = JSON.parse(xhr.responseText);
            } catch (e) {
                alert('添加失败，请稍后重试');
                return;
            }
            if (result.success) {
                if (currentLayer && currentIndex !== null) {
                    currentLayer.close(currentIndex);
                }
                alert('添加成功');
                // 回到第 1 页，并保留当前的查询条件
                window.location.href = listUrl(1);
            } else {
                alert(result.msg || '添加失败');
            }
        };
        xhr.send(formData);
    }

    // 跳转到指定页码，并校验页码范围
    function goToPage(totalPages) {
        var value = $.trim($('#inputPage').val());
        if (!/^\d+$/.test(value)) {
            alert('请输入正确的页码');
            return;
        }
        if (totalPages < 1) {
            alert('暂无数据');
            return;
        }
        var pageNum = parseInt(value, 10);
        if (pageNum < 1 || pageNum > totalPages) {
            alert('页码必须在 1-' + totalPages + ' 之间');
            return;
        }
        window.location.href = listUrl(pageNum);
    }

    // 点击AI分析：用 iframe 弹层打开分析页（出生地/出生日期解析 + 头像面相分析）
    function aiAnalyze(d_id) {
        layui.use(['layer'], function () {
            var layer = layui.layer;
            layer.open({
                type: 2,                    // iframe 层
                title: '医生AI分析',
                area: ['860px', '720px'],
                shadeClose: false,
                content: contextPath + '/doctor/aiAnalyze/' + d_id + '.do'
            });
        });
    }

    // 点击编辑：先弹出确认框，确定后发送根据id查询的请求（带查询条件）
    function editDoctor(d_id, pageNum) {
        layui.use(['layer'], function () {
            var layer = layui.layer;
            layer.confirm('是否确认编辑id为' + d_id + '的医生?', {
                title: '提示',
                btn: ['确定', '取消']
            }, function (index) {
                layer.close(index);
                window.location.href = contextPath + '/doctor/getDoctorById/'
                    + d_id + '/' + pageNum + keywordPath() + '.do';
            });
        });
    }

    // 点击删除：确认 → AJAX 删除 → 回到当前查询结果页
    function deleteDoctor(d_id) {
        layui.use(['layer'], function () {
            var layer = layui.layer;
            layer.confirm('是否确认删除id为' + d_id + '的医生?', {
                title: '提示',
                btn: ['确定', '取消']
            }, function (index) {
                layer.close(index);
                $.ajax({
                    url: contextPath + '/doctor/delDoctor.do',
                    // 控制器用 @DeleteMapping 接收，浏览器 AJAX 只能发 GET/POST，
                    // 所以发 POST 并带 _method=DELETE，由 HiddenHttpMethodFilter 转成 DELETE
                    type: 'POST',
                    data: {d_id: d_id, _method: 'DELETE'},
                    dataType: 'json',
                    success: function (result) {
                        if (result.success) {
                            alert('删除成功');
                            // 回到当前页，查询条件不变
                            window.location.href = listUrl($('#currentPage').val());
                        } else {
                            alert(result.msg || '删除失败');
                        }
                    },
                    error: function () {
                        alert('删除失败，请检查网络后重试');
                    }
                });
            });
        });
    }
</script>
</body>
</html>
