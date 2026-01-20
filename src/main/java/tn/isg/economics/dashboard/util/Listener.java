package tn.isg.economics.dashboard.util;

/** Observer listener. */
@FunctionalInterface
public interface Listener<T> { void onEvent(T event); }
