package br.edu.ifce.eventif.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CadastroDto {

    @NotBlank(message = "Informe seu nome")
    @Size(max = 120, message = "O nome pode ter no máximo 120 caracteres")
    private String nome;

    @NotBlank(message = "Informe seu email")
    @Email(message = "Email inválido")
    private String email;

    @NotBlank(message = "Informe uma senha")
    @Size(min = 6, message = "A senha precisa ter pelo menos 6 caracteres")
    private String senha;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
}
