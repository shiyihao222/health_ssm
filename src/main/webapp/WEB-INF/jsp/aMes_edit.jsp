<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    // 筛选条件（用户姓名或医生姓名）：提交/返回后要回到带条件的列表，条件需要 URL 编码
    Object mesEditKeywordAttr = request.getAttribute("keyword");
    String mesEditKeyword = (mesEditKeywordAttr == null) ? "" : mesEditKeywordAttr.toString().trim();
    String mesEditKeywordPath = "";
    if (!mesEditKeyword.isEmpty()) {
        mesEditKeywordPath = "/" + java.net.URLEncoder.encode(mesEditKeyword, "UTF-8").replace("+", "%20");
    }
    request.setAttribute("keywordPath", mesEditKeywordPath);
%>
<html>
<head>
    <title>回复问答记录</title>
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

        .form-tip {
            color: #c00;
            padding: 0 20px 10px;
        }

        /* 未回复时禁用的医生、回复内容、回复时间显示为灰色 */
        .layui-form .layui-input:disabled,
        .layui-form .layui-textarea:disabled {
            background-color: #f5f5f5;
            color: #999;
            cursor: not-allowed;
        }
    </style>
    <script>
        // 与数据库 varchar(100) 对应的最大长度
        var MAX_TEXT_LENGTH = 100;

        $(function () {
            // 提交前做非空和长度校验：未回复时医生、回复内容、回复时间已被禁用，不需要校验
            $('#f_auto').submit(function () {
                // 带点号的 name 不能用 #id 选择，按 name 取用户/医生下拉框的值
                var uid = $.trim($('#uid').val());
                var addtime = $.trim($('#addtime').val());
                var isreply = $.trim($('#isreply').val());
                var doctorId = $.trim($('select[name="doctor.d_id"]').val());
                var reply = $.trim($('#reply').val());
                var updatetime = $.trim($('#updatetime').val());

                if (!uid) { alert('请选择用户'); return false; }
                if (!addtime) { alert('请选择提问时间'); return false; }
                if (isreply === '1') {
                    if (!doctorId) { alert('请选择回复医生'); return false; }
                    if (!reply) { alert('请输入回复内容'); return false; }
                    if (reply.length > MAX_TEXT_LENGTH) {
                        alert('回复内容不能超过 ' + MAX_TEXT_LENGTH + ' 个字');
                        return false;
                    }
                    if (!updatetime) { alert('请选择回复时间'); return false; }
                }
                return true;
            });
        });
    </script>
</head>
<body>
<div class="x-body">
    <div class="card">
        <c:if test="${not empty msg}">
            <div class="form-tip"><c:out value="${msg}"/></div>
        </c:if>
        <form class="layui-form" id="f_auto" method="post"
              action="${pageContext.request.contextPath}/mes/updateMessage/${pageNum}${keywordPath}.do">
            <%-- 表单只支持 POST，用 _method=put + HiddenHttpMethodFilter 转成 PUT --%>
            <input type="hidden" name="_method" value="put"/>
            <input type="hidden" value="${mes.id}" name="id" id="id" class="layui-input"/>

            <div class="layui-form-item">
                <label for="uid" class="layui-form-label">
                    <span class="">用户</span>
                </label>
                <div class="layui-input-inline">
                    <%-- lay-search：输入关键字实时过滤下拉选项（纯前端筛选，提交的仍是原 select 的值） --%>
                    <select id="uid" name="user.uid" class="layui-input" lay-search>
                        <option value="">请选择用户</option>
                        <c:forEach items="${userList}" var="u">
                            <option value="${u.uid}" <c:if test="${u.uid == mes.uid}">selected</c:if>>${u.uid} - <c:out value="${u.name}"/></option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="ask" class="layui-form-label">
                    <span class="">问题描述</span>
                </label>
                <div class="layui-input-inline">
                    <textarea id="ask" name="ask" autocomplete="off" class="layui-textarea" readonly><c:out value="${mes.ask}"/></textarea>
                </div>
            </div>

            <c:choose>
                <c:when test="${mes.addtime != null}">
                    <fmt:formatDate value="${mes.addtime}" pattern="yyyy-MM-dd'T'HH:mm:ss" var="askTimeStr"/>
                </c:when>
                <c:otherwise>
                    <c:set var="askTimeStr" value=""/>
                </c:otherwise>
            </c:choose>
            <div class="layui-form-item">
                <label for="addtime" class="layui-form-label">
                    <span class="">提问时间</span>
                </label>
                <div class="layui-input-inline">
                    <input type="datetime-local" step="1" id="addtime" name="addtime" class="layui-input"
                           value="${askTimeStr}">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="isreply" class="layui-form-label">
                    <span class="">是否回复</span>
                </label>
                <div class="layui-input-inline">
                    <select id="isreply" name="isreply" lay-filter="isreply" class="layui-input">
                        <option value="0" <c:if test="${mes.isreply != 1}">selected</c:if>>未回复</option>
                        <option value="1" <c:if test="${mes.isreply == 1}">selected</c:if>>已回复</option>
                    </select>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="doctor.d_id" class="layui-form-label">
                    <span class="">回复医生</span>
                </label>
                <div class="layui-input-inline">
                    <select id="doctor.d_id" name="doctor.d_id" class="layui-input" lay-search>
                        <option value="">请选择医生</option>
                        <c:forEach items="${doctorList}" var="d">
                            <option value="${d.d_id}" <c:if test="${mes.d_id != null && d.d_id == mes.d_id}">selected</c:if>>${d.d_id} - <c:out value="${d.d_name}"/></option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="reply" class="layui-form-label">
                    <span class="">问题回复</span>
                </label>
                <div class="layui-input-inline">
                    <textarea id="reply" name="reply" autocomplete="off" class="layui-textarea"
                              placeholder="请输入回复内容"><c:out value="${mes.reply}"/></textarea>
                </div>
            </div>

            <c:choose>
                <c:when test="${mes.updatetime != null}">
                    <fmt:formatDate value="${mes.updatetime}" pattern="yyyy-MM-dd'T'HH:mm:ss" var="replyTimeStr"/>
                </c:when>
                <c:otherwise>
                    <c:set var="replyTimeStr" value=""/>
                </c:otherwise>
            </c:choose>
            <div class="layui-form-item">
                <label for="updatetime" class="layui-form-label">回复时间：</label>
                <div class="layui-input-inline">
                    <input type="datetime-local" step="1" id="updatetime" name="updatetime" class="layui-input"
                           value="${replyTimeStr}">
                </div>
            </div>

            <div class="layui-form-item">
                <div class="layui-input-block">
                    <button class="layui-btn" type="submit">提交</button>
                    <button class="layui-btn" type="button"
                            onclick="location.href='${pageContext.request.contextPath}/mes/getMessagePage/${pageNum}${keywordPath}.do'">
                        返回
                    </button>
                </div>
            </div>
        </form>
    </div>
</div>

<script>
    // layui 2.4.5 的下拉搜索只在 keyup 时按输入内容过滤选项；
    // 中文输入法组词/上屏时可能只触发 input、compositionend 而不触发 keyup，
    // 这里在 document 上用事件委托统一监听并重新派发原生 keyup，让过滤结果和“无匹配项”提示及时刷新
    // （事件委托在 layui 重新渲染下拉后依然有效）。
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

    layui.use(['form'], function () {
        var form = layui.form;
        // 打开页面时的是否回复状态：true 已回复，false 未回复
        var initialReplied = ${mes.isreply == 1};
        // 切到“未回复”前暂存医生、回复内容、回复时间，切回“已回复”时恢复
        var replyBackup = null;

        var $doctor = $('select[name="doctor.d_id"]');
        var $reply = $('#reply');
        var $updatetime = $('#updatetime');

        function enableReplyFields() {
            $doctor.removeAttr('disabled');
            $reply.removeAttr('disabled');
            $updatetime.removeAttr('disabled');
            form.render('select');
        }

        function disableReplyFields() {
            $doctor.attr('disabled', 'disabled');
            $reply.attr('disabled', 'disabled');
            $updatetime.attr('disabled', 'disabled');
            form.render('select');
        }

        // 切到未回复：暂存并清空医生、回复内容、回复时间，同时禁用
        function toUnreplied() {
            if (replyBackup === null) {
                replyBackup = {
                    doctor: $doctor.val() || '',
                    reply: $reply.val() || '',
                    updatetime: $updatetime.val() || ''
                };
            }
            $doctor.val('');
            $reply.val('');
            $updatetime.val('');
            disableReplyFields();
        }

        // 切到已回复：恢复之前暂存的内容；没有暂存且时间为空时默认当前时间
        function toReplied() {
            if (replyBackup !== null) {
                $doctor.val(replyBackup.doctor);
                $reply.val(replyBackup.reply);
                $updatetime.val(replyBackup.updatetime);
                replyBackup = null;
            }
            if (!$.trim($updatetime.val())) {
                $updatetime.val(toDateTimeLocal(new Date()));
            }
            enableReplyFields();
        }

        // 切换“是否回复”下拉
        form.on('select(isreply)', function (data) {
            if (data.value === '1') {
                toReplied();
            } else {
                toUnreplied();
            }
        });

        // 页面初始状态：已回复正常显示；未回复禁用医生、回复内容、回复时间
        if (initialReplied) {
            enableReplyFields();
        } else {
            disableReplyFields();
        }
    });
</script>
</body>
</html>
