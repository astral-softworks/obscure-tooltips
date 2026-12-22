package dev.obscuria.tooltips.client.registry;

import dev.obscuria.tooltips.ObscureTooltips;
import java.util.function.Supplier;

public interface BootstrapContext<T> {
    void register(String name, Supplier<T> supplier);

    static <T> BootstrapContext<T> create(ResourceRegistry<T> registry) {
        return (name, supplier) -> registry.register(ObscureTooltips.key(name), supplier.get());
    }
}
