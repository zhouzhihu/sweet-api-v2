package com.egrand.sweetapi.plugin.redis.module;

import cn.hutool.core.util.StrUtil;
import com.egrand.sweetapi.core.ModuleService;
import com.egrand.sweetapi.core.TenantService;
import com.egrand.sweetapi.starter.redis.core.toolkit.DynamicRedisContextHolder;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class RedisModule implements ModuleService {

    protected RedisTemplate redisTemplate;

    private TenantService tenantService;

    public RedisModule(RedisTemplate redisTemplate, TenantService tenantService) {
        this.redisTemplate = redisTemplate;
        this.tenantService = tenantService;
    }

    public RedisModule(){}

    public BoundRedisModule rs(String rsKey) {
        return new BoundRedisModule(this.redisTemplate, rsKey);
    }

    public Boolean set(Object key, Object value) {
        return this.execute(() -> {
            redisTemplate.opsForValue().set(key, value);
            return true;
        });
    }

    public Boolean set(Object key, Object value, long timeout, TimeUnit unit) {
        return this.execute(() -> {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
            return true;
        });
    }

    public Object get(Object key) {
        return this.execute(() -> redisTemplate.opsForValue().get(key));
    }

    public Boolean deleteCache(String key) {
        return this.execute(() -> redisTemplate.delete(key));
    }

    public Long deleteCacheByRegion(String region) {
        return this.execute(() -> {
            Set<String> keys = redisTemplate.keys(region + ":*");
            if (keys != null && !keys.isEmpty()) {
                return redisTemplate.delete(new ArrayList<>(keys));
            }
            return 0L;
        });
    }

    /**
     * 向集合添加元素
     * @param key 集合键
     * @param values 元素值
     * @return 成功添加的元素数量
     */
    public Long sAdd(String key, Object... values) {
        return this.execute(() -> {
            Long count = redisTemplate.opsForSet().add(key, values);
            return count != null ? count : 0L;
        });
    }

    /**
     * 向集合添加元素并设置过期时间
     * @param key 集合键
     * @param timeout 过期时间
     * @param unit 时间单位
     * @param values 元素值
     * @return 成功添加的元素数量
     */
    public Long sAddExpire(String key, long timeout, TimeUnit unit, Object... values) {
        return this.execute(() -> {
            Long count = redisTemplate.opsForSet().add(key, values);
            if (count != null) {
                redisTemplate.expire(key, timeout, unit);
            }
            return count != null ? count : 0L;
        });
    }

    /**
     * 获取集合所有元素
     * @param key 集合键
     * @return 集合所有元素
     */
    public Set<Object> sMembers(String key) {
        return this.execute(() -> redisTemplate.opsForSet().members(key));
    }

    /**
     * 判断集合是否包含元素
     * @param key 集合键
     * @param value 元素值
     * @return 是否包含 true：存在；false：不存在
     */
    public Boolean sIsMember(String key, Object value) {
        return this.execute(() -> redisTemplate.opsForSet().isMember(key, value));
    }

    /**
     * 移除集合元素
     * @param key 集合键
     * @param values 元素值
     * @return 成功移除的元素数量
     */
    public Long sRem(String key, Object... values) {
        return this.execute(() -> {
            Long count = redisTemplate.opsForSet().remove(key, values);
            return count != null ? count : 0L;
        });
    }

    /**
     * 获取集合元素数量
     * @param key 集合键
     * @return 元素数量
     */
    public Long sSize(String key) {
        return this.execute(() -> {
            Long size = redisTemplate.opsForSet().size(key);
            return size != null ? size : 0L;
        });
    }

    /**
     * 清空集合
     * @param key 集合键
     * @return 是否清空成功
     */
    public Boolean sClear(String key) {
        return this.execute(() -> {
            // 获取所有元素
            Set<Object> members = redisTemplate.opsForSet().members(key);
            if (members != null && !members.isEmpty()) {
                // 批量删除所有元素
                redisTemplate.opsForSet().remove(key, members.toArray());
            }
            return true;
        });
    }

    /**
     * 批量添加元素（适合大量数据）
     * @param key 集合键
     * @param values 元素值
     * @return 成功添加的元素数量
     */
    public Long sBatchAdd(String key, List<Object> values) {
        return this.execute(() -> {
            Long count = redisTemplate.opsForSet().add(key, values.toArray());
            return count != null ? count : 0L;
        });
    }

    /**
     * 批量移除元素（适合大量数据）
     * @param key 集合键
     * @param values 元素值
     * @return 成功移除的元素数量
     */
    public Long sBatchRem(String key, List<Object> values) {
        return this.execute(() -> {
            if (values == null || values.isEmpty()) {
                return 0L; // 如果没有值，直接返回0
            }
            Long count = redisTemplate.opsForSet().remove(key, values.toArray());
            return count != null ? count : 0L;
        });
    }

    public <T> T execute(Supplier<T> supplier) {
        try {
            String tenant = this.tenantService.getTenant();
            if (StrUtil.isNotEmpty(tenant)) {
                DynamicRedisContextHolder.push(tenant);
            }
            return supplier.get();
        } finally {
            DynamicRedisContextHolder.poll();
        }
    }

    @Override
    public String getType() {
        return "redis";
    }
}
