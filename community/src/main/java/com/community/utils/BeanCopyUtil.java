package com.community.utils;

import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Bean拷贝工具类
 */
public class BeanCopyUtil {

    /**
     * 单个对象拷贝
     */
    public static <S, T> T copy(S source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        T target;
        try {
            target = targetClass.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(source, target);
        } catch (Exception e) {
            throw new RuntimeException("对象拷贝失败", e);
        }
        return target;
    }

    /**
     * 列表对象拷贝
     */
    public static <S, T> List<T> copyList(List<S> sourceList, Class<T> targetClass) {
        if (sourceList == null || sourceList.isEmpty()) {
            return new ArrayList<>();
        }
        List<T> targetList = new ArrayList<>();
        for (S source : sourceList) {
            T target = copy(source, targetClass);
            targetList.add(target);
        }
        return targetList;
    }

    /**
     * 列表对象拷贝（支持自定义转换）
     */
    public static <S, T> List<T> copyList(List<S> sourceList, Supplier<T> target) {
        if (sourceList == null || sourceList.isEmpty()) {
            return new ArrayList<>();
        }
        List<T> targetList = new ArrayList<>();
        for (S source : sourceList) {
            T t = target.get();
            BeanUtils.copyProperties(source, t);
            targetList.add(t);
        }
        return targetList;
    }
}

