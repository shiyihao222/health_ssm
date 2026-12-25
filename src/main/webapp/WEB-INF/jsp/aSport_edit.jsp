<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    // 筛选条件（用户编号或姓名）：编辑完成后要回到带条件的列表，条件需要 URL 编码
    Object sportEditKeywordAttr = request.getAttribute("keyword");
    String sportEditKeyword = (sportEditKeywordAttr == null) ? "" : sportEditKeywordAttr.toString().trim();
    String sportEditKeywordPath = "";
    if (!sportEditKeyword.isEmpty()) {
        sportEditKeywordPath = "/" + java.net.URLEncoder.encode(sportEditKeyword, "UTF-8").replace("+", "%20");
    }
    request.setAttribute("keywordPath", sportEditKeywordPath);
%>
<html>
<head>
    <title>修改运动信息</title>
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
        // 与数据库 varchar(200) 对应的最大长度
        var MAX_TEXT_LENGTH = 200;

        $(function () {
            // 提交前做非空和长度校验
            $('#f_auto').submit(function () {
                var exerciseEvent = $.trim($('#exerciseEvent').val());
                var exerciseContent = $.trim($('#exerciseContent').val());
                var exerciseDuration = $.trim($('#exerciseDuration').val());

                if (!exerciseEvent) { alert('请输入锻炼项目'); return false; }
                if (!exerciseContent) { alert('请输入锻炼内容'); return false; }
                if (!exerciseDuration) { alert('请输入锻炼时长'); return false; }
                if (exerciseEvent.length > MAX_TEXT_LENGTH) {
                    alert('锻炼项目不能超过 ' + MAX_TEXT_LENGTH + ' 个字');
                    return false;
                }
                if (exerciseDuration.length > MAX_TEXT_LENGTH) {
                    alert('锻炼时长不能超过 ' + MAX_TEXT_LENGTH + ' 个字');
                    return false;
                }
                if (exerciseContent.length > MAX_TEXT_LENGTH) {
                    alert('锻炼内容不能超过 ' + MAX_TEXT_LENGTH + ' 个字');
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
            <div class="form-tip">${msg}</div>
        </c:if>
        <form class="layui-form" id="f_auto" method="post"
              action="${pageContext.request.contextPath}/sport/updateSportRecord/${pageNum}${keywordPath}.do">
            <%-- 表单只支持 POST，用 _method=put + HiddenHttpMethodFilter 转成 PUT --%>
            <input type="hidden" name="_method" value="put"/>
            <input type="hidden" value="${sport.id}" name="id" id="id" class="layui-input"/>

            <div class="layui-form-item">
                <label for="user.uid" class="layui-form-label">
                    <span class="">用户编号</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="user.uid" name="user.uid" autocomplete="off"
                           value="${sport.uid}" class="layui-input" readonly>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="user.name" class="layui-form-label">
                    <span class="">用户姓名</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="user.name" name="user.name" autocomplete="off"
                           value="<c:out value='${sport.user.name}'/>" class="layui-input" readonly>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="exerciseEvent" class="layui-form-label">
                    <span class="">锻炼项目</span>
                </label>
                <div class="layui-input-inline">
                    <textarea id="exerciseEvent" name="exerciseEvent" autocomplete="off"
                              class="layui-textarea"><c:out value='${sport.exerciseEvent}'/></textarea>
                </div>
            </div>
            <div class="layui-form-item">
                <label for="exerciseContent" class="layui-form-label">
                    <span class="">锻炼内容</span>
                </label>
                <div class="layui-input-inline">
                    <textarea id="exerciseContent" name="exerciseContent" autocomplete="off"
                              class="layui-textarea"><c:out value='${sport.exerciseContent}'/></textarea>
                </div>
            </div>

            <div class="layui-form-item">
                <label for="exerciseDuration" class="layui-form-label">
                    <span class="">锻炼时长</span>
                </label>
                <div class="layui-input-inline">
                    <input type="text" id="exerciseDuration" name="exerciseDuration" autocomplete="off"
                           value="<c:out value='${sport.exerciseDuration}'/>" class="layui-input">
                </div>
            </div>

            <div class="layui-form-item">
                <div class="layui-input-block">
                    <button class="layui-btn" type="submit">提交</button>
                    <button class="layui-btn" type="button"
                            onclick="location.href='${pageContext.request.contextPath}/sport/getSportRecordPage/${pageNum}${keywordPath}.do'">
                        返回
                    </button>
                </div>
            </div>
        </form>
    </div>
</div>

</body>
</html>
