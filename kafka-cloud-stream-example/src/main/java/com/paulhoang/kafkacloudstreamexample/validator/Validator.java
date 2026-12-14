package com.paulhoang.kafkacloudstreamexample.validator;

public interface Validator<T> {

  boolean isValid(T source);
}
