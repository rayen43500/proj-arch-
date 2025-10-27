package com.arch.user.model;

public class Developer extends User {
    private String primaryLanguage;

    public Developer() { super(); }

    public Developer(Long id, String username, String email, String primaryLanguage) {
        super(id, username, email);
        this.primaryLanguage = primaryLanguage;
    }

    public String getPrimaryLanguage() { return primaryLanguage; }
    public void setPrimaryLanguage(String primaryLanguage) { this.primaryLanguage = primaryLanguage; }
}
