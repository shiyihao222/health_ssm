<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>医生AI分析</title>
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

        /* 顶部医生信息 */
        .user-card {
            display: flex;
            align-items: center;
        }

        .avatar-wrap {
            width: 110px;
            height: 110px;
            flex: 0 0 110px;
            border-radius: 10px;
            overflow: hidden;
            border: 1px solid #e6e6e6;
            background: #fafafa;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-right: 18px;
        }

        .avatar-wrap img {
            display: block;
            width: 100%;
            height: 100%;
            object-fit: cover;
        }

        .avatar-empty {
            color: #999;
            font-size: 13px;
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

        /* 身份证信息表格 */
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
        }

        .info-table td {
            padding: 9px 10px;
            font-size: 14px;
            color: #222;
            border-bottom: 1px dashed #e6e6e6;
        }

        .badge {
            display: inline-block;
            padding: 1px 9px;
            font-size: 12px;
            border-radius: 10px;
            margin-right: 8px;
        }

        .badge-ok {
            color: #009688;
            background: #e6f5f5;
            border: 1px solid #b8e1e1;
        }

        .badge-warn {
            color: #b58105;
            background: #fdf6e3;
            border: 1px solid #f5deb3;
        }

        .status-msg {
            font-size: 12px;
            color: #888;
        }

        .code-note {
            margin-left: 8px;
            font-size: 12px;
            color: #999;
        }

        .foot-note {
            margin-top: 10px;
            font-size: 12px;
            color: #999;
        }

        /* AI面相分析 */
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
    </style>
</head>
<body>
<div class="wrap">
    <%-- 医生基本信息与头像 --%>
    <div class="card user-card">
        <div class="avatar-wrap">
            <c:choose>
                <c:when test="${not empty photoUrl}">
                    <img src="<c:out value='${photoUrl}'/>" alt="医生头像"
                         onerror="this.style.display='none';document.getElementById('avatarEmpty').style.display='inline';">
                    <span class="avatar-empty" id="avatarEmpty" style="display:none;">暂无头像</span>
                </c:when>
                <c:otherwise>
                    <span class="avatar-empty">暂无头像</span>
                </c:otherwise>
            </c:choose>
        </div>
        <div class="user-meta">
            <div class="user-name">
                <c:out value="${doctor.d_name}"/>
                <span class="ai-tag">AI 分析</span>
            </div>
            <div class="user-sub">
                医生编号：${doctor.d_id} · 账号：<c:out value="${doctor.d_account}"/> ·
                <c:out value="${doctor.gender}"/> · ${doctor.age} 岁 ·
                <c:out value="${doctor.pro_title}"/>
            </div>
            <div class="user-note">AI 将根据身份证号解析出生地、出生日期，并结合头像生成面相分析。</div>
        </div>
    </div>

    <%-- 一、身份证信息解析 --%>
    <div class="card">
        <div class="section-title">一、身份证信息解析</div>
        <table class="info-table">
            <tr>
                <th>身份证号</th>
                <td><c:out value="${idInfo.number}"/></td>
                <th>校验状态</th>
                <td>
                    <c:choose>
                        <c:when test="${idInfo.valid}">
                            <span class="badge badge-ok">校验通过</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge badge-warn">需注意</span>
                        </c:otherwise>
                    </c:choose>
                    <span class="status-msg"><c:out value="${idInfo.message}"/></span>
                </td>
            </tr>
            <tr>
                <th>出生日期</th>
                <td>
                    <c:choose>
                        <c:when test="${not empty idInfo.birthDate}">
                            <c:out value="${idInfo.birthDate}"/>
                            <c:if test="${idInfo.age >= 0}">（${idInfo.age} 岁）</c:if>
                        </c:when>
                        <c:otherwise>—</c:otherwise>
                    </c:choose>
                </td>
                <th>性别（身份证）</th>
                <td>
                    <c:choose>
                        <c:when test="${not empty idInfo.gender}"><c:out value="${idInfo.gender}"/></c:when>
                        <c:otherwise>—</c:otherwise>
                    </c:choose>
                </td>
            </tr>
            <tr>
                <th>出生地</th>
                <td colspan="3">
                    <c:choose>
                        <c:when test="${not empty idInfo.birthplace}"><c:out value="${idInfo.birthplace}"/></c:when>
                        <c:otherwise>—</c:otherwise>
                    </c:choose>
                    <c:if test="${not empty idInfo.regionCode}">
                        <span class="code-note">地区代码：<c:out value="${idInfo.regionCode}"/></span>
                    </c:if>
                </td>
            </tr>
        </table>
        <div class="foot-note">出生地依据身份证前 6 位行政区划代码解析，出生日期依据第 7-14 位解析。</div>
    </div>

    <%-- 二、AI面相分析 --%>
    <div class="card">
        <div class="ai-head">
            <span class="section-title" style="margin-bottom:0;">二、AI 面相分析</span>
            <span class="ai-mode" id="aiMode">AI面相分析</span>
        </div>
        <div class="ai-loading" id="aiLoading">AI 正在分析头像照片，请稍候...</div>
        <div class="ai-message" id="aiMessage"></div>
        <pre class="ai-content" id="aiContent"></pre>
    </div>

    <div class="btn-line">
        <button type="button" class="layui-btn" id="aiBtn" onclick="faceAnalyze()">
            <i class="layui-icon">&#xe63a;</i>重新分析
        </button>
        <button type="button" class="layui-btn layui-btn-primary" onclick="closePage()">关闭</button>
    </div>
</div>

<script type="text/javascript">
    // 项目上下文路径（部署在 ROOT 时为空字符串）
    var contextPath = '${pageContext.request.contextPath}';
    // 当前医生编号
    var dId = '${doctor.d_id}';
    // 是否有可用的头像文件
    var hasPhoto = ${hasPhoto == true};
    // 防止重复请求导致重复调用大模型
    var aiLoading = false;

    // 调用 AI 面相分析接口（页面打开时自动调用，点击“重新分析”也会调用）
    function faceAnalyze() {
        if (aiLoading) {
            return;
        }
        if (!hasPhoto) {
            $("#aiLoading").hide();
            $("#aiMode").text("AI面相分析");
            $("#aiMessage").text("该医生暂无可用头像，无法进行面相分析。").show();
            $("#aiContent").text("");
            return;
        }
        aiLoading = true;
        // 注意：本页用的是 jQuery 1.3.2，没有 .prop()，禁用按钮要用 .attr()
        $("#aiBtn").attr("disabled", "disabled").addClass("layui-btn-disabled");
        $("#aiLoading").show();
        $("#aiMessage").hide().text("");
        $("#aiContent").text("");
        $.ajax({
            type: "post",
            url: contextPath + "/doctor/aiAnalyze/" + dId + ".do",
            dataType: "json",
            timeout: 120000,
            success: function (data) {
                aiLoading = false;
                $("#aiBtn").removeAttr("disabled").removeClass("layui-btn-disabled");
                $("#aiLoading").hide();
                $("#aiMode").text(data.mode ? data.mode : "AI面相分析");
                if (data.message != null && data.message !== "") {
                    $("#aiMessage").text(data.message).show();
                } else {
                    $("#aiMessage").hide().text("");
                }
                $("#aiContent").text(data.content ? data.content : "没有获取到面相分析内容...");
            },
            error: function () {
                aiLoading = false;
                $("#aiBtn").removeAttr("disabled").removeClass("layui-btn-disabled");
                $("#aiLoading").hide();
                $("#aiMode").text("AI面相分析");
                $("#aiMessage").text("AI面相分析请求失败，请稍后重试...").show();
                $("#aiContent").text("");
            }
        });
    }

    // 关闭页面：在弹层 iframe 中时关闭弹层，否则回到医生列表
    function closePage() {
        if (window.parent && window.parent !== window && window.parent.layui) {
            var parentLayer = window.parent.layui.layer;
            var index = parentLayer.getFrameIndex(window.name);
            if (index !== undefined && index !== null) {
                parentLayer.close(index);
                return;
            }
        }
        window.location.href = contextPath + '/doctor/getDoctorPage/1.do';
    }

    // 页面打开后自动分析一次
    $(function () {
        faceAnalyze();
    });
</script>
</body>
</html>
