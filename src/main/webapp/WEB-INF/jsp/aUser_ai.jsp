<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>用户AI分析</title>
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

        /* 顶部用户信息 */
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

        /* 患者状态分析：分析依据的原始数据 */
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
    <%-- 用户基本信息与头像 --%>
    <div class="card user-card">
        <div class="avatar-wrap">
            <c:choose>
                <c:when test="${not empty photoUrl}">
                    <img src="<c:out value='${photoUrl}'/>" alt="用户头像"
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
                <c:out value="${user.name}"/>
                <span class="ai-tag">AI 分析</span>
            </div>
            <div class="user-sub">
                用户编号：${user.uid} · 账号：<c:out value="${user.account}"/> ·
                <c:out value="${user.gender}"/> · ${user.age} 岁
            </div>
            <div class="user-note">AI 将根据身份证号解析出生地、出生日期，结合头像生成面相分析，并结合健康信息、饮食记录和运动记录评估患者状态。</div>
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

    <%-- 三、AI患者状态分析：基于健康信息、饮食记录、运动记录 --%>
    <div class="card">
        <div class="ai-head">
            <span class="section-title" style="margin-bottom:0;">三、AI 患者状态分析</span>
            <span class="ai-mode" id="paMode">AI患者状态分析</span>
        </div>

        <%-- 分析依据：展示三类记录的数量和最近几条原始数据 --%>
        <div class="data-summary">
            <div class="data-title">
                分析依据：健康信息 ${healthCount} 条 · 饮食记录 ${eatCount} 条 · 运动记录 ${sportCount} 条（下方展示各类最近 3 条）
            </div>

            <div class="data-sub">
                <div class="data-sub-title">健康信息<span class="data-count">共 ${healthCount} 条</span></div>
                <c:choose>
                    <c:when test="${empty healthList}">
                        <div class="data-empty">暂无健康信息记录</div>
                    </c:when>
                    <c:otherwise>
                        <table class="data-table">
                            <thead>
                            <tr>
                                <th style="width: 130px;">记录时间</th>
                                <th>身高(cm)</th>
                                <th>体重(kg)</th>
                                <th>血压(mmHg)</th>
                                <th>心率(次/分)</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${healthList}" var="h" varStatus="s">
                                <c:if test="${s.index < 3}">
                                    <tr>
                                        <td><fmt:formatDate value="${h.addtime}" pattern="yyyy-MM-dd HH:mm"/></td>
                                        <td><c:out value="${h.height}"/></td>
                                        <td><c:out value="${h.weight}"/></td>
                                        <td><c:out value="${h.bloodPressure}"/></td>
                                        <td><c:out value="${h.heartRate}"/></td>
                                    </tr>
                                </c:if>
                            </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="data-sub">
                <div class="data-sub-title">饮食记录<span class="data-count">共 ${eatCount} 条</span></div>
                <c:choose>
                    <c:when test="${empty eatList}">
                        <div class="data-empty">暂无饮食记录</div>
                    </c:when>
                    <c:otherwise>
                        <table class="data-table">
                            <thead>
                            <tr>
                                <th style="width: 110px;">日期</th>
                                <th>早餐</th>
                                <th>午餐</th>
                                <th>晚餐</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${eatList}" var="e" varStatus="s">
                                <c:if test="${s.index < 3}">
                                    <tr>
                                        <td><fmt:formatDate value="${e.addtime}" pattern="yyyy-MM-dd"/></td>
                                        <td><c:out value="${e.breakfast}"/></td>
                                        <td><c:out value="${e.lunch}"/></td>
                                        <td><c:out value="${e.dinner}"/></td>
                                    </tr>
                                </c:if>
                            </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="data-sub">
                <div class="data-sub-title">运动记录<span class="data-count">共 ${sportCount} 条</span></div>
                <c:choose>
                    <c:when test="${empty sportList}">
                        <div class="data-empty">暂无运动记录</div>
                    </c:when>
                    <c:otherwise>
                        <table class="data-table">
                            <thead>
                            <tr>
                                <th style="width: 110px;">日期</th>
                                <th style="width: 130px;">锻炼项目</th>
                                <th style="width: 110px;">锻炼时长</th>
                                <th>锻炼内容</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${sportList}" var="sp" varStatus="s">
                                <c:if test="${s.index < 3}">
                                    <tr>
                                        <td><fmt:formatDate value="${sp.addtime}" pattern="yyyy-MM-dd"/></td>
                                        <td><c:out value="${sp.exerciseEvent}"/></td>
                                        <td><c:out value="${sp.exerciseDuration}"/></td>
                                        <td><c:out value="${sp.exerciseContent}"/></td>
                                    </tr>
                                </c:if>
                            </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="ai-loading" id="paLoading">AI 正在结合健康信息、饮食记录和运动记录评估患者状态，请稍候...</div>
        <div class="ai-message" id="paMessage"></div>
        <pre class="ai-content" id="paContent"></pre>
    </div>

    <div class="btn-line">
        <button type="button" class="layui-btn" id="aiBtn" onclick="reanalyzeAll()">
            <i class="layui-icon">&#xe63a;</i>重新分析
        </button>
        <button type="button" class="layui-btn layui-btn-primary" onclick="closePage()">关闭</button>
    </div>
</div>

<script type="text/javascript">
    // 项目上下文路径（部署在 ROOT 时为空字符串）
    var contextPath = '${pageContext.request.contextPath}';
    // 当前用户编号
    var uid = '${user.uid}';
    // 是否有可用的头像文件
    var hasPhoto = ${hasPhoto == true};
    // 防止重复请求导致重复调用大模型
    var aiLoading = false;
    // 患者状态分析是否正在请求
    var paRequesting = false;

    // 根据两个分析请求的状态统一控制“重新分析”按钮是否禁用
    // 注意：本页用的是 jQuery 1.3.2，没有 .prop()，禁用按钮要用 .attr()
    function updateBtnState() {
        if (aiLoading || paRequesting) {
            $("#aiBtn").attr("disabled", "disabled").addClass("layui-btn-disabled");
        } else {
            $("#aiBtn").removeAttr("disabled").removeClass("layui-btn-disabled");
        }
    }

    // 点击“重新分析”：面相分析和患者状态分析都重新生成
    function reanalyzeAll() {
        faceAnalyze();
        patientAnalyze();
    }

    // 调用 AI 面相分析接口（页面打开时自动调用，点击“重新分析”也会调用）
    function faceAnalyze() {
        if (aiLoading) {
            return;
        }
        if (!hasPhoto) {
            $("#aiLoading").hide();
            $("#aiMode").text("AI面相分析");
            $("#aiMessage").text("该用户暂无可用头像，无法进行面相分析。").show();
            $("#aiContent").text("");
            return;
        }
        aiLoading = true;
        updateBtnState();
        $("#aiLoading").show();
        $("#aiMessage").hide().text("");
        $("#aiContent").text("");
        $.ajax({
            type: "post",
            url: contextPath + "/user/aiAnalyze/" + uid + ".do",
            dataType: "json",
            timeout: 120000,
            success: function (data) {
                aiLoading = false;
                updateBtnState();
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
                updateBtnState();
                $("#aiLoading").hide();
                $("#aiMode").text("AI面相分析");
                $("#aiMessage").text("AI面相分析请求失败，请稍后重试...").show();
                $("#aiContent").text("");
            }
        });
    }

    // 调用 AI 患者状态分析接口（根据健康信息、饮食记录、运动记录综合分析）
    function patientAnalyze() {
        if (paRequesting) {
            return;
        }
        paRequesting = true;
        updateBtnState();
        $("#paLoading").show();
        $("#paMessage").hide().text("");
        $("#paContent").text("");
        $.ajax({
            type: "post",
            url: contextPath + "/user/patientAnalyze/" + uid + ".do",
            dataType: "json",
            timeout: 120000,
            success: function (data) {
                paRequesting = false;
                updateBtnState();
                $("#paLoading").hide();
                $("#paMode").text(data.mode ? data.mode : "AI患者状态分析");
                if (data.message != null && data.message !== "") {
                    $("#paMessage").text(data.message).show();
                } else {
                    $("#paMessage").hide().text("");
                }
                // 有错误提示且没有正文时不显示占位文字，避免与提示信息重复
                $("#paContent").text(data.content ? data.content
                    : (data.message ? "" : "没有获取到患者状态分析内容..."));
            },
            error: function () {
                paRequesting = false;
                updateBtnState();
                $("#paLoading").hide();
                $("#paMode").text("AI患者状态分析");
                $("#paMessage").text("AI患者状态分析请求失败，请稍后重试...").show();
                $("#paContent").text("");
            }
        });
    }

    // 关闭页面：在弹层 iframe 中时关闭弹层，否则回到用户列表
    function closePage() {
        if (window.parent && window.parent !== window && window.parent.layui) {
            var parentLayer = window.parent.layui.layer;
            var index = parentLayer.getFrameIndex(window.name);
            if (index !== undefined && index !== null) {
                parentLayer.close(index);
                return;
            }
        }
        window.location.href = contextPath + '/user/getUserPage/1.do';
    }

    // 页面打开后自动分析一次：面相分析 + 患者状态分析
    $(function () {
        reanalyzeAll();
    });
</script>
</body>
</html>
