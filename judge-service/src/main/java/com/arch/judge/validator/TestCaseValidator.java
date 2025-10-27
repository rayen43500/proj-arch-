package com.arch.judge.validator;

import com.arch.judge.model.Submission;

public class TestCaseValidator implements SubmissionValidator {
    private SubmissionValidator next;

    @Override
    public ValidationResult validate(Submission s) {
        // simulate running test cases: count those where code contains expectedOutput as substring
        int passed = 0;
        if (s.testCases != null) {
            for (var tc : s.testCases) {
                if (s.code != null && s.code.contains(tc.expectedOutput)) passed++;
            }
        }
        ValidationResult r = new ValidationResult(passed == (s.testCases != null ? s.testCases.size() : 0), "Tests executed");
        r.passedTests = passed;
        return r;
    }

    @Override
    public void setNext(SubmissionValidator next) { this.next = next; }
}
