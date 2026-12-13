<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>后台登录</title>
    <link rel="stylesheet" href="/css/pg_btn.css">
    <script type="text/javascript" src="./js/jquery-1.3.2.min.js"></script>
    <script src="lib/layui/layui.js"></script>
    <script type="text/javascript" src="./js/xadmin.js"></script>
</head>
<body>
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
