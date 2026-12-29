<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%
    // 筛选条件（用户姓名）：生成 URL 路径片段，供翻页、编辑、删除后的跳转复用
    Object sportKeywordAttr = request.getAttribute("keyword");
    String sportKeyword = (sportKeywordAttr == null) ? "" : sportKeywordAttr.toString().trim();
    String sportKeywordPath = "";
    if (!sportKeyword.isEmpty()) {
        sportKeywordPath = "/" + java.net.URLEncoder.encode(sportKeyword, "UTF-8").replace("+", "%20");
    }
    request.setAttribute("keywordPath", sportKeywordPath);
%>

<html>
<head>
    <title>运动记录</title>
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
        <a href="">首页</a>
        <a>运动记录列表</a>
      </span>
    <a class="layui-btn layui-btn-small" style="line-height:1.6em;margin-top:3px;float:right" title="刷新">
        <i class="layui-icon" style="line-height:30px">ဂ</i>
    </a>
</div>
<div class="x-body">
    <div class="layui-row">
        <%-- 条件查询：按用户姓名模糊查询，条件回显在输入框中 --%>
        <form class="layui-form layui-col-md12 x-so" id="searchForm"
              onsubmit="doSearch(); return false;">
            <input class="layui-input" type="text" id="searchKeyword" placeholder="请输入用户姓名"
                   name="keyword" value="<c:out value='${keyword}'/>">
            <button class="layui-btn" type="submit"><i class="layui-icon">&#xe615;</i></button>
        </form>
    </div>
    <%-- 保存当前筛选条件和页码，供翻页/编辑/删除使用 --%>
    <input type="hidden" id="currentKeyword" value="<c:out value='${keyword}'/>"/>
    <input type="hidden" id="currentPage" value="${page.pageNum}"/>

    <xblock>
        <button id="addAppartusBtn" class="layui-btn layui-btn-normal"> <i class="layui-icon">&#xe654;</i>添加</button>
        <%-- 总条数 + 本页显示条数，与饮食记录、用户管理等列表一致 --%>
        <span class="x-right" style="line-height:40px">共有数据： ${page.total} 条，本页显示 ${fn:length(page.list)} 条</span>
    </xblock>

    <%--表格数据--%>
    <table class="layui-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>创建时间</th>
            <th>用户编号</th>
            <th>用户姓名</th>
            <th>锻炼项目</th>
            <th>锻炼内容</th>
            <th>锻炼时长</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="sport">
            <tr>
                <td class="id">${sport.id}</td>
                <td><fmt:formatDate value="${sport.addtime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                <td>${sport.uid}</td>
                <td><c:out value="${sport.user.name}"/></td>
                <td><c:out value="${sport.exerciseEvent}"/></td>
                <td><c:out value="${sport.exerciseContent}"/></td>
                <td><c:out value="${sport.exerciseDuration}"/></td>
                <td class="td-manage">
                    <a title="AI分析" class="aiAnalyze" href="javascript:;" data-id="${sport.id}">
                        <i class="layui-icon">&#xe63a;</i>
                    </a>
                    <a title="编辑" class="updateEdit" href="javascript:;"
                       data-id="${sport.id}" data-page="${page.pageNum}">
                        <i class="layui-icon">&#xe642;</i>
                    </a>
                    <a title="删除" class="deleteSport" href="javascript:;" data-id="${sport.id}">
                        <i class="layui-icon">&#xe640;</i>
                    </a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr>
                <td colspan="8">暂无数据</td>
            </tr>
        </c:if>
        </tbody>
    </table>

    <%--添加模态框：默认隐藏，由 layui layer 打开--%>
    <div class="layui-row" id="addModal" style="display: none">
        <div class="layui-col-md10" style="padding: 20px">
            <form class="layui-form" id="addPatientForm" method="post">
                <div class="layui-form-item">
                    <label class="layui-form-label">用户：</label>
                    <div class="layui-input-block">
                        <select id="uid" name="uid" class="layui-input">
                            <option value="">请选择用户</option>
                            <c:forEach items="${userList}" var="u">
                                <option value="${u.uid}">${u.uid} - ${u.name}</option>
                            </c:forEach>
                        </select>
                        <span id="div"></span>
                    </div>
                </div>
                <div class="layui-form-item">
                    <label class="layui-form-label">锻炼项目：</label>
                    <div class="layui-input-block">
                        <textarea name="exercise_event" id="exercise_event" class="layui-textarea" placeholder="请输入锻炼项目"></textarea>
                    </div>
                </div>
                <div class="layui-form-item">
                    <label class="layui-form-label">锻炼内容：</label>
                    <div class="layui-input-block">
                        <textarea name="exercise_content" id="exercise_content" class="layui-textarea" placeholder="请输入锻炼内容"></textarea>
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">锻炼时长：</label>
                    <div class="layui-input-block">
                        <input type="text" name="exercise_duration" id="exercise_duration" class="layui-input" placeholder="请输入锻炼时长（格式：XX小时XX分钟）">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">创建时间：</label>
                    <div class="layui-input-block">
                        <%-- 创建时间由系统在保存时自动填入，页面只做只读展示 --%>
                        <input type="text" id="AddTime" name="AddTime" class="layui-input" readonly
                               placeholder="系统自动填入">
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
            <li class="pg-li">
                共 ${page.total} 条记录&nbsp;&nbsp;第 ${page.pageNum}/${page.pages} 页
                <a class="pg_a" href="${pageContext.request.contextPath}/sport/getSportRecordPage/1${keywordPath}.do">首页</a>
                <a class="pg_a" href="${pageContext.request.contextPath}/sport/getSportRecordPage/${page.prePage}${keywordPath}.do">上一页</a>
                <a class="pg_a" href="${pageContext.request.contextPath}/sport/getSportRecordPage/${page.nextPage}${keywordPath}.do">下一页</a>
                <a class="pg_a" href="${pageContext.request.contextPath}/sport/getSportRecordPage/${page.pages}${keywordPath}.do">最后一页</a>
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
    // 与数据库 varchar(200) 对应的最大长度
    var MAX_TEXT_LENGTH = 200;

    // ===== 筛选条件相关（翻页、编辑、删除都要带上条件） =====
    function currentKeyword() {
        return $.trim($('#currentKeyword').val());
    }

    // 条件对应的路径片段：有条件时返回 “/编码后的条件”，否则返回空串
    function keywordPath() {
        var keyword = currentKeyword();
        return keyword ? '/' + encodeURIComponent(keyword) : '';
    }

    // 拼接分页列表地址（带筛选条件）
    function listUrl(pageNum) {
        return contextPath + '/sport/getSportRecordPage/' + pageNum + keywordPath() + '.do';
    }

    // 点击搜索：按用户姓名模糊查询，返回第 1 页
    function doSearch() {
        var keyword = $.trim($('#searchKeyword').val());
        window.location.href = contextPath + '/sport/getSportRecordPage/1'
            + (keyword ? '/' + encodeURIComponent(keyword) : '') + '.do';
        return false;
    }

    $(function () {
        // 0. AI分析：点击后用 iframe 弹层打开运动记录AI分析页
        $('.aiAnalyze').click(function () {
            aiAnalyzeSport($(this).attr('data-id'));
        });

        // 1. 编辑：确认后带着筛选条件跳到编辑页
        // 注意：页面用的是 jQuery 1.3.2，不支持 $(document).on(...) 和 .data() 读 data-*，
        // 所以直接给已有的行元素绑定 click，并用 attr 取值。
        $('.updateEdit').click(function () {
            editSportRecord($(this).attr('data-id'), $(this).attr('data-page'));
        });

        // 2. 删除：确认后用 AJAX 删除，删除后仍停留在当前筛选结果页
        $('.deleteSport').click(function () {
            deleteSportRecord($(this).attr('data-id'));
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

    // ===== 添加运动记录 =====
    // layui.use：先异步加载 layer（弹层）和 form（下拉框等表单控件），
    // 模块加载完才执行回调，回调里才能拿到 layui.layer / layui.form 对象
    layui.use(['layer', 'form'], function () {
        var layer = layui.layer;
        var form = layui.form;

        // 点击“添加”按钮：先异步全查用户，把用户填进下拉框，再弹出添加模态框
        $('#addAppartusBtn').click(function () {
            if (currentIndex !== null) {
                return; // 已经打开，避免重复弹层
            }
            // 创建时间由系统在保存时自动生成，这里只做展示
            $('#AddTime').val(nowText());

            $.ajax({
                url: contextPath + '/user/getAllUser.do', // UserController.getAllUser()
                type: 'GET',
                dataType: 'json',
                success: function (users) {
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
                type: 1,                      // 弹框层级：1 表示页面层
                title: '录入运动记录',         // 标题
                area: ['500px', '620px'],     // 模态框大小（增加创建时间一行后适当加高）
                content: $('#addModal'),      // 模态框文本内容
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

    // 当前时间文本，用于模态框里的“创建时间”展示
    function nowText() {
        var now = new Date();
        var pad = function (n) {
            return n < 10 ? '0' + n : '' + n;
        };
        return now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate())
            + ' ' + pad(now.getHours()) + ':' + pad(now.getMinutes()) + ':' + pad(now.getSeconds());
    }

    // 提交添加：非空 + 长度校验 + AJAX
    function submitAdd() {
        if (submitting) {
            return;
        }
        var uid = $.trim($('#uid').val());
        var exerciseEvent = $.trim($('#exercise_event').val());
        var exerciseContent = $.trim($('#exercise_content').val());
        var exerciseDuration = $.trim($('#exercise_duration').val());

        if (!uid) { alert('请选择用户'); return; }
        if (!exerciseEvent) { alert('请输入锻炼项目'); return; }
        if (!exerciseContent) { alert('请输入锻炼内容'); return; }
        if (!exerciseDuration) { alert('请输入锻炼时长'); return; }
        if (exerciseEvent.length > MAX_TEXT_LENGTH) {
            alert('锻炼项目不能超过 ' + MAX_TEXT_LENGTH + ' 个字');
            return;
        }
        if (exerciseDuration.length > MAX_TEXT_LENGTH) {
            alert('锻炼时长不能超过 ' + MAX_TEXT_LENGTH + ' 个字');
            return;
        }
        if (exerciseContent.length > MAX_TEXT_LENGTH) {
            alert('锻炼内容不能超过 ' + MAX_TEXT_LENGTH + ' 个字');
            return;
        }

        submitting = true;
        $.ajax({
            url: contextPath + '/sport/addSportRecord.do',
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
                    // 回到第 1 页，并保留当前的筛选条件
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

    // 点击AI分析：用 iframe 弹层打开运动记录AI分析页
    function aiAnalyzeSport(id) {
        layui.use(['layer'], function () {
            var layer = layui.layer;
            layer.open({
                type: 2,                    // iframe 层
                title: 'AI运动分析',
                area: ['860px', '720px'],
                shadeClose: false,
                content: contextPath + '/sport/aiAnalyze/' + id + '.do'
            });
        });
    }

    // 点击编辑：先弹出确认框，确定后发送根据id查询的请求（带筛选条件）
    function editSportRecord(id, pageNum) {
        layui.use(['layer'], function () {
            var layer = layui.layer;
            layer.confirm('是否确认编辑id为' + id + '的运动记录?', {
                title: '提示',
                btn: ['确定', '取消']
            }, function (index) {
                layer.close(index);
                window.location.href = contextPath + '/sport/getSportRecordById/'
                    + id + '/' + pageNum + keywordPath() + '.do';
            });
        });
    }

    // 点击删除：确认 → AJAX 删除 → 回到当前筛选结果页
    function deleteSportRecord(id) {
        layui.use(['layer'], function () {
            var layer = layui.layer;
            layer.confirm('是否确认删除id为' + id + '的运动记录?', {
                title: '提示',
                btn: ['确定', '取消']
            }, function (index) {
                layer.close(index);
                $.ajax({
                    url: contextPath + '/sport/delSportRecord.do',
                    // 控制器用 @DeleteMapping 接收，浏览器 AJAX 只能发 GET/POST，
                    // 所以发 POST 并带 _method=DELETE，由 HiddenHttpMethodFilter 转成 DELETE
                    type: 'POST',
                    data: {id: id, _method: 'DELETE'},
                    dataType: 'json',
                    success: function (result) {
                        if (result.success) {
                            alert('删除成功');
                            // 回到当前页，筛选条件不变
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
