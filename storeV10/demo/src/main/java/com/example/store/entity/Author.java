package com.example.store.entity;

public class Author {
    private String fullName;
    private String university;
    private String group;
    private String email;
    private String telegram;
    private String technologies;
    private String dates;

    // Геттеры
    public String getFullName() { return fullName; }
    public String getUniversity() { return university; }
    public String getGroup() { return group; }
    public String getEmail() { return email; }
    public String getTelegram() { return telegram; }
    public String getTechnologies() { return technologies; }
    public String getDates() { return dates; }

    // Сеттеры
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setUniversity(String university) { this.university = university; }
    public void setGroup(String group) { this.group = group; }
    public void setEmail(String email) { this.email = email; }
    public void setTelegram(String telegram) { this.telegram = telegram; }
    public void setTechnologies(String technologies) { this.technologies = technologies; }
    public void setDates(String dates) { this.dates = dates; }
}