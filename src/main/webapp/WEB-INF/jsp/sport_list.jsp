<%@ page contentType="text/html;charset=UTF-8" language="java"%>

<html>
<head>
    <title>后台登录</title>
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
            font-family: Arial, sans-serif;
            background-color: #f2f2f2;
            margin: 0;
            padding: 0;
            background-image: url('/img/mibai2.jpeg');
            background-size: cover;
            background-repeat: no-repeat;
            background-attachment: fixed;
        }
        .providerView {
            margin: 10px 0;
            font-size: 30px;
            line-height: 45px;
            padding-top: 30px;
            border: 1px dashed #3d4f1b;
        }

        .providerView strong {
            display: inline-block;
            width: 45%;
            text-align: right;
        }

        .providerView span {
            color: #bd644e;
        }

        .providerView a {
            margin-left: 520px;
            position: relative;
            top: 60px;
        }
        .id {
            display: none;
        }
        .page-go-form {
            width: 200px;
            display: flex;
            align-items: center;
            justify-content: flex-end;
        }

        .page-bar {
            display: flex;
            justify-content: space-between;
            align-items: center;
            width: 100%;
            height: 30px;
        }

        .page-num-ul {
            display: flex;
            align-items: center;
            font-size: 14px;
            margin: 0;
            padding-left: 20px;
            list-style: none;
        }

        .pg_a {
            margin: 0 5px;
            text-decoration: none;
        }

        .pg_a:hover {
            color: #00a4ac;
        }

        #inputPage {
            width: 50px;
        }

        .page-btn {
            margin: 0 3px;
            width: 50px;
            cursor: pointer;
            color: #ffffff;
            background-color: #009688;
            border: none;
        }

        .page-btn:hover {
            opacity: 0.7;
            background-color: #009688;
        }

        #f_auto {
            margin: 0 auto;
            margin-top: 40px;
            width: 400px;
        }

        #btn_on {
            width: 260px;
            margin-left: 45px;
        }

        .f_sp {
            letter-spacing: 16px;
        }

        .buttons {
            text-align: center;
            margin-top: 20px;
        }

        .buttons button {
            margin: 0 10px;
        }
    </style>
    
</head>
<body>
<div class="x-nav">
      <span class="layui-breadcrumb">
        <a href="">首页</a>
        <a>运动记录列表</a>
      </span>
    <a class="layui-btn layui-btn-small" style="line-height:1.6em;margin-top:3px;float:right" title="刷新">
        <i class="layui-icon" style="line-height:30px">ဂ</i>
    </a>
</div>

<xblock>
    <button id="addAppartusBtn" class="layui-btn">
        <a>
            <i class="layui-icon">&#xe654;</i>
            添加
        </a>
    </button>

    <span class="x-right" style="line-height:40px">共有数据： 条</span>
</xblock>

<div class="right">
    <div class="location">
        <strong>运动记录页面:</strong>
        <span>管理 >> 信息查看 >>>> </span>
    </div>
    
        <div class="providerView">
           <%-- <p><strong>ID：</strong><span></span></p>--%>
            <p><strong>UID：</strong><span></span></p>
            <p><strong>名称：</strong><span></span></p>
            <p><strong>运动事件：</strong><span></span></p>
            <p><strong>运动时长：</strong><span></span></p>
            <p><strong>运动内容：</strong><span></span></p>
            <p><strong>添加时间：</strong><span></span></p>
            <div class="buttons">
                <button class="layui-btn">修改</button>
                <button class="layui-btn layui-btn-danger">删除</button>
            </div>
        </div>
    
</div>
<div class="page-bar" id="pg_div">
    <ul class="page-num-ul">
        <li class="pg-li">共条记录&nbsp;&nbsp;/页

                <a class="pg_a">首页</a>
                <a class="pg_a">上一页</a>

                <a class="pg_a">下一页</a>
                <a class="pg_a">最后一页</a>
            
        </li>
    </ul>
    <ul class="page-go-form"><label>跳转至</label>
        <input type="text" name="inputPage" id="inputPage" class="page-key" />页
        <button type="button" class="page-btn">GO</button>
    </ul>
</div>
</body>
</html>
