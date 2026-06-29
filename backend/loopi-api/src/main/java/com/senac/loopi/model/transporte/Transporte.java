package com.senac.loopi.model.transporte;

import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.rota.Rota;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "transporte")
@Getter
@Setter
public class Transporte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transporte_id", nullable = false)
    private Integer id;

    @Column(name = "transporte_tipo", nullable = false)
    private String tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "transporte_status", nullable = false)
    private StatusAtividade status;

    @ManyToOne
    @JoinColumn(name = "rota_id", nullable = false)
    private Rota rota;


}
