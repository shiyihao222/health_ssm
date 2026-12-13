package com.syh.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HelloSpring {

    /** JavaBean 对象类型 */
    private User user;

    /** 字符串类型 */
    private String name;

    /** List 集合类型 */
    private List<String> list;

    /** 数组类型 */
    private String[] array;

    /** Set 集合类型 */
    private Set<String> set;

    /** Map 集合类型 */
    private Map<String, Object> map;

    /** Properties 类型 */
    private Properties props;

    /** 空字符串类型（注意：属性本身不能是"空字符串类型"，只能是 String，值为空串） */
    private String emptyString;

    /** null 类型（同样，属性声明为 String，值为 null） */
    private String nullValue;
}
