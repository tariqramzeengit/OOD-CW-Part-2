package model;


public class Student extends User {
    private String interestArea;
    private String preferredMentorSkill;

    public Student(String name, String email, String password,
                   String interestArea, String preferredMentorSkill) {
        super(name, email, password);
        this.interestArea = interestArea;
        this.preferredMentorSkill = preferredMentorSkill;
    }

    public String getInterestArea() { return interestArea; }
    public void setInterestArea(String interestArea) { this.interestArea = interestArea; }

    public String getPreferredMentorSkill() { return preferredMentorSkill; }
    public void setPreferredMentorSkill(String preferredMentorSkill) { this.preferredMentorSkill = preferredMentorSkill; }

    @Override
    public String getRole() { return "student"; }
}
