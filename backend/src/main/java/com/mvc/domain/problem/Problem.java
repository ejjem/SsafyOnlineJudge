package com.mvc.domain.problem;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;

import java.util.List;

@Getter
@Builder
public class Problem {
    @NonNull
    private final Long id;

    @NonNull
    private final String timeLimit;

    @NonNull
    private final String memoryLimit;

    @NonNull
    private final String title;

    @NonNull
    private final String problemContent;

    @NonNull
    private final String inputContent;

    @NonNull
    private final String outputContent;

    @NonNull
    private final String limitContent;

    @NonNull
    private final List<Example> examples;
}