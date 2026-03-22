package com.jh.commons.gpi;

@FunctionalInterface
public interface ExCallable<R> {
   R call() throws Exception;
}
