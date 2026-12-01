package lanchonete.demo.dto;

import lanchonete.demo.database.model.Role;

public class RegistroUsuarioDTO {
    private String login;
    private String senha;
    private Role role;

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}