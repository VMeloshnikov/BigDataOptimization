package com.bigdataoptimization.config;

public class ShardContextHolder {
    private static final ThreadLocal<Integer> CURRENT_SHARD = ThreadLocal.withInitial(() -> 0);

    public static void setShard(int shardId) { CURRENT_SHARD.set(shardId); }
    public static int getShard() { return CURRENT_SHARD.get(); }
    public static void clear() { CURRENT_SHARD.remove(); }
}
