package com.ruoyi.kb.system.storage;

/** File storage path prefixes. */
public final class KbStorageConstants {
    public static final String COS_PREFIX = "cos:";

    private KbStorageConstants() {
    }

    public static boolean isCosPath(String fileUrl) {
        return fileUrl != null && fileUrl.startsWith(COS_PREFIX);
    }

    public static String cosObjectKey(String fileUrl) {
        return fileUrl.substring(COS_PREFIX.length());
    }
}
