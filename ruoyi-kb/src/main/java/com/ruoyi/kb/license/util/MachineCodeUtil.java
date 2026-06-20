package com.ruoyi.kb.license.util;

import java.io.File;
import java.io.IOException;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.UUID;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.utils.StringUtils;

public final class MachineCodeUtil {
    private static final String SALT_FILE = "/kb/machine.salt";
    private static volatile String cachedCode;

    private MachineCodeUtil() {
    }

    public static String getMachineCode() {
        if (cachedCode != null) {
            return cachedCode;
        }
        synchronized (MachineCodeUtil.class) {
            if (cachedCode != null) {
                return cachedCode;
            }
            cachedCode = generate();
            return cachedCode;
        }
    }

    private static String generate() {
        List<String> parts = new ArrayList<>();
        parts.add(StringUtils.defaultString(System.getProperty("os.name")));
        parts.add(StringUtils.defaultString(System.getProperty("os.arch")));
        parts.add(StringUtils.defaultString(resolveHostName()));
        parts.add(StringUtils.defaultString(resolveMacAddress()));
        parts.add(StringUtils.defaultString(resolveDiskHint()));
        parts.add(loadOrCreateSalt());
        String raw = String.join("|", parts);
        return sha256(raw).toUpperCase();
    }

    private static String resolveHostName() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown-host";
        }
    }

    private static String resolveMacAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            List<String> macs = new ArrayList<>();
            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                byte[] mac = ni.getHardwareAddress();
                if (mac == null || mac.length == 0 || ni.isLoopback() || ni.isVirtual()) {
                    continue;
                }
                StringBuilder sb = new StringBuilder();
                for (byte b : mac) {
                    sb.append(String.format("%02X", b));
                }
                macs.add(sb.toString());
            }
            if (!macs.isEmpty()) {
                Collections.sort(macs);
                return macs.get(0);
            }
        } catch (Exception ignored) {
        }
        return "no-mac";
    }

    private static String resolveDiskHint() {
        File root = new File("/");
        if (root.exists()) {
            return "total-" + root.getTotalSpace();
        }
        File profile = new File(RuoYiConfig.getProfile());
        return profile.exists() ? "profile-" + profile.getAbsolutePath().hashCode() : "disk-unknown";
    }

    private static String loadOrCreateSalt() {
        File file = new File(RuoYiConfig.getProfile() + SALT_FILE);
        try {
            if (file.exists()) {
                return Files.readString(file.toPath(), StandardCharsets.UTF_8).trim();
            }
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            String salt = UUID.randomUUID().toString().replace("-", "");
            Files.writeString(file.toPath(), salt, StandardCharsets.UTF_8);
            return salt;
        } catch (IOException e) {
            return "fallback-salt";
        }
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(input.hashCode());
        }
    }
}
