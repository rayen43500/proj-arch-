package com.arch.judge.validator;

import com.arch.judge.model.Submission;

public class CompilationValidator implements SubmissionValidator {
    private SubmissionValidator next;

    @Override
    public ValidationResult validate(Submission s) {
        // simulate compilation: fail if code contains "COMPILE_ERROR"
        if (s.code != null && s.code.contains("COMPILE_ERROR")) {
            return new ValidationResult(false, "Compilation failed");
        }
        return next != null ? next.validate(s) : new ValidationResult(true, "ok");
    }

    @Override
    public void setNext(SubmissionValidator next) { this.next = next; }
}
