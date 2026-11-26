package com.xxx.ipregionplaceholder;

import org.lionsoul.ip2region.xdb.Searcher;
import org.lionsoul.ip2region.xdb.Version;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;

public class Ip2RegionUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(Ip2RegionUtil.class);
    private static Searcher v4Searcher;
    private static Searcher v6Searcher;

    public static void init() throws IOException {
        Searcher ipv4 = loadSearcher("/ip2region_v4.xdb", Version.IPv4);
        try {
            Searcher ipv6 = loadSearcher("/ip2region_v6.xdb", Version.IPv6);
            v4Searcher = ipv4;
            v6Searcher = ipv6;
        } catch (IOException | RuntimeException e) {
            ipv4.close();
            throw e;
        }

        LOGGER.info("ip2region 数据库加载成功");
    }

    private static Searcher loadSearcher(String resourcePath, Version version) throws IOException {
        try (InputStream stream = Ip2RegionUtil.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IOException("找不到资源文件: " + resourcePath);
            }
            return Searcher.newWithBuffer(version, Searcher.loadContentFromInputStream(stream));
        }
    }

    public static String search(String ip) {
        if (ip == null || ip.isEmpty()) {
            return "未知";
        }

        try {
            Searcher searcher = ip.contains(":") ? v6Searcher : v4Searcher;
            String region = searcher.search(ip);

            String[] parts = region.split("\\|");
            String province = parts.length > 2 ? parts[2] : "";
            String city = parts.length > 3 ? parts[3] : "";

            if ("0".equals(province)) province = "";
            if ("0".equals(city)) city = "";

            if (province.isEmpty() && city.isEmpty()) {
                return "未知";
            } else if (province.equals(city)) {
                if ("北京".equals(province) || "天津".equals(province)
                        || "上海".equals(province) || "重庆".equals(province)) {
                    return province + " " + province + "市";
                }
                return province;
            } else {
                return province + " " + city;
            }
        } catch (Exception e) {
            LOGGER.warn("IP 归属地查询失败", e);
            return "未知";
        }
    }
}