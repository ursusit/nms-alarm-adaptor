package org.bes.cmp.server.utils;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CollectionUtil {

    public static <T> List<List<T>> partition(Collection<T> collection, int size) {
        if (size <= 0) {
            throw new RuntimeException("集合长度不能小于等于0");
        }
        int count = (int) Math.ceil(collection.size() / (double) size);
        List<List<T>> collect = Stream.iterate(0, n -> n + 1).limit(count).map(i -> collection.parallelStream().skip((long) i * size).limit(size)
                .collect(Collectors.toList())).collect(Collectors.toList());
        return collect;
    }
}
