<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>运动记录AI分析</title>
    <link rel="icon" href="/images/favicon.ico" sizes="32x32"/>
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/layui/css/layui.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <script type="text/javascript" src="/js/jquery-1.3.2.min.js"></script>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f2f2f2;
            margin: 0;
            padding: 0;
        }

        .wrap {
            padding: 16px 20px 22px 20px;
        }

        .card {
            background: #fff;
            border-radius: 8px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
            padding: 16px 20px;
            margin-bottom: 14px;
        }

        /* 顶部记录/用户信息 */
        .user-card {
            display: flex;
            align-items: center;
        }

        .user-name {
            font-size: 20px;
            font-weight: bold;
            color: #333;
            margin-bottom: 8px;
        }

        .ai-tag {
            display: inline-block;
            margin-left: 8px;
            padding: 0 8px;
            height: 20px;
            line-height: 20px;
            font-size: 12px;
            font-weight: normal;
            color: #fff;
            background: #009688;
            border-radius: 10px;
            vertical-align: 2px;
        }

        .user-sub {
            font-size: 14px;
            color: #555;
            margin-bottom: 6px;
        }

        .user-note {
            font-size: 12px;
            color: #999;
        }

        .section-title {
            font-size: 16px;
            font-weight: bold;
            color: #009688;
            margin-bottom: 12px;
        }

        /* 运动记录信息表格 */
        .info-table {
            width: 100%;
            border-collapse: collapse;
        }

        .info-table th {
            width: 110px;
            text-align: right;
            padding: 9px 10px;
            font-weight: normal;
            font-size: 14px;
            color: #666;
            border-bottom: 1px dashed #e6e6e6;
            white-space: nowrap;
        }

        .info-table td {
            padding: 9px 10px;
            font-size: 14px;
            color: #222;
            border-bottom: 1px dashed #e6e6e6;
            word-break: break-word;
        }

        .sport-text {
            white-space: pre-wrap;
            line-height: 1.7;
        }

        /* AI分析 */
        .ai-head {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 10px;
        }

        .ai-mode {
            font-size: 12px;
            color: #009688;
            background: #e6f5f5;
            border: 1px solid #b8e1e1;
            border-radius: 10px;
            padding: 2px 10px;
        }

        .ai-loading {
            color: #009688;
            font-size: 13px;
            padding: 6px 0;
        }

        .ai-message {
            display: none;
            color: #b58105;
            background: #fdf6e3;
            border: 1px solid #f5deb3;
            border-radius: 4px;
            padding: 8px 12px;
            margin-bottom: 10px;
            font-size: 13px;
            line-height: 1.6;
        }

        .ai-content {
            white-space: pre-wrap;
            word-break: break-word;
            line-height: 1.9;
            font-size: 14px;
            color: #333;
            margin: 0;
            font-family: inherit;
        }

        .btn-line {
            text-align: center;
            padding-top: 4px;
        }

        /* 分析依据：近期其他运动记录 */
        .data-summary {
            margin-bottom: 14px;
        }

        .data-title {
            font-size: 13px;
            color: #666;
            margin-bottom: 10px;
        }

        .data-sub {
            margin-bottom: 10px;
        }

        .data-sub-title {
            font-size: 13px;
            font-weight: bold;
            color: #444;
            margin-bottom: 5px;
        }

        .data-count {
            margin-left: 6px;
            font-size: 12px;
            font-weight: normal;
            color: #999;
        }

        .data-table {
            width: 100%;
            border-collapse: collapse;
            font-size: 12px;
        }

        .data-table th {
            background: #f7fbfb;
            color: #666;
            font-weight: normal;
            text-align: left;
            padding: 5px 7px;
            border: 1px solid #e6eeee;
            white-space: nowrap;
        }

        .data-table td {
            padding: 5px 7px;
            border: 1px solid #e6eeee;
            color: #333;
            word-break: break-word;
            vertical-align: top;
        }

        .data-empty {
            font-size: 12px;
            color: #999;
            padding: 2px 0;
        }
    </style>
</head>
<body>
<div class="wrap">
    <%-- 记录与用户基本信息 --%>
    <div class="card user-card">
        <div class="user-meta">
            <div class="user-name">
                运动记录 #${sport.id}
                <span class="ai-tag">AI 分析</span>
            </div>
            <div class="user-sub">
                用户：<c:out value="${user.name}"/>（编号 ${sport.uid}）·
                <c:out value="${user.gender}"/> · ${user.age} 岁 ·
                记录时间：<fmt:formatDate value="${sport.addtime}" pattern="yyyy-MM-dd HH:mm"/>
            </div>
            <div class="user-note">AI 将根据本条运动记录的锻炼项目、锻炼时长、锻炼内容，并结合该用户近期其他运动记录，分析运动量与运动方式是否合理并给出改进建议。</div>
        </div>
    </div>

    <%-- 一、运动记录信息 --%>
    <div class="card">
        <div class="section-title">一、运动记录信息</div>
        <table class="info-table">
            <tr>
                <th>记录编号</th>
                <td>${sport.id}</td>
                <th>用户姓名</th>
                <td><c:out value="${user.name}"/></td>
            </tr>
            <tr>
                <th>记录时间</th>
                <td><fmt:formatDate value="${sport.addtime}" pattern="yyyy-MM-dd HH:mm"/></td>
                <th>用户编号</th>
                <td>${sport.uid}</td>
            </tr>
            <tr>
                <th>锻炼项目</th>
                <td colspan="3"><div class="sport-text"><c:out value="${sport.exerciseEvent}"/></div></td>
            </tr>
            <tr>
                <th>锻炼时长</th>
                <td colspan="3"><div class="sport-text"><c:out value="${sport.exerciseDuration}"/></div></td>
            </tr>
            <tr>
                <th>锻炼内容</th>
                <td colspan="3"><div class="sport-text"><c:out value="${sport.exerciseContent}"/></div></td>
            </tr>
        </table>
    </div>

    <%-- 二、AI 运动健康分析 --%>
    <div class="card">
        <div class="ai-head">
            <span class="section-title" style="margin-bottom:0;">二、AI 运动健康分析</span>
            <span class="ai-mode" id="aiMode">AI运动分析</span>
        </div>

        <%-- 分析依据：本条记录 + 该用户近期其他运动记录 --%>
        <div class="data-summary">
            <div class="data-title">
                分析依据：本条运动记录（锻炼项目、锻炼时长、锻炼内容） · 该用户其他运动记录 ${recentCount} 条（下方展示最近 3 条）
            </div>
            <div class="data-sub">
                <div class="data-sub-title">该用户近期其他运动记录<span class="data-count">共 ${recentCount} 条</span></div>
                <c:choose>
                    <c:when test="${empty recentList}">
                        <div class="data-empty">暂无其他运动记录</div>
                    </c:when>
                    <c:otherwise>
                        <table class="data-table">
                            <thead>
                            <tr>
                                <th style="width: 120px;">记录时间</th>
                                <th>锻炼项目</th>
                                <th>锻炼时长</th>
                                <th>锻炼内容</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${recentList}" var="r" varStatus="s">
                                <c:if test="${s.index < 3}">
                                    <tr>
                                        <td><fmt:formatDate value="${r.addtime}" pattern="yyyy-MM-dd HH:mm"/></td>
                                        <td><c:out value="${r.exerciseEvent}"/></td>
                                        <td><c:out value="${r.exerciseDuration}"/></td>
                                        <td><c:out value="${r.exerciseContent}"/></td>
                                    </tr>
                                </c:if>
                            </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="ai-loading" id="aiLoading">AI 正在结合本条运动记录和近期运动记录分析运动安排，请稍候...</div>
        <div class="ai-message" id="aiMessage"></div>
        <pre class="ai-content" id="aiContent"></pre>
    </div>

    <div class="btn-line">
        <button type="button" class="layui-btn" id="aiBtn" onclick="analyze()">
            <i class="layui-icon">&#xe63a;</i>重新分析
        </button>
        <button type="button" class="layui-btn layui-btn-primary" onclick="closePage()">关闭</button>
    </div>
</div>

<script type="text/javascript">
    // 项目上下文路径（部署在 ROOT 时为空字符串）
    var contextPath = '${pageContext.request.contextPath}';
    // 当前运动记录编号
    var sportId = '${sport.id}';
    // 防止重复请求导致重复调用大模型
    var aiLoading = false;

    // 根据请求状态控制“重新分析”按钮是否禁用
    // 注意：本页用的是 jQuery 1.3.2，没有 .prop()，禁用按钮要用 .attr()
    function updateBtnState() {
        if (aiLoading) {
            $("#aiBtn").attr("disabled", "disabled").addClass("layui-btn-disabled");
        } else {
            $("#aiBtn").removeAttr("disabled").removeClass("layui-btn-disabled");
        }
    }

    // 调用 AI 运动分析接口（页面打开时自动调用，点击“重新分析”也会调用）
    function analyze() {
        if (aiLoading) {
            return;
        }
        aiLoading = true;
        updateBtnState();
        $("#aiLoading").show();
        $("#aiMessage").hide().text("");
        $("#aiContent").text("");
        $.ajax({
            type: "post",
            url: contextPath + "/sport/aiAnalyze/" + sportId + ".do",
            dataType: "json",
            timeout: 120000,
            success: function (data) {
                aiLoading = false;
                updateBtnState();
                $("#aiLoading").hide();
                $("#aiMode").text(data.mode ? data.mode : "AI运动分析");
                if (data.message != null && data.message !== "") {
                    $("#aiMessage").text(data.message).show();
                } else {
                    $("#aiMessage").hide().text("");
                }
                // 有错误提示且没有正文时不显示占位文字，避免与提示信息重复
                $("#aiContent").text(data.content ? data.content
                    : (data.message ? "" : "没有获取到运动分析内容..."));
            },
            error: function () {
                aiLoading = false;
                updateBtnState();
                $("#aiLoading").hide();
                $("#aiMode").text("AI运动分析");
                $("#aiMessage").text("AI运动分析请求失败，请稍后重试...").show();
                $("#aiContent").text("");
            }
        });
    }

    // 关闭页面：在弹层 iframe 中时关闭弹层，否则回到运动记录列表
    function closePage() {
        if (window.parent && window.parent !== window && window.parent.layui) {
            var parentLayer = window.parent.layui.layer;
            var index = parentLayer.getFrameIndex(window.name);
            if (index !== undefined && index !== null) {
                parentLayer.close(index);
                return;
            }
        }
        window.location.href = contextPath + '/sport/getSportRecordPage/1.do';
    }

    // 页面打开后自动分析一次
    $(function () {
        analyze();
    });
</script>
</body>
</html>
