package com.syh.service;

import com.github.pagehelper.PageInfo;
import com.syh.pojo.JkXinxi;

import java.util.List;
import java.util.Map;

/**
 * 健康信息业务接口
 */
public interface JkXinxiService {

    // 录入健康信息（增）
    boolean addJkXinxi(Map<String, Object> map);

    // 删除健康信息
    boolean delJkXinxi(Integer id);

    // 根据id查询健康信息（带所属用户）
    JkXinxi getJkXinxiById(Integer id);

    // 修改健康信息
    boolean updateJkXinxi(JkXinxi jkXinxi);

    // 查询全部健康信息（带所属用户）
    List<JkXinxi> getAllJkXinxi();

    // 分页查询（不带条件）
    PageInfo<JkXinxi> getJKXinXiPage(int pageNum, int pageSize);

    // 分页条件查询：name 为用户姓名，传 null 或空串表示查询全部
    PageInfo<JkXinxi> getJKXinXiPage(int pageNum, int pageSize, String name);

    // 按查询条件查询全部健康信息（导出用，不分页）：name 为空表示查询全部
    List<JkXinxi> getJkXinxiByName(String name);

    // 根据用户id查询该用户的全部健康信息（最近的在最前面）
    List<JkXinxi> getJkXinxiByUid(Integer uid);
}
