package com.paulhoang.kafkacloudstreamexample.validator;


import com.paulhoang.kafkacloudstreamexample.dto.ExampleSourceDto;
import org.springframework.stereotype.Component;

@Component
public class ExampleValidator implements Validator<ExampleSourceDto> {

  @Override
  public boolean isValid(ExampleSourceDto source) {
    return Integer.parseInt(source.getSourceId()) % 2 == 0;
  }
}
