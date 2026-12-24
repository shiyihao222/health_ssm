<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    // 筛选条件：编辑完成后要回到带条件的列表，条件需要 URL 编码
    Object eatEditKeywordAttr = request.getAttribute("keyword");
    String eatEditKeyword = (eatEditKeywordAttr == null) ? "" : eatEditKeywordAttr.toString().trim();
    String eatEditKeywordPath = "";
    if (!eatEditKeyword.isEmpty()) {
        eatEditKeywordPath = "/" + java.net.URLEncoder.encode(eatEditKeyword, "UTF-8").replace("+", "%20");
    }
    request.setAttribute("keywordPath", eatEditKeywordPath);
%>
<html>
<head>
    <title>修改饮食信息</title>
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
    </style>
    <script>
        $(function () {
            // 服务端校验失败时会带回提示消息（flash 属性），直接弹出来
            var msg = '${msg}';
            if (msg) {
                alert(msg);
            }

            // 提交前做非空和长度校验
            $('#f_auto').submit(function () {
                var breakfast = $.trim($('#breakfast').val());
                var lunch = $.trim($('#lunch').val());
                var dinner = $.trim($('#dinner').val());

                if (!breakfast) { alert('请输入早餐'); return false; }
                if (!lunch) { alert('请输入午餐'); return false; }
                if (!dinner) { alert('请输入晚餐'); return false; }
                if (breakfast.length > 200) { alert('早餐内容不能超过 200 个字'); return false; }
                if (lunch.length > 200) { alert('午餐内容不能超过 200 个字'); return false; }
                if (dinner.length > 200) { alert('晚餐内容不能超过 200 个字'); return false; }
                return true;
            });
        });
    </script>
</head>
<body>
<div class="x-body">
    <div class="card">
    <form class="layui-form" id="f_auto" method="post"
          action="${pageContext.request.contextPath}/eat/updateEatRecord/${pageNum}${keywordPath}.do">
        <%-- 表单只支持 POST，用 _method=put + HiddenHttpMethodFilter 转成 PUT --%>
        <input type="hidden" name="_method" value="put"/>
        <input type="hidden" value="${eat.id}" name="id" id="id" class="layui-input"/>
        <div class="layui-form-item">
            <label for="user.name" class="layui-form-label">
                <span class="">用户姓名</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="user.name" name="user.name" autocomplete="off"
                       value="<c:out value='${eat.user.name}'/>" class="layui-input" readonly>
            </div>
        </div>
        <div class="layui-form-item">
            <label for="breakfast" class="layui-form-label">
                <span class="">早餐</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="breakfast" name="breakfast" autocomplete="off"
                       value="<c:out value='${eat.breakfast}'/>" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item">
            <label for="lunch" class="layui-form-label">
                <span class="">午餐</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="lunch" name="lunch" autocomplete="off"
                       value="<c:out value='${eat.lunch}'/>" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item">
            <label for="dinner" class="layui-form-label">
                <span class="">晚餐</span>
            </label>
            <div class="layui-input-inline">
                <input type="text" id="dinner" name="dinner" autocomplete="off"
                       value="<c:out value='${eat.dinner}'/>" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item">
            <div class="layui-input-block">
                <button class="layui-btn" type="submit">提交</button>
                <button class="layui-btn" type="button" onclick="history.back()">返回</button>
            </div>
        </div>
    </form>
</div>
</div>

</body>
</html>
