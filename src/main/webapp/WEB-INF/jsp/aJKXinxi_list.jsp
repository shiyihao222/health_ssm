<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    // 条件查询的姓名：生成 URL 路径片段（中文需 URL 编码），供分页、编辑、删除后的跳转复用
    Object jkNameAttr = request.getAttribute("name");
    String jkName = (jkNameAttr == null) ? "" : jkNameAttr.toString().trim();
    String jkNamePath = "";
    if (!jkName.isEmpty()) {
        jkNamePath = "/" + java.net.URLEncoder.encode(jkName, "UTF-8").replace("+", "%20");
    }
    request.setAttribute("namePath", jkNamePath);
%>

<html>
<head>
    <title>健康信息</title>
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
    <script type="text/javascript">
        // excel.js 内置的旧版 Blob polyfill 在部分新版浏览器中会被误启用，
        // 覆盖原生 Blob 与 URL.createObjectURL，导致导出文件损坏。
        // 在加载 excel.js 之前先把浏览器原生实现存下来，导出下载时使用。
        window.__nativeBlob = window.Blob;
        window.__nativeCreateObjectURL = window.URL.createObjectURL;
        window.__nativeRevokeObjectURL = window.URL.revokeObjectURL;
    </script>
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
        <a href="">首页</a >
        <a>健康信息列表</a >
      </span>
    <a class="layui-btn layui-btn-small" style="line-height:1.6em;margin-top:3px;float:right" title="刷新">
        <i class="layui-icon" style="line-height:30px">ဂ</i>
    </a >
</div>
<div class="x-body">
    <div class="layui-row">
        <%-- 条件查询：按用户姓名模糊查询，查询条件回显在输入框中 --%>
        <form class="layui-form layui-col-md12 x-so" id="searchForm"
              onsubmit="doSearch(); return false;">
            <input class="layui-input" type="text" id="searchName" name="name"
                   placeholder="请输入用户姓名" value="<c:out value='${name}'/>">
            <button class="layui-btn" type="submit"><i class="layui-icon">&#xe615;</i></button>
        </form>
    </div>
    <%-- 保存当前查询条件，供翻页/编辑/删除使用 --%>
    <input type="hidden" id="currentName" value="<c:out value='${name}'/>"/>
    <input type="hidden" id="currentPage" value="${page.pageNum}"/>

    <xblock>
        <button id="addAppartusBtn" class="layui-btn layui-btn-normal"> <i class="layui-icon">&#xe654;</i>添加</button>
        <button id="exportBtn" class="layui-btn" style="margin-left: 8px;"> <i class="layui-icon">&#xe67c;</i>导出</button>
        <span class="x-right" style="line-height:40px">共有数据： ${page.list.size()} 条</span>
    </xblock>

    <%--表格数据--%>
    <table class="layui-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>创建时间</th>
            <th>用户编号</th>
            <th>用户姓名</th>
            <th>身高</th>
            <th>体重</th>
            <th>血压</th>
            <th>心率</th>
            <th>更新时间</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="jk">
            <tr>
                <td class="id">${jk.id}</td>
                <td><fmt:formatDate value="${jk.addtime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                <td>${jk.user.uid}</td>
                <td>${jk.user.name}</td>
                <td>${jk.height} cm</td>
                <td>${jk.weight} kg</td>
                <td>${jk.bloodPressure}</td>
                <td>${jk.heartRate}</td>
                <td><fmt:formatDate value="${jk.updateTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                <td class="td-manage">
                    <a title="AI诊断" class="aiDiagnosis"
                       href="${pageContext.request.contextPath}/aiDiagnosis/${jk.id}.do">
                        <i class="layui-icon" style="color:#1E9FFF;">&#xe63a;</i>
                    </a >
                    <a title="编辑" class="updateEdit" href="javascript:;"
                       data-id="${jk.id}" data-page="${page.pageNum}">
                        <i class="layui-icon">&#xe642;</i>
                    </a >
                    <a title="删除" class="deleteJk" href="javascript:;" data-id="${jk.id}">
                        <i class="layui-icon">&#xe640;</i>
                    </a >
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr>
                <td colspan="10">暂无数据</td>
            </tr>
        </c:if>
        </tbody>
    </table>

    <%--添加健康信息模态框：默认隐藏，由 layui layer 打开--%>
    <div id="addModal" style="display: none">
        <form class="layui-form" id="addPatientForm" style="padding: 20px 20px 0;">
            <div class="layui-form-item">
                <label class="layui-form-label">用户：</label>
                <div class="layui-input-block">
                    <select id="uid" name="uid" class="layui-input">
                        <option value="">请选择用户</option>
                        <c:forEach items="${userList}" var="u">
                            <option value="${u.uid}">${u.uid} - ${u.name}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">身高(cm)：</label>
                <div class="layui-input-block">
                    <input type="text" name="height" class="layui-input" placeholder="请输入身高(范围:1-300cm)">
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">体重(kg)：</label>
                <div class="layui-input-block">
                    <input type="text" name="weight" class="layui-input" placeholder="请输入体重(范围:1-200kg)">
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">血压：</label>
                <div class="layui-input-block">
                    <input type="text" name="blood_pressure" class="layui-input" placeholder="请输入血压 (格式：120/80)">
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">心率：</label>
                <div class="layui-input-block">
                    <input type="text" name="heart_rate" class="layui-input" placeholder="请输入心率(30-250次/分)">
                </div>
            </div>

            <%-- 创建时间默认由数据库 CURRENT_TIMESTAMP 自动生成，不需要用户输入 --%>

            <div class="layui-form-item" style="text-align: center; padding-bottom: 20px;">
                <div class="layui-input-block">
                    <button type="button" id="submitAdd" class="layui-btn layui-btn-normal">提交</button>
                    <button type="button" id="cancelAdd" class="layui-btn layui-btn-primary">取消</button>
                </div>
            </div>
        </form>
    </div>
    <div class="page-bar" id="pg_div">
        <ul class="page-num-ul">
            <li class="pg-li">
                共 ${page.total} 条记录&nbsp;&nbsp;第 ${page.pageNum}/${page.pages} 页
                <a class="pg_a" href="${pageContext.request.contextPath}/jkxx/getJKXinXiPage/1${namePath}.do">首页</a >
                <a class="pg_a" href="${pageContext.request.contextPath}/jkxx/getJKXinXiPage/${page.prePage}${namePath}.do">上一页</a >
                <a class="pg_a" href="${pageContext.request.contextPath}/jkxx/getJKXinXiPage/${page.nextPage}${namePath}.do">下一页</a >
                <a class="pg_a" href="${pageContext.request.contextPath}/jkxx/getJKXinXiPage/${page.pages}${namePath}.do">最后一页</a >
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
    // 当前查询条件：用户姓名
    function currentName() {
        return $.trim($('#currentName').val());
    }

    // 条件对应的路径片段：有姓名时返回 “/编码后的姓名”，否则返回空串
    function namePath() {
        var name = currentName();
        return name ? '/' + encodeURIComponent(name) : '';
    }

    // 拼接分页列表地址（带查询条件）
    function listUrl(pageNum) {
        return contextPath + '/jkxx/getJKXinXiPage/' + pageNum + namePath() + '.do';
    }

    // 点击搜索：按用户姓名查询，返回第 1 页
    function doSearch() {
        var name = $.trim($('#searchName').val());
        window.location.href = contextPath + '/jkxx/getJKXinXiPage/1'
            + (name ? '/' + encodeURIComponent(name) : '') + '.do';
        return false;
    }

    $(function () {
        // 1. 取消按钮：关闭 layer 模态框
        $('#cancelAdd').click(function () {
            if (currentLayer && currentIndex !== null) {
                currentLayer.close(currentIndex);
            }
        });

        // 2.1 点击编辑：确认后带着查询条件跳到编辑页
        // 注意：页面用的是 jQuery 1.3.2，不支持 $(document).on(...) 和 .data() 读 data-*，
        // 所以这里直接给已有的行元素绑定 click，并用 attr 取值。
        $('.updateEdit').click(function () {
            var id = $(this).attr('data-id');
            var pageNum = $(this).attr('data-page');
            editJKXinXi(id, pageNum);
        });

        // 2.2 点击删除：确认后用 AJAX 删除，删除后仍停留在当前条件查询页
        $('.deleteJk').click(function () {
            var id = $(this).attr('data-id');
            deleteJKXinXi(id);
        });

        // 3. 提交：先做非空校验，再通过 AJAX 提交到控制器
        $('#submitAdd').click(function () {
            if (submitting) {
                return;
            }
            var uid = $.trim($('#uid').val());
            var height = $.trim($('input[name="height"]').val());
            var weight = $.trim($('input[name="weight"]').val());
            var bloodPressure = $.trim($('input[name="blood_pressure"]').val());
            var heartRate = $.trim($('input[name="heart_rate"]').val());

            if (!uid) { alert('请选择用户'); return; }
            if (!height) { alert('请输入身高'); return; }
            if (!weight) { alert('请输入体重'); return; }
            if (!bloodPressure) { alert('请输入血压'); return; }
            if (!heartRate) { alert('请输入心率'); return; }

            // 身高：1-300 cm
            var heightValue = parseFloat(height);
            if (isNaN(heightValue) || heightValue < 1 || heightValue > 300) {
                alert('身高必须在 1-300 cm 之间');
                return;
            }
            // 体重：1-200 kg
            var weightValue = parseFloat(weight);
            if (isNaN(weightValue) || weightValue < 1 || weightValue > 200) {
                alert('体重必须在 1-200 kg 之间');
                return;
            }
            // 血压：格式“高压/低压”，高压 1-300，低压 1-200，且高压大于低压
            if (!/^\d{1,3}\s*\/\s*\d{1,3}$/.test(bloodPressure)) {
                alert('血压格式应为高压/低压，例如 120/80');
                return;
            }
            var bpParts = bloodPressure.split('/');
            var systolic = parseInt(bpParts[0], 10);
            var diastolic = parseInt(bpParts[1], 10);
            if (systolic < 1 || systolic > 300) {
                alert('收缩压（高压）必须在 1-300 之间');
                return;
            }
            if (diastolic < 1 || diastolic > 200) {
                alert('舒张压（低压）必须在 1-200 之间');
                return;
            }
            if (systolic <= diastolic) {
                alert('收缩压（高压）必须大于舒张压（低压）');
                return;
            }
            // 心率：30-250 的整数
            if (!/^\d+$/.test(heartRate)) {
                alert('心率必须是整数');
                return;
            }
            var heartRateValue = parseInt(heartRate, 10);
            if (heartRateValue < 30 || heartRateValue > 250) {
                alert('心率必须在 30-250 次/分钟之间');
                return;
            }

            submitting = true;
            $.ajax({
                url: contextPath + '/jkxx/addJKXinXi.do',
                type: 'POST',
                data: $('#addPatientForm').serialize(),
                dataType: 'json',
                success: function (result) {
                    submitting = false;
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
                },
                error: function () {
                    submitting = false;
                    alert('添加失败，请检查网络后重试');
                }
            });
        });

        // 5. 页码跳转：点击 GO 或在输入框按回车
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

    // ===== 添加健康信息： =====
    // layui.use：先异步加载 layer（弹层）和 form（下拉框等表单控件），
    // 模块加载完才执行回调，回调里才能拿到 layui.layer / layui.form 对象
    layui.use(['layer', 'form'], function () {
        // 获取要使用的对象
        var layer = layui.layer;
        var form = layui.form;

        // 1. 点击“添加”按钮：先异步全查用户，把用户填进下拉框，再弹出添加模态框
        $('#addAppartusBtn').click(function () {
            if (currentIndex !== null) {
                return; // 已经打开，避免重复弹层
            }

            $.ajax({
                url: contextPath + '/user/getAllUser.do', // UserController.getAllUser()
                type: 'GET',                              // 拿数据，请求方式与后端 @GetMapping 对应
                dataType: 'json',                         // 接受的数据类型，期望返回 json 数组
                success: function (users) {               // 打开模态框执行的内容
                    // 拼接下拉选项：用户编号 - 用户姓名
                    var html = '<option value="">请选择用户</option>';
                    $.each(users, function (i, u) {
                        var name = (u.name == null ? '' : u.name);
                        html += '<option value="' + u.uid + '">' + u.uid + ' - ' + name + '</option>';
                    });
                    $('#uid').html(html);
                    // 重新渲染下拉框，让异步加进去的用户选项显示出来
                    form.render('select');
                }
            });

            // 弹出添加模态框
            currentLayer = layer;
            currentIndex = layer.open({
                type: 1,                    // 弹框层级：1 表示页面层
                title: '录入健康信息',        // 标题
                area: ['500px', '480px'],   // 模态框大小
                content: $('#addModal'),    // 模态框文本内容
                // 关闭弹层后把模态框重新隐藏，避免表单残留在页面上
                end: function () {
                    $('#addModal').hide();
                    $('#addPatientForm')[0].reset();
                    form.render('select');
                    currentLayer = null;
                    currentIndex = null;
                }
            });
            // 先渲染一次下拉框，把服务端已经渲染好的用户选项显示出来
            form.render('select');
        });
    });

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

    // 点击编辑：先弹出确认框，确定后发送根据id查询的请求（带查询条件）
    function editJKXinXi(id, pageNum) {
        layui.use(['layer'], function () {
            var layer = layui.layer;
            layer.confirm('是否确认编辑id为' + id + '的健康信息?', {
                title: '提示',
                btn: ['确定', '取消']
            }, function (index) {
                layer.close(index);
                window.location.href = contextPath + '/jkxx/getJKXinXiById/'
                    + id + '/' + pageNum + namePath() + '.do';
            });
        });
    }

    // 点击删除：模态框确认 → AJAX 删除 → 回到当前条件查询页
    function deleteJKXinXi(id) {
        layui.use(['layer'], function () {
            var layer = layui.layer;
            layer.confirm('是否确认删除id为' + id + '的健康信息?', {
                title: '提示',
                btn: ['确定', '取消']
            }, function (index) {
                layer.close(index);
                $.ajax({
                    url: contextPath + '/jkxx/delJKXinXi.do',
                    // 控制器用 @DeleteMapping 接收，浏览器 AJAX 只能发 GET/POST，
                    // 所以发 POST 并带 _method=DELETE，由 HiddenHttpMethodFilter 转成 DELETE
                    type: 'POST',
                    data: {id: id, _method: 'DELETE'},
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

    // ===== 条件导出健康信息 =====
    // 让 layui 知道 excel 扩展的位置（页面已引入 layui.js 与 /layui_exts/excel.js）
    layui.config({
        base: contextPath + '/layui_exts/'
    }).extend({
        excel: 'excel'
    });

    // 用 layui 的 excel 模块把查询到的健康信息导出为 xlsx 并下载到本地磁盘
    function exportJkXinXi(excel, data, filename) {
        // 清理 Windows 文件名非法字符，去掉用户自己输入的后缀再统一补 .xlsx
        var safeName = filename.replace(/[\\\/:*?"<>|]/g, '_');
        if (!/\.xlsx$/i.test(safeName)) {
            safeName += '.xlsx';
        }
        // 二维数组：第一行表头，后面每行一条记录（layui excel 扩展的 aoa 格式）
        var aoa = [['ID', '创建时间', '用户编号', '用户姓名', '身高(cm)', '体重(kg)', '血压', '心率', '更新时间']];
        $.each(data, function (i, item) {
            aoa.push([
                item.id, item.addtime, item.uid, item.name,
                item.height, item.weight, item.bloodPressure, item.heartRate, item.updateTime
            ]);
        });
        // 导出：浏览器会弹出下载框并把文件保存到本地磁盘
        // 1) layui excel 扩展内置的 FileSaver 创建的 <a> 没有挂到文档上，新版 Chrome 会静默拦截下载；
        // 2) excel.js 里的旧 Blob polyfill 会把 createObjectURL 改成有缺陷的 data URL，导致文件损坏。
        // 所以这里用前面保存的原生 Blob 和 URL.createObjectURL 重新生成下载链接。
        var originalSaveAs = window.saveAs;
        window.saveAs = function (blob, name) {
            var bytes = blob && blob._buffer ? new Uint8Array(blob._buffer) : blob;
            var nativeBlob = new window.__nativeBlob([bytes], {
                type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
            });
            var url = window.__nativeCreateObjectURL.call(window.URL, nativeBlob);
            var a = document.createElement('a');
            a.href = url;
            a.download = name || '导出数据.xlsx';
            a.style.display = 'none';
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            setTimeout(function () {
                window.__nativeRevokeObjectURL.call(window.URL, url);
            }, 1000);
        };
        try {
            excel.exportExcel({'健康信息': aoa}, safeName, 'xlsx');
        } finally {
            window.saveAs = originalSaveAs;
        }
        layui.layer.msg('导出成功：' + safeName, {icon: 1, time: 2000});
    }

    // 当前时间，用于生成默认导出文件名
    function exportTimestamp() {
        var d = new Date();
        var pad = function (n) { return n < 10 ? '0' + n : '' + n; };
        return d.getFullYear() + pad(d.getMonth() + 1) + pad(d.getDate())
            + pad(d.getHours()) + pad(d.getMinutes()) + pad(d.getSeconds());
    }

    layui.use(['layer', 'excel'], function () {
        var layer = layui.layer;
        var excel = layui.excel;

        // 点击“导出”：按当前查询条件查询全部符合条件的记录
        $('#exportBtn').click(function () {
            $.ajax({
                url: contextPath + '/jkxx/exportJKXinXi.do',
                type: 'GET',
                data: {name: currentName()},
                dataType: 'json',
                success: function (data) {
                    // 没有数据时提示不能导出
                    if (!data || data.length === 0) {
                        layer.msg('没有可导出的数据，不能导出', {icon: 0, time: 2000});
                        return;
                    }
                    // 输入导出文件的文件名
                    layer.prompt({
                        title: '请输入导出文件名',
                        value: '健康信息_' + exportTimestamp(),
                        formType: 0
                    }, function (filename, index) {
                        filename = $.trim(filename);
                        if (!filename) {
                            layer.msg('文件名不能为空');
                            return;
                        }
                        layer.close(index);
                        exportJkXinXi(excel, data, filename);
                    });
                },
                error: function () {
                    layer.msg('查询导出数据失败，请检查网络后重试');
                }
            });
        });
    });
</script>
</body>
</html>