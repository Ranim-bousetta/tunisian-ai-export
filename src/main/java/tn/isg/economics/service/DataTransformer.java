package tn.isg.economics.service;

/** Functional interface for transformations. */
@FunctionalInterface
public interface DataTransformer<T, R> {
    R transform(T input);

    default DataTransformer<T, R> andThen(DataTransformer<R, R> after) {
        return t -> after.transform(transform(t));
    }
}
