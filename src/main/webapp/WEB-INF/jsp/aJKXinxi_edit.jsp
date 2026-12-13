<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    // 查询条件（用户姓名）：编辑完成后要回到带条件的列表，姓名需要 URL 编码
    Object editNameAttr = request.getAttribute("name");
    String editName = (editNameAttr == null) ? "" : editNameAttr.toString().trim();
    String editNamePath = "";
    if (!editName.isEmpty()) {
        editNamePath = "/" + java.net.URLEncoder.encode(editName, "UTF-8").replace("+", "%20");
    }
    request.setAttribute("namePath", editNamePath);
%>
<html>
<head>
    <title>修改健康信息</title>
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
    </style>
    <script>
        var contextPath = '${pageContext.request.contextPath}';
        var currentUid = '${jk.user.uid}';

        $(function () {
            // 异步加载全部用户，默认选中当前这条健康信息的用户
            loadUsers();
            // 更新时间由系统自动填写，用户不能修改
            setUpdateTime();

            // 提交前做非空和范围校验
            $('#editForm').submit(function () {
                var uid = $.trim($('#uid').val());
                var height = $.trim($('#height').val());
                var weight = $.trim($('#weight').val());
                var bloodPressure = $.trim($('#bloodPressure').val());
                var heartRate = $.trim($('#heartRate').val());

                if (!uid) { alert('请选择用户'); return false; }
                if (!height) { alert('请输入身高'); return false; }
                if (!weight) { alert('请输入体重'); return false; }
                if (!bloodPressure) { alert('请输入血压'); return false; }
                if (!heartRate) { alert('请输入心率'); return false; }

                var heightValue = parseFloat(height);
                if (isNaN(heightValue) || heightValue < 1 || heightValue > 300) {
                    alert('身高必须在 1-300 cm 之间');
                    return false;
                }
                var weightValue = parseFloat(weight);
                if (isNaN(weightValue) || weightValue < 1 || weightValue > 200) {
                    alert('体重必须在 1-200 kg 之间');
                    return false;
                }
                if (!/^\d{1,3}\s*\/\s*\d{1,3}$/.test(bloodPressure)) {
                    alert('血压格式应为高压/低压，例如 120/80');
                    return false;
                }
                var bpParts = bloodPressure.split('/');
                var systolic = parseInt(bpParts[0], 10);
                var diastolic = parseInt(bpParts[1], 10);
                if (systolic < 1 || systolic > 300) {
                    alert('收缩压（高压）必须在 1-300 之间');
                    return false;
                }
                if (diastolic < 1 || diastolic > 200) {
                    alert('舒张压（低压）必须在 1-200 之间');
                    return false;
                }
                if (systolic <= diastolic) {
                    alert('收缩压（高压）必须大于舒张压（低压）');
                    return false;
                }
                if (!/^\d+$/.test(heartRate)) {
                    alert('心率必须是整数');
                    return false;
                }
                var heartRateValue = parseInt(heartRate, 10);
                if (heartRateValue < 30 || heartRateValue > 250) {
                    alert('心率必须在 30-250 次/分钟之间');
                    return false;
                }
                return true;
            });
        });

        // 更新时间只读：页面显示系统当前时间，提交时由 SQL 的 now() 再更新
        function setUpdateTime() {
            var now = new Date();
            var pad = function (n) {
                return n < 10 ? '0' + n : '' + n;
            };
            var text = now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate())
                + ' ' + pad(now.getHours()) + ':' + pad(now.getMinutes()) + ':' + pad(now.getSeconds());
            $('#updatetime').val(text).attr('value', text);
        }

        // 通过 AJAX 加载所有用户，并默认选中 currentUid
        function loadUsers() {
            $.ajax({
                url: contextPath + '/user/getAllUser.do',
                type: 'GET',
                dataType: 'json',
                cache: false,
                timeout: 10000,
                success: function (userList) {
                    var $uid = $('#uid');
                    $uid.empty();
                    $.each(userList, function (index, user) {
                        var selected = (String(user.uid) === currentUid) ? ' selected' : '';
                        $uid.append('<option value="' + user.uid + '"' + selected + '>'
                            + user.name + '（' + user.uid + '）</option>');
                    });
                },
                error: function () {
                    // 服务端已经把全部用户渲染到下拉列表，AJAX 只是刷新；
                    // 请求失败时保留页面上的数据，不再弹出错误。
                }
            });
        }
    </script>
</head>
<body>
<div class="x-body">
    <div class="card">
        <c:if test="${not empty msg}">
            <div class="form-tip">${msg}</div>
        </c:if>
        <form class="layui-form" id="editForm" method="post"
              action="${pageContext.request.contextPath}/jkxx/updateJKXinXi/${pageNum}${namePath}.do">
            <%-- 表单只支持 POST，用 _method=put + HiddenHttpMethodFilter 转成 PUT --%>
            <input type="hidden" name="_method" value="put"/>
            <input type="hidden" name="id" id="id" value="${jk.id}"/>

            <div class="layui-form-item">
                <label for="uid" class="layui-form-label">
                    <span>选择用户</span>
                </label>
                <div class="layui-input-inline">
                    <select id="uid" name="user.uid" class="layui-input">
                        <c:forEach items="${userList}" var="u">
                            <option value="${u.uid}" ${u.uid == jk.user.uid ? 'selected' : ''}>${u.name}（${u.uid}）</option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="height" class="layui-form-label">
                    <span>身高(cm)</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="height" name="height" value="${jk.height}"
                           autocomplete="off" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="weight" class="layui-form-label">
                    <span>体重(kg)</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="weight" name="weight" value="${jk.weight}"
                           autocomplete="off" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="bloodPressure" class="layui-form-label">
                    <span>血压</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="bloodPressure" name="bloodPressure" value="${jk.bloodPressure}"
                           autocomplete="off" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <label for="heartRate" class="layui-form-label">
                    <span>心率</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="heartRate" name="heartRate" value="${jk.heartRate}"
                           autocomplete="off" class="layui-input">
                </div>
            </div>

            <fmt:formatDate value="${jk.updateTime}" pattern="yyyy-MM-dd HH:mm:ss" var="updateTimeStr"/>
            <div class="layui-form-item">
                <label for="updatetime" class="layui-form-label">
                    <span>更新时间(自动)</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="updatetime" value="${updateTimeStr}"
                           autocomplete="off" class="layui-input" readonly
                           style="background:#f5f5f5;" title="系统自动更新，不可修改">
                </div>
            </div>

            <div class="layui-form-item">
                <div class="layui-input-block">
                    <button class="layui-btn" type="submit">提交</button>
                    <button class="layui-btn" type="button"
                            onclick="location.href='${pageContext.request.contextPath}/jkxx/getJKXinXiPage/${pageNum}${namePath}.do'">
                        返回
                    </button>
                </div>
            </div>
        </form>
    </div>
</div>

</body>
</html>
