package com.guessquest.util;

import java.net.*;
import java.util.Collections;
import java.util.Enumeration;

/**
 * Network utility to detect the machine's active local LAN IPv4 address.
 * Allows host players to display the exact IP that peer devices on the same Wi-Fi/LAN can reach.
 */
public final class NetUtil {

    private NetUtil() {
        // Utility class
    }

    /**
     * Finds the most likely active site-local LAN IPv4 address (e.g. 192.168.x.x, 10.x.x.x).
     * Filters out loopback, down interfaces, and common virtual adapters if physical is available.
     */
    public static String getLocalIPv4() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces == null) {
                return "127.0.0.1";
            }

            String fallbackSiteLocal = null;

            for (NetworkInterface nif : Collections.list(interfaces)) {
                // Must be up and not loopback
                if (!nif.isUp() || nif.isLoopback() || nif.isVirtual()) {
                    continue;
                }

                String displayName = nif.getDisplayName().toLowerCase();
                String name = nif.getName().toLowerCase();

                // Skip known hypervisor / virtual interfaces if possible
                boolean isVirtualAdapter = displayName.contains("virtual") ||
                        displayName.contains("vmware") ||
                        displayName.contains("vbox") ||
                        displayName.contains("wsl") ||
                        name.contains("veth");

                for (InterfaceAddress addr : nif.getInterfaceAddresses()) {
                    InetAddress inet = addr.getAddress();
                    if (inet instanceof Inet4Address && !inet.isLoopbackAddress()) {
                        if (inet.isSiteLocalAddress()) {
                            if (!isVirtualAdapter) {
                                return inet.getHostAddress(); // Preferred physical LAN IP
                            } else if (fallbackSiteLocal == null) {
                                fallbackSiteLocal = inet.getHostAddress();
                            }
                        }
                    }
                }
            }

            if (fallbackSiteLocal != null) {
                return fallbackSiteLocal;
            }

            InetAddress localHost = InetAddress.getLocalHost();
            if (localHost instanceof Inet4Address && !localHost.isLoopbackAddress()) {
                return localHost.getHostAddress();
            }
        } catch (Exception e) {
            System.err.println("[NetUtil] Could not resolve preferred LAN IPv4: " + e.getMessage());
        }

        return "127.0.0.1";
    }
}
