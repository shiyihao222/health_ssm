<%@ page contentType="text/html;charset=UTF-8" language="java"
         isELIgnored="false" %>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="mft" %>
<html>
<head>
    <title>健康信息详情</title>
    <meta name="renderer" content="webkit|ie-comp|ie-stand">
    <meta http-equiv="X-UA-Compatible" content="IE=edge,chrome=1">
    <meta name="viewport"
          content="width=device-width,user-scalable=yes, minimum-scale=0.4, initial-scale=0.8,target-densitydpi=low-dpi"/>
    <link rel="icon" href="/images/favicon.ico" sizes="32x32"/>
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/layui/css/layui.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <script type="text/javascript" src="/js/jquery-1.3.2.min.js"></script>
    <script src="/layui/layui.js"></script>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-image: url('/img/mibai2.jpeg');
            background-size: cover;
            background-repeat: no-repeat;
            background-attachment: fixed;
            margin: 0;
            padding: 0;
        }

        .card {
            background: white;
            padding: 26px 30px 30px 30px;
            border-radius: 10px;
            box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
            max-width: 780px;
            margin: 40px auto;
        }

        .detail-title {
            font-size: 20px;
            color: #333;
            text-align: center;
            padding-bottom: 16px;
            border-bottom: 2px solid #009688;
            margin-bottom: 10px;
        }

        .detail-table {
            width: 100%;
            border-collapse: collapse;
        }

        .detail-table th {
            width: 100px;
            text-align: right;
            color: #666;
            font-weight: normal;
            font-size: 14px;
        }

        .detail-table td {
            font-size: 14px;
            color: #222;
        }

        .detail-table th, .detail-table td {
            padding: 11px 8px;
            border-bottom: 1px dashed #e6e6e6;
        }

        .btn-line {
            text-align: center;
            margin-top: 26px;
        }

        .ai-panel {
            display: none;
            margin-top: 24px;
            padding: 18px;
            background: #f7fbfb;
            border: 1px solid #d3ebeb;
            border-radius: 8px;
        }

        .ai-head {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 12px;
        }

        .ai-title {
            font-size: 16px;
            color: #009688;
            font-weight: bold;
        }

        .ai-mode {
            font-size: 12px;
            color: #009688;
            background: #e6f5f5;
            border: 1px solid #b8e1e1;
            border-radius: 10px;
            padding: 2px 10px;
        }

        .ai-message {
            display: none;
            color: #b58105;
            background: #fdf6e3;
            border: 1px solid #f5deb3;
            border-radius: 4px;
            padding: 8px 12px;
            margin-bottom: 12px;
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
    </style>
</head>
<body>
<div class="x-body">
    <div class="card">
        <div class="detail-title">用户健康信息详情</div>
        <table class="detail-table">
            <tr>
                <th>用户编号:</th>
                <td>${jk.user.uid}</td>
                <th>用户姓名:</th>
                <td>${jk.user.name}</td>
            </tr>
            <tr>
                <th>性别:</th>
                <td>${jk.user.gender}</td>
                <th>年龄:</th>
                <td>${jk.user.age}</td>
            </tr>
            <tr>
                <th>身高:</th>
                <td>${jk.height} cm</td>
                <th>体重:</th>
                <td>${jk.weight} kg</td>
            </tr>
            <tr>
                <th>心率:</th>
                <td>${jk.heartRate} 次/分</td>
                <th>血压:</th>
                <td>${jk.bloodPressure} mmHg</td>
            </tr>
            <tr>
                <th>信息ID:</th>
                <td>${jk.id}</td>
                <th>BMI:</th>
                <td>${bmi}</td>
            </tr>
            <tr>
                <th>创建时间:</th>
                <td><mft:formatDate value="${jk.addtime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                <th>更新时间:</th>
                <td><mft:formatDate value="${jk.updateTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
            </tr>
        </table>

        <%--AI诊断结果的显示区域--%>
        <div class="ai-panel" id="aiPanel">
            <div class="ai-head">
                <span class="ai-title">健康评估与建议</span>
                <span class="ai-mode" id="aiMode"></span>
            </div>
            <div class="ai-message" id="aiMessage"></div>
            <pre class="ai-content" id="aiContent"></pre>
        </div>
        <div class="btn-line">
            <button type="button" class="layui-btn" id="aiBtn" onclick="aiDiagnosis()">
                <i class="layui-icon">&#xe63a;</i>AI健康诊断
            </button>
            <button type="button" class="layui-btn layui-btn-primary"
                    onclick="history.back()">
                返回列表
            </button>
        </div>
    </div>
</div>

<script type="text/javascript">
    // 项目上下文路径（部署在 ROOT 时为空字符串）
    var contextPath = '${pageContext.request.contextPath}';
    // 防止重复请求导致重复调用大模型
    var aiLoading = false;

    // 点击AI诊断按钮（或页面打开时）触发的函数:
    function aiDiagnosis() {
        if (aiLoading) {
            return;
        }
        aiLoading = true;
        layui.use(["layer"], function () {
            var layer = layui.layer;
            //显示加载提示:
            var index = layer.msg("AI正在分析健康数据,请稍候...", {icon: 16, time: 0, shade: 0.2});
            //通过ajax异步请求AI诊断接口:
            $.ajax({
                type: "post",
                url: contextPath + "/aiDiagnosis/${jk.id}.do",
                dataType: "json",
                timeout: 120000,
                success: function (data) {//成功回调函数
                    aiLoading = false;
                    layer.close(index);
                    $("#aiPanel").show();
                    $("#aiMode").text(data.mode ? data.mode : "");
                    //有提示信息时显示提示(例如未配置密钥或调用失败):
                    if (data.message != null && data.message != "") {
                        $("#aiMessage").text(data.message).show();
                    } else {
                        $("#aiMessage").text("").hide();
                    }
                    $("#aiContent").text(data.content ? data.content : "没有获取到诊断内容...");
                    document.getElementById("aiPanel").scrollIntoView();
                },
                error: function () {//失败回调函数
                    aiLoading = false;
                    layer.close(index);
                    $("#aiPanel").show();
                    $("#aiMode").text("");
                    $("#aiMessage").text("AI诊断请求失败,请稍后重试...").show();
                    $("#aiContent").text("");
                }
            });
        });
    }

    // 进入详情页后自动发起一次AI诊断
    $(function () {
        aiDiagnosis();
    });
</script>
</body>
</html>
