public class Speaker extends Person {
    private String bio;
    private String affiliation;

    public Speaker(int id, String name, String email, String bio, String affiliation) {
        super(id, name, email);
        this.bio = bio;
        this.affiliation = affiliation;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getAffiliation() {
        return affiliation;
    }

    public void setAffiliation(String affiliation) {
        this.affiliation = affiliation;
    }

      @Override
    public String getRole() {
        return "Speaker";
    }

    @Override
    public String toString() {
        return super.toString()
                + ", Bio: " + bio + ", Affiliation: " + affiliation;
    }
}
