package com.paulhoang.kafkacloudstreamexample.function;

import com.paulhoang.kafkacloudstreamexample.converter.ExampleConverter;
import com.paulhoang.kafkacloudstreamexample.dto.ExampleDestinationDto;
import com.paulhoang.kafkacloudstreamexample.dto.ExampleSourceDto;
import com.paulhoang.kafkacloudstreamexample.validator.ExampleValidator;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component("exampleFunction")
public class ExampleFunction implements Function<ExampleSourceDto, ExampleDestinationDto> {

  @Autowired
  private ExampleConverter placeToSimpleStoreConverter;
  @Autowired
  private ExampleValidator exampleValidator;

  @Override
  public ExampleDestinationDto apply(ExampleSourceDto input) {
    log.info("GOT INPUT:   " + input.toString());
    if (!exampleValidator.isValid(input)) {
      log.warn("Input did not pass validation, returning null");
      return null;
    }
    return placeToSimpleStoreConverter.convert(input);
  }
}
