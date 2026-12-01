package Model;

public class Pengguna {

    private int id;
    private String username;
    private String nama;
    private Role role;

    public Pengguna(int id, String username, String nama, Role role) {
        this.id = id;
        this.username = username;
        this.nama = nama;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNama() {
        return nama;
    }

    public Role getRole() {
        return role;
    }
}
