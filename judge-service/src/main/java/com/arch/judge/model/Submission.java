package com.arch.judge.model;

import java.util.List;

public class Submission {
    public String language;
    public String code;
    public List<TestCase> testCases;

    public static class TestCase {
        public String input;
        public String expectedOutput;
    }
}
