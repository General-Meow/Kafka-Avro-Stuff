package com.paulhoang.kafkacloudstreamexample.converter;

import com.paulhoang.kafkacloudstreamexample.dto.ExampleDestinationDto;
import com.paulhoang.kafkacloudstreamexample.dto.ExampleSourceDto;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class ExampleConverter implements Converter<ExampleSourceDto, ExampleDestinationDto> {

  @Override
  public ExampleDestinationDto convert(ExampleSourceDto source) {
    final ExampleDestinationDto result = new ExampleDestinationDto();
    result.setId(source.getSourceId());
    result.setName(source.getSourceName());
    return result;
  }
}
