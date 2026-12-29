package com.syh.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.syh.dao.JkXinxiMapper;
import com.syh.pojo.JkXinxi;
import com.syh.service.JkXinxiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 健康信息业务接口的实现类
 */
// @Service:在 Spring 容器中创建业务层对象，对象名为 jkXinxiService
@Service("jkXinxiService")
public class JkXinxiServiceImpl implements JkXinxiService {

    // 声明功能接口的对象，由 Spring 自动装配
    @Autowired
    private JkXinxiMapper jkXinxiMapper;

    @Override
    public boolean addJkXinxi(Map<String, Object> map) {
        // 业务判断：录入健康信息必须包含用户id和各项体检数据，且都不能为空
        if (map == null
                || isBlank(map.get("uid"))
                || isBlank(map.get("height"))
                || isBlank(map.get("weight"))
                || isBlank(map.get("blood_pressure"))
                || isBlank(map.get("heart_rate"))) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算录入成功
        return jkXinxiMapper.addJKXinXi(map) > 0;
    }

    @Override
    public boolean delJkXinxi(Integer id) {
        // 业务判断：id 必须是正整数
        if (id == null || id <= 0) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算删除成功
        return jkXinxiMapper.delJKXinXi(id) > 0;
    }

    @Override
    public JkXinxi getJkXinxiById(Integer id) {
        // 业务判断：id 不合法时直接返回 null
        if (id == null || id <= 0) {
            return null;
        }
        return jkXinxiMapper.getJkXinXiById(id);
    }

    @Override
    public boolean updateJkXinxi(JkXinxi jkXinxi) {
        // 业务判断：必须能确定记录id，且必须指定所属用户（SQL 中使用 #{user.uid}）
        if (jkXinxi == null || jkXinxi.getId() == null || jkXinxi.getId() <= 0
                || jkXinxi.getUser() == null || jkXinxi.getUser().getUid() == null) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算修改成功
        return jkXinxiMapper.updateJkXinXi(jkXinxi) > 0;
    }

    @Override
    public List<JkXinxi> getAllJkXinxi() {
        return jkXinxiMapper.getAllJKXinXi(null);
    }

    @Override
    public PageInfo<JkXinxi> getJKXinXiPage(int pageNum, int pageSize) {
        return getJKXinXiPage(pageNum, pageSize, null);
    }

    @Override
    public PageInfo<JkXinxi> getJKXinXiPage(int pageNum, int pageSize, String name) {
        // 页码、每页条数做兜底处理，避免非法参数
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1) {
            pageSize = 5;
        }
        // 分页插件：先设置分页参数，再执行查询（查询语句中会拼接姓名条件）
        PageHelper.startPage(pageNum, pageSize);
        String condition = (name == null || name.trim().isEmpty()) ? null : name.trim();
        List<JkXinxi> list = jkXinxiMapper.getAllJKXinXi(condition);
        return new PageInfo<>(list);
    }

    @Override
    public List<JkXinxi> getJkXinxiByName(String name) {
        // 导出不分页，直接查询符合条件的全部记录；空条件表示查询全部
        String condition = (name == null || name.trim().isEmpty()) ? null : name.trim();
        return jkXinxiMapper.getAllJKXinXi(condition);
    }

    @Override
    public List<JkXinxi> getJkXinxiByUid(Integer uid) {
        // 业务判断：uid 不合法时返回空集合，避免无意义的查询
        if (uid == null || uid <= 0) {
            return java.util.Collections.emptyList();
        }
        return jkXinxiMapper.getJkXinXiByUid(uid);
    }

    // 判断表单值是否为空（null、空字符串或只有空白字符）
    private boolean isBlank(Object value) {
        return value == null || String.valueOf(value).trim().isEmpty();
    }
}
