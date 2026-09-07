package org.hp.target_dummy_dependency_fix.compat.misc;

import java.util.Objects;
import java.util.function.Supplier;

public final class RegSupplier<T> implements Supplier<T> {
    private final Supplier<T> delegate;

    public RegSupplier(Supplier<T> delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    @Override
    public T get() {
        return delegate.get();
    }
}
