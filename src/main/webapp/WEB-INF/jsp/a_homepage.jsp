<%--
  Created by IntelliJ IDEA.
  User: zky
  Date: 2024/6/13
  Time: 11:44
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<html>
<head>
    <title>康同e家</title>
    <meta name="renderer" content="webkit|ie-comp|ie-stand">
    <meta http-equiv="X-UA-Compatible" content="IE=edge,chrome=1">
    <meta name="viewport" content="width=device-width,user-scalable=yes, minimum-scale=0.4, initial-scale=0.8,target-densitydpi=low-dpi" />
    <link rel="icon" href="/images/favicon03.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/layui/css/layui.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <script type="text/javascript" src="/js/jquery-1.3.2.min.js"></script>
    <script src="/layui/layui.js"></script>
    <script type="text/javascript" src="/js/xadmin.js"></script>
    <script src="/layui_exts/excel.js"></script>

    <style>
        .o_div{
            background: url("/images/01.jpg") no-repeat;
        }
        .o_span{
            display: block;
            text-align: center;
            font-size: 20px;
            letter-spacing:8px
        }
    </style>
</head>
<body>
<!-- 顶部开始 -->
<div class="container">
    <div class="logo"><a href=" ">康同e家</a ></div>
    <div class="left_open">
        <i title="展开左侧栏" class="iconfont">&#xe699;</i>
    </div>
    <ul class="layui-nav left fast-add" lay-filter="">
        <li class="layui-nav-item">
            <a href="javascript:;">咨讯</a >
            <dl class="layui-nav-child"> <!-- 二级菜单 -->
                <dd><a onclick="" href="https://news.sina.com.cn/"><i class="layui-icon">&#xe7ae;</i>新闻</a ></dd>
                <dd><a onclick="" href="https://ent.sina.com.cn/"><i class="layui-icon">&#xe653;</i>娱乐</a ></dd>
                <dd><a onclick="" href="https://www.hupu.com/"><i class="layui-icon">&#xe628;</i>体育</a ></dd>
            </dl>
        </li>
    </ul>
    <ul class="layui-nav right" lay-filter="">
        <li class="layui-nav-item">
            <a href="javascript:;"><img src="images/favicon04.ico" class="layui-nav-img"></a >
            <dl class="layui-nav-child"> <!-- 二级菜单 -->
                <dd><a>退出</a ></dd>
            </dl>
        </li>
        <li class="layui-nav-item to-index"><a>前台首页</a ></li>
    </ul>

</div>
<!-- 顶部结束 -->
<!-- 中部开始 -->
<!-- 左侧菜单开始 -->
<div class="left-nav">
    <div id="side-nav">
        <ul id="nav">
            <li>
                <a _href="/user/getUserPage/1.do">
                    <%--<i class="iconfont">&#59095;</i>--%>
                    <i class="iconfont layui-icon">&#xe770;</i>
                    <cite>用户管理</cite>
                </a >
            </li>

            <li>
                <a _href="/doctor/getDoctorPage/1.do">
                    <i class="iconfont layui-icon">&#xe770;</i>
                    <cite>医生管理</cite>
                </a >
            </li>

            <li>
                <a _href="/eat/getEatRecordPage/1.do">
                    <i class="layui-icon">&#xe632;</i>
                    <cite>饮食记录管理</cite>
                </a >
            </li>

            <li>
                <a _href="/sport/getSportRecordPage/1.do">
                    <i class="layui-icon">&#xe632;</i>
                    <cite>运动记录管理</cite>
                </a >
            </li>

            <li>
                <a _href="/jkxx/getJKXinXiPage/1.do">
                    <i class="layui-icon">&#xe631;</i>
                    <cite>健康信息管理</cite>
                </a >
            </li>

            <li>
                <a _href="/pinggu/getJkPingguPage/1.do">
                    <i class="layui-icon">&#xe631;</i>
                    <cite>健康评估管理</cite>
                </a >
            </li>

            <li>
                <a _href="/mes/getMessagePage/1.do">
                    <i class="layui-icon">&#xe63c;</i>
                    <cite>问答记录管理</cite>
                </a >
            </li>
        </ul>
    </div>
</div>
<!-- <div class="x-slide_left"></div> -->
<!-- 左侧菜单结束 -->
<!-- 右侧主体开始 -->
<div class="page-content">
    <div class="layui-tab tab" lay-filter="xbs_tab" lay-allowclose="false">
        <ul class="layui-tab-title">
            <li class="home"><i class="layui-icon">&#xe68e;</i>我的桌面</li>
        </ul>
        <div class="layui-tab-content" >
            <div class="layui-tab-item layui-show o_div" >
                <span class="o_span">admin管理员，欢迎来到康同e家！</span>
                <div style="display: flex; justify-content: center; margin-top: 30px;">
                    <img src="/images/clock.png" width="150">
                </div>
                <div class="layui-col-md6" style="padding: 30px;left: 60px;background-color: #F2F2F2;"></div>
            </div>
        </div>
    </div>
</div>

<div class="page-content-bg"></div>
<!-- 右侧主体结束 -->
<!-- 中部结束 -->
<!-- 底部开始 -->
<div class="footer">
    <div class="copyright">康同e家</div>
</div>
<!-- 底部结束 -->
<script>
    layui.config({
        base: 'layui_exts/',
    }).extend({
        excel: 'excel',
    });
</script>
</body>
</html>