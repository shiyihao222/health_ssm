package com.syh.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 身份证号解析工具
 * 根据 18 位身份证号解析：出生地（前 6 位行政区划代码）、出生日期（第 7-14 位）、
 * 性别（第 17 位奇偶）、年龄，并校验格式、出生日期与末位校验码。
 * 行政区划数据来自 classpath 下的 region.json（省/市/区县三级）。
 */
public final class IdCardUtil {

    // 省级（前 2 位）、市级（前 4 位）、区县级（前 6 位）行政区划代码 -> 名称
    private static final Map<String, String> PROVINCE = new HashMap<String, String>();
    private static final Map<String, String> CITY = new HashMap<String, String>();
    private static final Map<String, String> DISTRICT = new HashMap<String, String>();

    // 身份证校验码计算用的加权因子和校验码表（GB 11643-1999）
    private static final int[] WEIGHT = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
    private static final char[] CHECK_CODE = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};

    static {
        // 类加载时读取一次行政区划数据，避免每次解析都读文件
        InputStream in = IdCardUtil.class.getClassLoader().getResourceAsStream("region.json");
        if (in != null) {
            try {
                byte[] bytes = readAll(in);
                JSONObject root = JSON.parseObject(new String(bytes, StandardCharsets.UTF_8));
                if (root != null) {
                    fill(root.getJSONObject("province"), PROVINCE);
                    fill(root.getJSONObject("city"), CITY);
                    fill(root.getJSONObject("district"), DISTRICT);
                }
            } catch (Exception e) {
                System.out.println("[idcard] 加载行政区划数据失败：" + e.getMessage());
            }
        } else {
            System.out.println("[idcard] 未找到 region.json，出生地将无法解析");
        }
    }

    private IdCardUtil() {
    }

    /**
     * 解析身份证号。
     * 返回的 Map 中字段：
     * number（标准化后的号码）、valid（是否完全合法）、checksumValid（校验位是否正确）、
     * message（校验提示）、regionCode（前 6 位地区代码）、birthplace（出生地）、
     * birthDate（出生日期 yyyy-MM-dd，日期不合法时为空）、age（年龄，无法计算时为 -1）、
     * gender（性别：男/女，无法解析时为空）。
     */
    public static Map<String, Object> analyze(String idCard) {
        Map<String, Object> info = new LinkedHashMap<String, Object>();
        String id = idCard == null ? "" : idCard.trim().toUpperCase();

        info.put("number", id);
        info.put("valid", false);
        info.put("checksumValid", false);
        info.put("regionCode", "");
        info.put("birthplace", "");
        info.put("birthDate", "");
        info.put("age", -1);
        info.put("gender", "");

        if (id.isEmpty()) {
            info.put("message", "该用户未填写身份证号");
            return info;
        }
        if (!id.matches("^\\d{17}[\\dX]$")) {
            info.put("message", "身份证号格式不正确（应为 18 位：17 位数字 + 1 位数字或 X）");
            return info;
        }

        // 1.出生地：前 6 位行政区划代码
        String regionCode = id.substring(0, 6);
        info.put("regionCode", regionCode);
        info.put("birthplace", resolveBirthplace(regionCode));

        // 2.性别：第 17 位顺序码，奇数为男、偶数为女
        int seq = id.charAt(16) - '0';
        info.put("gender", seq % 2 == 1 ? "男" : "女");

        // 3.出生日期：第 7-14 位 yyyyMMdd，必须是真实存在的日期且不能晚于今天
        String birthText = "";
        Date birthDate = null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            sdf.setLenient(false);
            birthDate = sdf.parse(id.substring(6, 14));
            if (birthDate.after(new Date())) {
                birthDate = null;
            } else {
                birthText = new SimpleDateFormat("yyyy-MM-dd").format(birthDate);
            }
        } catch (ParseException e) {
            birthDate = null;
        }
        if (birthDate != null) {
            info.put("birthDate", birthText);
            info.put("age", calculateAge(birthDate));
        }

        // 4.校验码：前 17 位加权求和取模，与第 18 位比对
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum += (id.charAt(i) - '0') * WEIGHT[i];
        }
        boolean checksumValid = CHECK_CODE[sum % 11] == id.charAt(17);
        info.put("checksumValid", checksumValid);

        // 5.综合结论：出生日期合法且校验位正确才算完全合法；
        //    校验位不对时仍展示已解析出的出生地/出生日期，并提示仅供参考
        if (birthDate == null) {
            info.put("message", "身份证号中的出生日期不合法");
        } else if (!checksumValid) {
            info.put("message", "身份证号校验位不正确（出生地、出生日期按号码解析，仅供参考）");
        } else {
            info.put("valid", true);
            info.put("message", "身份证号校验通过");
        }
        return info;
    }

    // 根据前 6 位地区代码拼出“省+市+区县”，市辖区/县/省直辖等占位名称跳过
    private static String resolveBirthplace(String code) {
        if (code == null || code.length() < 6 || !code.matches("^\\d{6}$")) {
            return "";
        }
        String province = PROVINCE.get(code.substring(0, 2));
        String city = CITY.get(code.substring(0, 4));
        String district = DISTRICT.get(code);

        StringBuilder sb = new StringBuilder();
        if (province != null) {
            sb.append(province);
        }
        if (city != null && !isPlaceholder(city) && !city.equals(province)
                && !(province != null && province.endsWith(city))) {
            sb.append(city);
        }
        if (district != null && !isPlaceholder(district) && !district.equals(city)) {
            sb.append(district);
        }
        if (sb.length() == 0) {
            return "未知（地区代码 " + code + "）";
        }
        return sb.toString();
    }

    // 判断市级名称是否为“市辖区”“县”“省直辖县级行政区划”这类占位名称
    private static boolean isPlaceholder(String name) {
        return "市辖区".equals(name) || "县".equals(name) || name.indexOf("直辖") >= 0;
    }

    // 根据出生日期计算周岁
    private static int calculateAge(Date birthDate) {
        Calendar today = Calendar.getInstance();
        Calendar birth = Calendar.getInstance();
        birth.setTime(birthDate);
        int age = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR);
        int todayMonth = today.get(Calendar.MONTH);
        int birthMonth = birth.get(Calendar.MONTH);
        if (todayMonth < birthMonth
                || (todayMonth == birthMonth && today.get(Calendar.DAY_OF_MONTH) < birth.get(Calendar.DAY_OF_MONTH))) {
            age--;
        }
        return age;
    }

    private static void fill(JSONObject obj, Map<String, String> target) {
        if (obj == null) {
            return;
        }
        Set<String> keys = obj.keySet();
        for (String key : keys) {
            target.put(key, obj.getString(key));
        }
    }

    private static byte[] readAll(InputStream in) throws Exception {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int length;
            while ((length = in.read(buffer)) != -1) {
                out.write(buffer, 0, length);
            }
            return out.toByteArray();
        } finally {
            in.close();
        }
    }
}
