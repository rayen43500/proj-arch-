package com.arch.judge.validator;

import com.arch.judge.model.Submission;

public class SyntaxValidator implements SubmissionValidator {
    private SubmissionValidator next;

    @Override
    public ValidationResult validate(Submission s) {
        // naive simulation: fail if code contains "SYNTAX_ERROR"
        if (s.code == null || s.code.contains("SYNTAX_ERROR")) {
            return new ValidationResult(false, "Syntax error detected");
        }
        return next != null ? next.validate(s) : new ValidationResult(true, "ok");
    }

    @Override
    public void setNext(SubmissionValidator next) { this.next = next; }
}
