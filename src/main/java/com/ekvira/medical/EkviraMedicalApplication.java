package com.ekvira.medical;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

@SpringBootApplication
@EnableScheduling
public class EkviraMedicalApplication {

    public static void main(String[] args) {
        SpringApplication.run(EkviraMedicalApplication.class, args);
        String lanIp = detectLanIp();
        System.out.println("==================================================================");
        System.out.println("  NEW EKVIRA MEDICAL AND GENERAL STORES - STARTED SUCCESSFULLY!  ");
        System.out.println("  Desktop URL:                http://localhost:8080                ");
        if (lanIp != null) {
            System.out.println("  Mobile / Tablet (HTTP):     http://" + lanIp + ":8080");
            System.out.println("  Mobile Live Camera (HTTPS): https://" + lanIp + ":8443");
        }
        System.out.println("  Admin Login:     admin / admin123                              ");
        System.out.println("  Employee Login:  yogesh / yogesh123                            ");
        System.out.println("==================================================================");
    }

    private static String detectLanIp() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && addr.isSiteLocalAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {}
        return null;
    }
}
