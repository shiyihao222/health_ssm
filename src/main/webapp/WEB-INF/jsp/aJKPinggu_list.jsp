<%@ page contentType="text/html;charset=UTF-8" language="java"%>

<html>
<head>
    <title>健康评估</title>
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
    <div class="layui-row">
        <form class="layui-form layui-col-md12 x-so" >
            <input class="layui-input" type="text" placeholder="请输入用户编号" name="uid" value="">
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
            <th>用户编号</th>
            <th>医生编号</th>
            <th>健康状态</th>
            <th>诊断报告</th>
            <th>分析</th>
            <th>记录时间</th>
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
            <form class="layui-form" id="addPatientForm" method="post">
                <div class="layui-form-item">
                    <label class="layui-form-label">用户编号：</label>
                    <div class="layui-input-block">
                        <input type="text" id="uid" name="user.uid" class="layui-input" placeholder="请输入用户编号">
                        <span id="div"></span>
                    </div>
                </div>
                <div class="layui-form-item">
                    <label class="layui-form-label">医生编号：</label>
                    <div class="layui-input-block">
                        <input type="text" id="did" name="doctor.d_id" class="layui-input" placeholder="请输入医生编号">
                        <span id="div2"></span>
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">健康状态：</label>
                    <div class="layui-input-block">
                        <select name="physical_state" class="layui-select">
                            <option value="">请选择健康状态</option>
                            <option value="稳定">稳定</option>
                            <option value="恢复中">恢复中</option>
                            <option value="危急">危急</option>
                        </select>
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">诊断报告：</label>
                    <div class="layui-input-block">
                        <input type="text" name="diagnostic_report" class="layui-input" placeholder="请输入诊断报告">
                    </div>
                </div>

                <div class="layui-form-item">
                    <label class="layui-form-label">分析：</label>
                    <div class="layui-input-block">
                        <textarea name="analyse" class="layui-textarea" placeholder="请输入分析..."></textarea>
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
