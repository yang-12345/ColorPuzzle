package me.yang.colorpuzzle.util;

import java.util.function.Consumer;

public interface DataResult<T> {
    boolean isSuccess();

    void ifPresent(Consumer<T> action);

    void ifAbsent(Consumer<String> action);

    default void orElse(Consumer<T> ifPresent, Consumer<String> orElse) {
        if (isSuccess())
            ifPresent(ifPresent);
        else
            ifAbsent(orElse);
    }

    default <U> DataResult<U> map(U result) {
        return new DataResult<>() {
            @Override
            public boolean isSuccess() {
                return DataResult.this.isSuccess();
            }

            @Override
            public void ifPresent(Consumer<U> action) {
                action.accept(result);
            }

            @Override
            public void ifAbsent(Consumer<String> action) {
                DataResult.this.ifAbsent(action);
            }
        };
    }

    static <T> DataResult<T> success(T result) {
        return new DataResult<>() {
            @Override
            public boolean isSuccess() {
                return true;
            }

            @Override
            public void ifPresent(Consumer<T> action) {
                action.accept(result);
            }

            @Override
            public void ifAbsent(Consumer<String> action) {
            }
        };
    }

    static <T> DataResult<T> fail(String err) {
        return new DataResult<>() {
            @Override
            public boolean isSuccess() {
                return false;
            }

            @Override
            public void ifPresent(Consumer<T> action) {
            }

            @Override
            public void ifAbsent(Consumer<String> action) {
                action.accept(err);
            }
        };
    }
}
