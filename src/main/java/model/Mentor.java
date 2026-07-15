package model;


public class Mentor extends User {
    private String expertise;
    private int maxStudents;

    public Mentor(String name, String email, String password,
                  String expertise, int maxStudents) {
        super(name, email, password);
        this.expertise = expertise;
        this.maxStudents = maxStudents;
    }

    public String getExpertise() { return expertise; }
    public void setExpertise(String expertise) { this.expertise = expertise; }

    public int getMaxStudents() { return maxStudents; }
    public void setMaxStudents(int maxStudents) { this.maxStudents = maxStudents; }

    @Override
    public String getRole() { return "mentor"; }
}
