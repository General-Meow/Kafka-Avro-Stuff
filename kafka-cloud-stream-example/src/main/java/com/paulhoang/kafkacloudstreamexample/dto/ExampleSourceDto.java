package com.paulhoang.kafkacloudstreamexample.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExampleSourceDto {
  private String sourceId;
  private String sourceName;
  private boolean someBooleanThatWeDontCareAbout;

}
