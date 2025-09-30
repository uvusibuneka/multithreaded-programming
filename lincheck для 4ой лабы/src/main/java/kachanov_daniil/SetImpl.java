package kachanov_daniil;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicMarkableReference;

public class SetImpl<T extends Comparable<T>> implements Set<T> {

  private final Node<T> head;
  private final AtomicInteger size = new AtomicInteger(0);

  public SetImpl() {
    head = new Node<>(null, new Node<T>(null, null));
  }

  @Override
  public boolean add(final T value) {
    while (true) {
      final Window<T> w = findWindow(value);
      final Node<T> pred = w.pred;
      final Node<T> cur  = w.cur;
      if (cur.value != null && cur.value.compareTo(value) == 0) {
        return false;
      }
      final Node<T> node = new Node<>(value, cur);
      if (pred.nextRef.compareAndSet(cur, node, false, false)) {
        size.incrementAndGet(); 
        return true;
      }
    }
  }

  @Override
  public boolean remove(final T value) {
    while (true) {
      final Window<T> w = findWindow(value);
      final Node<T> pred = w.pred;
      final Node<T> cur  = w.cur;
      if (cur.value == null || cur.value.compareTo(value) != 0) {
        return false;
      }
      final Node<T> succ = cur.nextRef.getReference();
      if (!cur.nextRef.compareAndSet(succ, succ, false, true)) {
        continue;
      }
      pred.nextRef.compareAndSet(cur, succ, false, false);
      size.decrementAndGet(); 
      return true;
    }
  }

  @Override
  public boolean contains(final T value) {
    Node<T> cur = head.nextRef.getReference();
    while (cur != null && cur.value != null && cur.value.compareTo(value) < 0) {
      cur = cur.nextRef.getReference();
    }
    return cur != null
        && cur.value != null
        && cur.value.compareTo(value) == 0
        && !cur.nextRef.isMarked();
  }

  @Override
  public boolean isEmpty() {
      return head.nextRef.getReference() == tail ;
  }


  private Window<T> findWindow(final T value) {
    retry:
    while (true) {
      Node<T> pred = head;
      Node<T> cur  = pred.nextRef.getReference();
      while (true) {
        final Node<T> succ = cur.nextRef.getReference();
        if (cur.nextRef.isMarked()) {
          if (!pred.nextRef.compareAndSet(cur, succ, false, false)) {
            continue retry;
          }
          cur = succ;
        } else {
          if (cur.value == null || cur.value.compareTo(value) >= 0) {
            return new Window<>(pred, cur);
          }
          pred = cur;
          cur = succ;
        }
      }
    }
  }

  private static class Node<T extends Comparable<T>> {
    final AtomicMarkableReference<Node<T>> nextRef;
    final T value;

    Node(final T value, final Node<T> next) {
      this.nextRef = new AtomicMarkableReference<>(next, false);
      this.value = value;
    }
  }

  private static class Window<T extends Comparable<T>> {
    final Node<T> pred;
    final Node<T> cur;

    Window(final Node<T> pred, final Node<T> cur) {
      this.pred = pred;
      this.cur = cur;
    }
  }
}
