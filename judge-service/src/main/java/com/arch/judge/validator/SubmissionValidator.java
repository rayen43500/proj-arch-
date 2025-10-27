package com.arch.judge.validator;

import com.arch.judge.model.Submission;

public interface SubmissionValidator {
    ValidationResult validate(Submission s);
    void setNext(SubmissionValidator next);
}

class ValidationResult {
    public boolean ok;
    public String message;
    public int passedTests;

    public ValidationResult() {}
    public ValidationResult(boolean ok, String message) { this.ok = ok; this.message = message; }
}
