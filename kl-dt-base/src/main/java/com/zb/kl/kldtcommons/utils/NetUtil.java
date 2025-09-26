package com.zb.kl.kldtcommons.utils;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

public class NetUtil {

    /**
     * 取得本机一个非回环地址IPv4 IP
     *
     * @param preferIpv4
     * @param preferIpv6
     * @return
     */
  public static String getFirstNonLoopbackAddress(boolean preferIpv4, boolean preferIpv6) {
    try {
      // 获得本机的所有网络接口
      Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();

      while (networkInterfaces.hasMoreElements()) {
        NetworkInterface nif = networkInterfaces.nextElement();
        if (isDockerInterface(nif.getDisplayName())) {

          continue;
        }

        //过滤掉未启用的网卡
        if (!nif.isUp()) {

          continue;
        }
        // 获得与该网络接口绑定的 IP 地址，一般只有一个
        Enumeration<InetAddress> addresses = nif.getInetAddresses();
        while (addresses.hasMoreElements()) {
          InetAddress addr = addresses.nextElement();
          //去除回环地址
          if (!addr.isLoopbackAddress()) {
            // Ipv4
            if (addr instanceof Inet4Address) {
              if (preferIpv6) {
                continue;
              }
              return addr.getHostAddress();
            }

            // Ipv6
            /*if (addr instanceof Inet6Address) {
              if (preferIpv4) {
              continue;
              }
              return addr.getHostAddress();
              }*/
          }
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return null;
  }

    /**
     * 判断网络接口是否为Docker相关的虚拟网卡
     * @param interfaceName 网络接口名称
     * @return
     * 如果是Docker虚拟网卡则返回true，否则返回false
     * */
    private static boolean isDockerInterface(String interfaceName) {
      // Docker相关接口的特征命名
      return interfaceName.startsWith("docker0") ||  //默认docker网桥
        interfaceName.startsWith("br-") ||       //docker自定义网桥
        interfaceName.startsWith("veth"); // docker容器虚拟网卡
    }

    public static void main(String[] args) {
        System.out.println(getFirstNonLoopbackAddress(true, false));
    }

}
