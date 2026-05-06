package com.packaging.twin.utils;

import java.net.InetAddress;
import javax.servlet.http.HttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
/**
 * 网络工具类，提供获取客户端IP地址的方法
 */
public class NetUtils {

    /**
     * 获取客户端 IP 地址
     * 该方法会依次尝试从以下HTTP头中获取IP地址：

     * 1. x-forwarded-for
     * 2. Proxy-Client-IP
     * 3. WL-Proxy-Client-IP
     * 4. RemoteAddr
     * 如果以上方法都无法获取到有效IP，则返回127.0.0.1
     *
     * @param request HttpServletRequest对象，包含客户端请求信息
     * @return 返回客户端IP地址字符串
     */
    public static String getIpAddress(HttpServletRequest request) {
        // 首先尝试从x-forwarded-for头获取IP
        String ip = request.getHeader("x-forwarded-for");
        // 如果获取到的IP为空、空字符串或"unknown"，则尝试从其他头获取
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            // 尝试从Proxy-Client-IP头获取IP
            ip = request.getHeader("Proxy-Client-IP");
        }
        // 如果仍然无法获取有效IP，尝试从WL-Proxy-Client-IP头获取
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            // 尝试从WL-Proxy-Client-IP头获取IP
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        // 如果仍然无法获取有效IP，则使用request.getRemoteAddr()获取IP
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
            // 如果获取到的IP是127.0.0.1，则尝试获取本地IP
            if (ip.equals("127.0.0.1")) {
                // 根据网卡取本机配置的 IP
                InetAddress inet = null;
                try {
                    // 获取本地主机IP地址
                    inet = InetAddress.getLocalHost();
                } catch (Exception e) {
                    // 捕获并打印异常
                    e.printStackTrace();
                }
                // 如果成功获取到本地IP，则使用本地IP
                if (inet != null) {
                    ip = inet.getHostAddress();
                }
            }
        }
        // 多个代理的情况，第一个IP为客户端真实IP,多个IP按照','分割
        if (ip != null && ip.length() > 15) {
            if (ip.indexOf(",") > 0) {
                ip = ip.substring(0, ip.indexOf(","));
            }
        }
        if (ip == null) {
            return "127.0.0.1";
        }
        return ip;
    }

}
