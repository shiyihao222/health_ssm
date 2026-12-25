<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    // 筛选条件（用户姓名或医生姓名）：生成 URL 路径片段，供翻页、回复/编辑、删除后的跳转复用
    Object mesKeywordAttr = request.getAttribute("keyword");
    String mesKeyword = (mesKeywordAttr == null) ? "" : mesKeywordAttr.toString().trim();
    String mesKeywordPath = "";
    if (!mesKeyword.isEmpty()) {
        mesKeywordPath = "/" + java.net.URLEncoder.encode(mesKeyword, "UTF-8").replace("+", "%20");
    }
    request.setAttribute("keywordPath", mesKeywordPath);
%>
<html>
<head>
    <title>问答记录</title>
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

        /* 添加问答记录：未回复时禁用的医生、回复内容、回复时间显示为灰色 */
        #addModal .layui-input:disabled,
        #addModal .layui-textarea:disabled,
        #addModal .layui-form-select .layui-disabled {
            background-color: #f5f5f5;
            color: #999;
            cursor: not-allowed;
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
        <a>问答记录列表</a>
      </span>
    <a class="layui-btn layui-btn-small" style="line-height:1.6em;margin-top:3px;float:right" title="刷新">
        <i class="layui-icon" style="line-height:30px">ဂ</i>
    </a>
</div>
<div class="x-body">
    <div class="layui-row">
        <%-- 条件查询：按用户姓名或医生姓名模糊查询，条件回显在输入框中 --%>
        <form class="layui-form layui-col-md12 x-so" id="searchForm"
              onsubmit="doSearch(); return false;">
            <input class="layui-input" type="text" id="searchKeyword" placeholder="请输入用户姓名或医生姓名"
                   name="keyword" value="<c:out value='${keyword}'/>">
            <button class="layui-btn" type="submit"><i class="layui-icon">&#xe615;</i></button>
        </form>
    </div>
    <%-- 保存当前筛选条件和页码，供翻页/回复/删除使用 --%>
    <input type="hidden" id="currentKeyword" value="<c:out value='${keyword}'/>"/>
    <input type="hidden" id="currentPage" value="${page.pageNum}"/>

    <xblock>
        <button id="addAppartusBtn" class="layui-btn layui-btn-normal"> <i class="layui-icon">&#xe654;</i>添加</button>
        <%-- 统计本页显示的条数，与健康信息管理一致 --%>
        <span class="x-right" style="line-height:40px">共有数据： ${page.list.size()} 条</span>
    </xblock>

    <%--表格数据--%>
    <table class="layui-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>用户编号</th>
            <th>用户姓名</th>
            <th>问题描述</th>
            <th>提问时间</th>
            <th>医生姓名</th>
            <th>回复内容</th>
            <th>回复时间</th>
            <th>是否回复</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="mes">
            <tr>
                <td class="id">${mes.id}</td>
                <td>${mes.uid}</td>
                <td><c:out value="${mes.user.name}"/></td>
                <td><c:out value="${mes.ask}"/></td>
                <td><fmt:formatDate value="${mes.addtime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                <td><c:out value="${mes.doctor.d_name}"/></td>
                <td><c:out value="${mes.reply}"/></td>
                <td><fmt:formatDate value="${mes.updatetime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                <td>
                    <c:choose>
                        <c:when test="${mes.isreply == 1}">已回复</c:when>
                        <c:otherwise>未回复</c:otherwise>
                    </c:choose>
                </td>
                <td class="td-manage">
                    <a title="回复" class="updateEdit" href="javascript:;"
                       data-id="${mes.id}" data-page="${page.pageNum}">
                        <i class="layui-icon">&#xe642;</i>
                    </a>
                    <a title="删除" class="deleteMessage" href="javascript:;" data-id="${mes.id}">
                        <i class="layui-icon">&#xe640;</i>
                    </a>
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

    <%--添加问答记录模态框：默认隐藏，由 layui layer 打开--%>
    <div id="addModal" style="display: none">
        <form class="layui-form" id="addMesForm" style="padding: 20px 20px 0;" method="post">
            <div class="layui-form-item">
                <label class="layui-form-label">用户：</label>
                <div class="layui-input-block">
                    <select id="uid" name="uid" class="layui-input" lay-search>
                        <option value="">请选择用户</option>
                        <c:forEach items="${userList}" var="u">
                            <option value="${u.uid}">${u.uid} - <c:out value="${u.name}"/></option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">问题描述：</label>
                <div class="layui-input-block">
                    <textarea id="ask" name="ask" class="layui-textarea" placeholder="请输入问题描述"></textarea>
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">提问时间：</label>
                <div class="layui-input-block">
                    <input type="datetime-local" step="1" id="addtime" name="addtime" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">是否回复：</label>
                <div class="layui-input-block">
                    <select id="isreply" name="isreply" lay-filter="isreply" class="layui-input">
                        <option value="0" selected>未回复</option>
                        <option value="1">已回复</option>
                    </select>
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">医生姓名：</label>
                <div class="layui-input-block">
                    <select id="d_id" name="d_id" class="layui-input" lay-search>
                        <option value="">请选择医生</option>
                        <c:forEach items="${doctorList}" var="d">
                            <option value="${d.d_id}">${d.d_id} - <c:out value="${d.d_name}"/></option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">回复内容：</label>
                <div class="layui-input-block">
                    <textarea id="reply" name="reply" class="layui-textarea" placeholder="请输入回复内容"></textarea>
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">回复时间：</label>
                <div class="layui-input-block">
                    <input type="datetime-local" step="1" id="updatetime" name="updatetime" class="layui-input">
                </div>
            </div>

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
                <a class="pg_a" href="${pageContext.request.contextPath}/mes/getMessagePage/1${keywordPath}.do">首页</a>
                <a class="pg_a" href="${pageContext.request.contextPath}/mes/getMessagePage/${page.prePage}${keywordPath}.do">上一页</a>
                <a class="pg_a" href="${pageContext.request.contextPath}/mes/getMessagePage/${page.nextPage}${keywordPath}.do">下一页</a>
                <a class="pg_a" href="${pageContext.request.contextPath}/mes/getMessagePage/${page.pages}${keywordPath}.do">最后一页</a>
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
    // 与数据库 message.ask / message.reply 字段 varchar(100) 对应的最大长度
    var MAX_ASK_LENGTH = 100;
    var MAX_REPLY_LENGTH = 100;

    // ===== 筛选条件相关（翻页、回复、删除都要带上条件） =====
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
        return contextPath + '/mes/getMessagePage/' + pageNum + keywordPath() + '.do';
    }

    // 点击搜索：按用户姓名或医生姓名模糊查询，返回第 1 页
    function doSearch() {
        var keyword = $.trim($('#searchKeyword').val());
        window.location.href = contextPath + '/mes/getMessagePage/1'
            + (keyword ? '/' + encodeURIComponent(keyword) : '') + '.do';
        return false;
    }

    $(function () {
        // 1. 回复/编辑回复：确认后带着筛选条件跳到回复页面
        // 注意：页面用的是 jQuery 1.3.2，不支持 $(document).on(...) 和 .data() 读 data-*，
        // 所以直接给已有的行元素绑定 click，并用 attr 取值。
        $('.updateEdit').click(function () {
            editMessage($(this).attr('data-id'), $(this).attr('data-page'));
        });

        // 2. 删除：确认后用 AJAX 删除，删除后仍停留在当前筛选结果页
        $('.deleteMessage').click(function () {
            deleteMessage($(this).attr('data-id'));
        });

        // 3. 添加：提交按钮校验后 AJAX 提交，取消按钮关闭模态框
        $('#submitAdd').click(function () {
            submitAdd();
        });
        $('#cancelAdd').click(function () {
            if (currentLayer && currentIndex !== null) {
                currentLayer.close(currentIndex);
            }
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

    // ===== 添加问答记录 =====
    // layui.use：先异步加载 layer（弹层）和 form（下拉框等表单控件），
    // 模块加载完才执行回调，回调里才能拿到 layui.layer / layui.form 对象
    layui.use(['layer', 'form'], function () {
        var layer = layui.layer;
        var form = layui.form;

        // 切到“未回复”前暂存医生、回复内容、回复时间，切回“已回复”时恢复（与编辑页逻辑一致）
        var replyBackup = null;

        // 根据“是否回复”切换：未回复时医生、回复内容、回复时间都禁用并清空，不能编辑
        function applyReplyState(replied) {
            if (replied) {
                $('#d_id, #reply, #updatetime').removeAttr('disabled');
            } else {
                $('#d_id, #reply, #updatetime').attr('disabled', 'disabled');
                $('#d_id').val('');
                $('#reply').val('');
                $('#updatetime').val('');
            }
            // 重新渲染下拉框，让医生下拉的禁用/启用状态同步到 layui 控件上
            form.render('select');
        }

        // 切换“是否回复”下拉时同步禁用/启用回复相关字段
        form.on('select(isreply)', function (data) {
            var replied = data.value === '1';
            if (replied) {
                // 切回已回复：恢复之前暂存的内容；没有暂存且回复时间为空时默认当前时间
                if (replyBackup !== null) {
                    $('#d_id').val(replyBackup.doctor);
                    $('#reply').val(replyBackup.reply);
                    $('#updatetime').val(replyBackup.updatetime);
                    replyBackup = null;
                }
                if (!$.trim($('#updatetime').val())) {
                    $('#updatetime').val(toDateTimeLocal(new Date()));
                }
                applyReplyState(true);
            } else {
                // 切到未回复：先暂存当前填写的内容，再禁用并清空
                if (replyBackup === null) {
                    replyBackup = {
                        doctor: $('#d_id').val() || '',
                        reply: $('#reply').val() || '',
                        updatetime: $('#updatetime').val() || ''
                    };
                }
                applyReplyState(false);
            }
        });

        // 点击“添加”按钮：先异步全查用户，把用户填进下拉框，再弹出添加模态框
        $('#addAppartusBtn').click(function () {
            if (currentIndex !== null) {
                return; // 已经打开，避免重复弹层
            }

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

            // 重置为初始状态：默认“未回复”，医生、回复内容、回复时间禁用；两个时间控件默认当前时间
            replyBackup = null;
            submitting = false;
            $('#addMesForm')[0].reset();
            $('#isreply').val('0');
            $('#addtime').val(toDateTimeLocal(new Date()));
            $('#updatetime').val(toDateTimeLocal(new Date()));
            applyReplyState(false);

            // 弹出添加模态框
            currentLayer = layer;
            currentIndex = layer.open({
                type: 1,                    // 弹框层级：1 表示页面层
                title: '添加问答记录',        // 标题
                area: ['560px', '660px'],   // 模态框大小
                content: $('#addModal'),    // 模态框文本内容
                // 关闭弹层后把模态框重新隐藏，避免表单残留在页面上
                end: function () {
                    $('#addModal').hide();
                    // 关闭后重置为初始状态：清空表单、暂存与提交标记，恢复默认“未回复”
                    $('#addMesForm')[0].reset();
                    replyBackup = null;
                    submitting = false;
                    applyReplyState(false);
                    currentLayer = null;
                    currentIndex = null;
                }
            });
            // 先渲染一次下拉框，把服务端已经渲染好的用户、医生选项显示出来
            form.render('select');
        });
    });

    // layui 2.4.5 的下拉搜索只在 keyup 时按输入内容过滤选项；
    // 中文输入法组词/上屏时可能只触发 input、compositionend 而不触发 keyup，
    // 这里在 document 上用事件委托统一监听并重新派发原生 keyup，让过滤结果和“无匹配项”提示及时刷新
    // （编辑页 aMes_edit.jsp 也是同样的处理，事件委托在 layui 重新渲染下拉后依然有效）。
    function refilterSelectSearch(event) {
        var target = event.target;
        if (target && target.tagName === 'INPUT'
                && target.parentNode && (' ' + target.parentNode.className + ' ').indexOf(' layui-select-title ') !== -1) {
            target.dispatchEvent(new Event('keyup', {bubbles: true}));
        }
    }
    document.addEventListener('input', refilterSelectSearch);
    document.addEventListener('compositionend', refilterSelectSearch);

    // 当前时间转成 datetime-local 控件需要的 yyyy-MM-ddTHH:mm:ss 格式
    function toDateTimeLocal(date) {
        var pad = function (n) {
            return n < 10 ? '0' + n : '' + n;
        };
        return date.getFullYear() + '-' + pad(date.getMonth() + 1) + '-' + pad(date.getDate())
            + 'T' + pad(date.getHours()) + ':' + pad(date.getMinutes()) + ':' + pad(date.getSeconds());
    }

    // 提交添加：非空 + 长度校验 + AJAX
    function submitAdd() {
        if (submitting) {
            return;
        }
        var uid = $.trim($('#uid').val());
        var ask = $.trim($('#ask').val());
        var addtime = $.trim($('#addtime').val());
        var isreply = $.trim($('#isreply').val());

        if (!uid) { alert('请选择用户'); return; }
        if (!ask) { alert('请输入问题描述'); return; }
        if (ask.length > MAX_ASK_LENGTH) {
            alert('问题描述不能超过 ' + MAX_ASK_LENGTH + ' 个字');
            return;
        }
        if (!addtime) { alert('请输入提问时间'); return; }

        // 已回复时，医生、回复内容、回复时间必填且长度校验
        var dId = $.trim($('#d_id').val());
        var reply = $.trim($('#reply').val());
        var updatetime = $.trim($('#updatetime').val());
        if (isreply === '1') {
            if (!dId) { alert('请选择医生'); return; }
            if (!reply) { alert('请输入回复内容'); return; }
            if (reply.length > MAX_REPLY_LENGTH) {
                alert('回复内容不能超过 ' + MAX_REPLY_LENGTH + ' 个字');
                return;
            }
            if (!updatetime) { alert('请输入回复时间'); return; }
        }

        // 注意：项目用的 jQuery 1.3.2 的 serialize() 不会包含 datetime-local 类型的输入框，
        // 所以这里不直接用 serialize()，而是显式构造参数，保证提问时间/回复时间能提交。
        var postData = {
            uid: uid,
            ask: ask,
            addtime: addtime,
            isreply: isreply
        };
        if (isreply === '1') {
            postData.d_id = dId;
            postData.reply = reply;
            postData.updatetime = updatetime;
        }

        submitting = true;
        $.ajax({
            url: contextPath + '/mes/addMessage.do',
            type: 'POST',
            data: postData,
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

    // 点击回复/编辑回复：先弹出确认框，确定后跳转到回复页面（带筛选条件）
    function editMessage(id, pageNum) {
        layui.use(['layer'], function () {
            var layer = layui.layer;
            layer.confirm('是否确认回复/编辑id为' + id + '的问答记录?', {
                title: '提示',
                btn: ['确定', '取消']
            }, function (index) {
                layer.close(index);
                window.location.href = contextPath + '/mes/getMessageById/'
                    + id + '/' + pageNum + keywordPath() + '.do';
            });
        });
    }

    // 点击删除：确认 → AJAX 删除 → 回到当前筛选结果页
    function deleteMessage(id) {
        layui.use(['layer'], function () {
            var layer = layui.layer;
            layer.confirm('是否确认删除id为' + id + '的问答记录?', {
                title: '提示',
                btn: ['确定', '取消']
            }, function (index) {
                layer.close(index);
                $.ajax({
                    url: contextPath + '/mes/delMessage.do',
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
