package com.microservices.food.util;

import java.util.List;
import java.util.stream.Collectors;

public class GenericMapper {
    
    // Maps a single request object to an entity
    public static <S, T> T map(S source, java.util.function.Function<S, T> mappingFunction) {
        if (source == null) {
            return null;
        }
        return mappingFunction.apply(source);
    }

    // Maps a list of request objects to a list of entities
    public static <S, T> List<T> mapList(List<S> sourceList, java.util.function.Function<S, T> mappingFunction) {
        if (sourceList == null) {
            return null;
        }
        return sourceList.stream()
                .map(mappingFunction)
                .collect(Collectors.toList());
    }
}
