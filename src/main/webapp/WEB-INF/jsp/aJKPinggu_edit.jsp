<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    // 筛选条件（用户姓名）：编辑完成后要回到带条件的列表，条件需要 URL 编码
    Object pingguEditNameAttr = request.getAttribute("name");
    String pingguEditName = (pingguEditNameAttr == null) ? "" : pingguEditNameAttr.toString().trim();
    String pingguEditNamePath = "";
    if (!pingguEditName.isEmpty()) {
        pingguEditNamePath = "/" + java.net.URLEncoder.encode(pingguEditName, "UTF-8").replace("+", "%20");
    }
    request.setAttribute("namePath", pingguEditNamePath);
%>
<html>
<head>
    <title>修改评估信息</title>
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

        /* 医生编号/健康状态下拉框：layui 全局样式会隐藏原生 select，这里强制显示并与输入框样式统一 */
        .layui-form select.layui-input {
            display: block !important;
            height: 38px;
            line-height: 38px;
            padding: 0 10px;
            background-color: #fff;
        }

        .form-tip {
            color: #c00;
            padding: 0 20px 10px;
        }
    </style>
    <script>
        // 与数据库 varchar(200) 对应的最大长度
        var MAX_TEXT_LENGTH = 200;

        $(function () {
            // 提交前做非空和长度校验
            $('#f_auto').submit(function () {
                // id 里带点号不能用 #id 选择，按 name 取医生下拉框的值
                var doctorId = $.trim($('select[name="doctor.d_id"]').val());
                var physicalState = $.trim($('#physical_state').val());
                var diagnosticReport = $.trim($('#diagnostic_report').val());
                var analyse = $.trim($('#analyse').val());

                if (!doctorId) { alert('请选择医生'); return false; }
                if (!physicalState) { alert('请选择健康状态'); return false; }
                if (!diagnosticReport) { alert('请输入诊断报告'); return false; }
                if (!analyse) { alert('请输入分析'); return false; }
                if (diagnosticReport.length > MAX_TEXT_LENGTH) {
                    alert('诊断报告不能超过 ' + MAX_TEXT_LENGTH + ' 个字');
                    return false;
                }
                if (analyse.length > MAX_TEXT_LENGTH) {
                    alert('分析不能超过 ' + MAX_TEXT_LENGTH + ' 个字');
                    return false;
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
              action="${pageContext.request.contextPath}/pinggu/updateJkPinggu/${pageNum}${namePath}.do">
            <%-- 表单只支持 POST，用 _method=put + HiddenHttpMethodFilter 转成 PUT --%>
            <input type="hidden" name="_method" value="put"/>
            <input type="hidden" value="${pinggu.id}" name="id" id="id" class="layui-input"/>

            <div class="layui-form-item">
                <label for="user.uid" class="layui-form-label">
                    <span class="">用户编号</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="user.uid" name="user.uid" autocomplete="off"
                           value="${pinggu.uid}" class="layui-input" readonly>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="doctor.d_id" class="layui-form-label">
                    <span class="">医生编号</span>
                </label>
                <div class="layui-input-inline">
                    <select id="doctor.d_id" name="doctor.d_id" class="layui-input">
                        <c:forEach items="${doctorList}" var="d">
                            <option value="${d.d_id}" <c:if test="${d.d_id == pinggu.d_id}">selected</c:if>>${d.d_id} - <c:out value="${d.d_name}"/></option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="layui-form-item">
                <label class="layui-form-label">
                    <span>健康状态</span>
                </label>
                <div class="layui-input-block">
                    <select id="physical_state" name="physical_state" class="layui-input">
                        <option value="稳定" <c:if test="${pinggu.physical_state == '稳定'}">selected</c:if>>稳定</option>
                        <option value="危急" <c:if test="${pinggu.physical_state == '危急'}">selected</c:if>>危急</option>
                        <option value="恢复中" <c:if test="${pinggu.physical_state == '恢复中'}">selected</c:if>>恢复中</option>
                    </select>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="diagnostic_report" class="layui-form-label">
                    <span class="">诊断报告</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="diagnostic_report" name="diagnostic_report" autocomplete="off"
                           value="<c:out value='${pinggu.diagnostic_report}'/>" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="analyse" class="layui-form-label">
                    <span class="">分析</span>
                </label>
                <div class="layui-input-inline">
                    <textarea id="analyse" name="analyse" autocomplete="off"
                              class="layui-textarea"><c:out value="${pinggu.analyse}"/></textarea>
                </div>
            </div>

            <fmt:formatDate value="${pinggu.record_time}" pattern="yyyy-MM-dd HH:mm:ss" var="recordTimeStr"/>
            <div class="layui-form-item">
                <label class="layui-form-label">记录时间：</label>
                <div class="layui-input-inline">
                    <input type="text" id="AddTime" name="AddTime" class="layui-input"
                           value="${recordTimeStr}" readonly>
                </div>
            </div>

            <div class="layui-form-item">
                <div class="layui-input-block">
                    <button class="layui-btn" type="submit">提交</button>
                    <button class="layui-btn" type="button"
                            onclick="location.href='${pageContext.request.contextPath}/pinggu/getJkPingguPage/${pageNum}${namePath}.do'">
                        返回
                    </button>
                </div>
            </div>
        </form>
    </div>
</div>

</body>
</html>
