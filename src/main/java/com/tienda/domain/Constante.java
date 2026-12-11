package com.tienda.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

//Valores de configuración de la aplicación guardados en la BD
@Getter
@Setter
@Entity
@Table(name = "constante")
public class Constante implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_constante")
    private Integer idConstante;

    @Column(unique = true, nullable = false, length = 25)
    @NotBlank
    @Size(max = 25)
    private String atributo;

    @Column(nullable = false, length = 150)
    @NotBlank
    @Size(max = 150)
    private String valor;
}
