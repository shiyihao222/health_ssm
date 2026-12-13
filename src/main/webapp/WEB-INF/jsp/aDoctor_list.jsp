<%@ page contentType="text/html;charset=UTF-8" language="java"%>

<html>
<head>
    <title>医生管理</title>
    <meta name="renderer" content="webkit|ie-comp|ie-stand">
    <meta http-equiv="X-UA-Compatible" content="IE=edge,chrome=1">
    <meta name="viewport" content="width=device-width,user-scalable=yes, minimum-scale=0.4, initial-scale=0.8,target-densitydpi=low-dpi" />
    <%--<meta http-equiv="Cache-Control" content="no-siteapp" />--%>

    <link rel="icon" href="/images/favicon.ico" sizes="32x32" />
    <link rel="stylesheet" href="/css/font.css">
    <link rel="stylesheet" href="/css/xadmin.css">
    <script type="text/javascript" src="/js/jquery-1.3.2.min.js"></script>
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
        /*分页按钮样式*/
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
    </style>
    <style type="text/css">
        .layui-table{
            text-align: center;
        }
        .layui-table th{
            text-align: center;
        }
    </style>
    
    <%--引入juery文件--%>
    <script src="/js/jquery-3.6.0.min.js"></script>
    
</head>

<body>
<div class="x-nav">
      <span class="layui-breadcrumb">
        <a href="">首页</a>
        <a>医生列表</a>
      </span>
    <a class="layui-btn layui-btn-small" style="line-height:1.6em;margin-top:3px;float:right" title="刷新">
        <i class="layui-icon" style="line-height:30px">ဂ</i>
    </a>
</div>
<div class="x-body">
    <div class="layui-row">
        <form class="layui-form layui-col-md12 x-so" >
            <input class="layui-input" type="text" placeholder="请输入医生ID" name="d_id" id="d_id" value="">
            <button class="layui-btn"  lay-submit="" lay-filter="search"><i class="layui-icon">&#xe615;</i></button>
        </form>
    </div>

    <xblock>
        <button id="addAppartusBtn" class="layui-btn layui-btn-normal"> <i class="layui-icon">&#xe654;</i>添加</button>
        <span class="x-right" style="line-height:40px">共有数据： 条</span>
    </xblock>

    <%--表格数据--%>
    <table class="layui-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>创建时间</th>
            <th>医生账号</th>
            <th>医生姓名</th>
            <th>性别</th>
            <th>密码</th>
            <th>职称</th>
            <th>年龄</th>
            <th>联系方式</th>
            <th>电子邮箱</th>
            <th>身份证号</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        
            <tr>
                <td class="id"></td>
                <td></td>
                <td></td>
                <td></td>
                <td></td>
                <td></td>
                <td></td>
                <td></td>
                <td></td>
                <td></td>
                <td></td>
                <td class="td-manage">
                    <a title="编辑" class="updateEdit">
                        <i class="layui-icon"></i>
                    </a>
                    <a title="删除">
                        <i class="layui-icon"></i>
                    </a>
                </td>
            </tr>
        
        </tbody>
    </table>

    <%--添加模态框--%>
    <div class="layui-row" id="addModal" style="display: none">
        <div class="layui-col-md10" style="padding: 20px">
            <form class="layui-form" id="addPatientForm" method="post" enctype="multipart/form-data">
                <div class="layui-form-item">
                    <label class="layui-form-label">医生账号：</label>
                    <div class="layui-input-block">
                        <input type="text" id="d_account" name="d_account" class="layui-input" placeholder="请输入医生编号">
                        <span id="div"></span>
                    </div>
                </div>
                <div class="layui-form-item">
                    <label class="layui-form-label">医生姓名：</label>
                    <div class="layui-input-block">
                        <input type="text" name="d_name" class="layui-input" placeholder="请输入医生姓名">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">医生性别：</label>
                    <div class="layui-input-block">
                        <input type="radio" name="gender" value="男" title="男">
                        <input type="radio" name="gender" value="女" title="女">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">医生密码：</label>
                    <div class="layui-input-block">
                        <input type="text" name="d_pwd" class="layui-input" placeholder="请输入密码">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">医生职称：</label>
                    <div class="layui-input-block">
                        <select name="pro_title" class="layui-select">
                            <option value="">请选择职称</option>
                            <option value="助理医师">助理医师</option>
                            <option value="住院医师">住院医师</option>
                            <option value="主治医师">主治医师</option>
                            <option value="副主任医师">副主任医师</option>
                            <option value="主任医师">主任医师</option>
                        </select>
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">医生年龄：</label>
                    <div class="layui-input-block">
                        <input type="number" name="age" class="layui-input" placeholder="请输入年龄">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">身份证号：</label>
                    <div class="layui-input-block">
                        <input type="text" name="id_card" class="layui-input" placeholder="请输入身份证号">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">联系方式：</label>
                    <div class="layui-input-block">
                        <input type="number" name="phone" class="layui-input" placeholder="请输入联系方式">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">电子邮箱：</label>
                    <div class="layui-input-block">
                        <input type="text" name="email" class="layui-input" placeholder="请输入电子邮箱">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">个人照片：</label>
                    <div class="layui-input-block">
                        <input type="file" name="photofile" id="photofile" class="layui-input" autocomplete="off" multiple>
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">创建时间：</label>
                    <div class="layui-input-block">
                        <input type="text" id="AddTime" name="AddTime" class="layui-input">
                    </div>
                </div>

                <div class="layui-form-item" style="text-align: center">
                    <div class="layui-input-block">
                        <!-- 点击按钮时触发表单提交 -->
                        <button type="submit" class="layui-btn layui-btn-normal">提交</button>
                    </div>
                </div>
            </form>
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
</div>
</body>
</html>
