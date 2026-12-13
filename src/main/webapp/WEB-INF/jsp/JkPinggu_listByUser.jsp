<%@ page contentType="text/html;charset=UTF-8" language="java"%>

<html>
<head>
    <title>健康评估列表</title>
    <meta name="renderer" content="webkit|ie-comp|ie-stand">
    <meta http-equiv="X-UA-Compatible" content="IE=edge,chrome=1">
    <meta name="viewport" content="width=device-width,user-scalable=yes, minimum-scale=0.4, initial-scale=0.8,target-densitydpi=low-dpi" />
    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <script type="text/javascript" src="/js/jquery-3.6.0.min.js"></script>
    <script src="/lib/layui/layui.js"></script>
    <script type="text/javascript" src="/js/xadmin.js"></script>
    <script src="/layui_exts/excel.js"></script>
    <style>
        body {
            background-image: url('/img/mibai2.jpeg');
            background-size: cover;
            background-repeat: no-repeat;
            background-attachment: fixed;
        }
        .card-header {
            display: none;
        }

        .card-container {
            display: flex;
            flex-direction: column;
            align-items: center; /* 居中对齐 */
            gap: 20px;
        }

        .card {
            border: 1px solid #e2e2e2;
            padding: 30px; /* 增加内边距 */
            border-radius: 5px;
            box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
            background-color: #fff;
            width: 80%; /* 调整卡片宽度 */
            max-width: 600px; /* 最大宽度 */
            font-size: 1.2em; /* 放大字体 */
        }

        .card-header {
            font-weight: bold;
            margin-bottom: 10px;
        }

        .card-content {
            margin-bottom: 10px;
        }

        .card-footer {
            text-align: center; /* 居中对齐 */
            font-size: 0.9em;
            color: #888;
        }

        .consult-button {
            display: inline-block;
            padding: 10px 20px;
            margin-top: 10px;
            font-size: 1em;
            color: #fff;
            background-color: #1E9FFF; /* 按钮颜色 */
            border: none;
            border-radius: 5px;
            cursor: pointer;
            text-decoration: none;
        }

        .consult-button:hover {
            background-color: #0C7CD5; /* 按钮悬停颜色 */
        }
    </style>
</head>
<body>
<div class="x-nav">
    <span class="layui-breadcrumb">
        <a href="">首页</a>
        <a>健康评估列表</a>
    </span>
    <a class="layui-btn layui-btn-small" style="line-height:1.6em;margin-top:3px;float:right" title="刷新">
        <i class="layui-icon" style="line-height:30px">ဂ</i>
    </a>
</div>
<div class="x-body">

    <%-- 卡片数据 --%>
    <div class="card-container">
        
            <div class="card">
                <div class="card-header">评估 ID: </div>
                <div class="card-content">
                    <p><strong>创建时间:</strong> </p>
                    <p><strong>诊断医生:</strong> </p>
                    <p><strong>身体状况:</strong> </p>
                    <p><strong>诊断报告:</strong> </p>
                    <p><strong>分析:</strong> </p>
                </div>
                <div class="card-footer">
                    记录时间: 
                    <br>
                    <a class="consult-button">去咨询</a>
                </div>
            </div>
        
    </div>
</div>
</body>
</html>
