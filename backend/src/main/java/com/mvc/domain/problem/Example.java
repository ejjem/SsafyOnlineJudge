package com.mvc.domain.problem;

import lombok.Builder;
import lombok.Data;
import lombok.NonNull;

@Data
@Builder
public class Example {
    @NonNull
    private final long id;

    @NonNull
    private final String input_example;

    @NonNull
    private final String output_example;
}
