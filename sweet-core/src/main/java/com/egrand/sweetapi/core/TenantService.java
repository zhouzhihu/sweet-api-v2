package com.egrand.sweetapi.core;

public interface TenantService {
    /**
     * 获取租户标识
     * @return
     */
    default String getTenant() {
        return "";
    }

    /**
     * 清除租户标识
     */
    default void clear() {

    }
}
