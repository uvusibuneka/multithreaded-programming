package kachanov_daniil;

public interface Set<T> {
    boolean add(T value);
    boolean remove(T value);
    boolean contains(T value);
    boolean isEmpty();
}
