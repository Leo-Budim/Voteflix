package models;

public class User {
    private String id;
    private String nome;
    private String senha;
    private Boolean is_admin;

    public String getnome() {
        return nome;
    }

    public void setnome(String nome) {
        this.nome = nome;
    }

    public String getsenha() {
        return senha;
    }

    public void setsenha(String senha) {
        this.senha = senha;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setIsAdmin(Boolean is_admin) {
        this.is_admin = is_admin;
    }

    public Boolean getIsAdmin() {
        return is_admin;
    }
}
