package functional;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract class Try<T> {

    public abstract boolean isSuccess();
    public abstract boolean isFailure();
    public abstract T get();
    public abstract Throwable getException();

    public static <T> Try<T> of(SupplierWithException<T> supplier) {
        try {
            return new Success<>(supplier.get());
        } catch (Throwable t) {
            return new Failure<>(t);
        }
    }

    public static Try<Void> run(RunnableWithException runnable) {
        try {
            runnable.run();
            return new Success<>(null);
        } catch (Throwable t) {
            return new Failure<>(t);
        }
    }

    public <U> Try<U> map(Function<? super T, ? extends U> mapper) {
        if (isSuccess()) {
            return Try.of(() -> mapper.apply(get()));
        } else {
            return new Failure<>(getException());
        }
    }

    public <U> Try<U> flatMap(Function<? super T, Try<U>> mapper) {
        if (isSuccess()) {
            try {
                return mapper.apply(get());
            } catch (Throwable t) {
                return new Failure<>(t);
            }
        } else {
            return new Failure<>(getException());
        }
    }
    
    public Try<T> onSuccess(Consumer<? super T> consumer) {
        if (isSuccess()) {
            consumer.accept(get());
        }
        return this;
    }

    public Try<T> onFailure(Consumer<? super Throwable> consumer) {
        if (isFailure()) {
            consumer.accept(getException());
        }
        return this;
    }
    
    public Optional<T> toOptional() {
        if (isSuccess()) return Optional.ofNullable(get());
        else return Optional.empty();
    }

    // Functional Interfaces for checked exceptions
    @FunctionalInterface
    public interface SupplierWithException<T> {
        T get() throws Exception;
    }

    @FunctionalInterface
    public interface RunnableWithException {
        void run() throws Exception;
    }

    // Success Implementation
    private static class Success<T> extends Try<T> {
        private final T value;

        public Success(T value) {
            this.value = value;
        }

        @Override public boolean isSuccess() { return true; }
        @Override public boolean isFailure() { return false; }
        @Override public T get() { return value; }
        @Override public Throwable getException() { throw new IllegalStateException("Success has no exception"); }
    }

    // Failure Implementation
    private static class Failure<T> extends Try<T> {
        private final Throwable exception;

        public Failure(Throwable exception) {
            this.exception = exception;
        }

        @Override public boolean isSuccess() { return false; }
        @Override public boolean isFailure() { return true; }
        @Override public T get() { throw new RuntimeException(exception); }
        @Override public Throwable getException() { return exception; }
    }
}
