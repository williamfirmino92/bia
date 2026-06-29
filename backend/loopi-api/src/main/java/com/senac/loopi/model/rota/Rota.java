package com.senac.loopi.model.rota;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.senac.loopi.model.alerta.Alerta;
import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.transporte.Transporte;
import com.senac.loopi.model.usuario.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "rota")
@Getter
@Setter
public class Rota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rota_id", nullable = false)
    private Integer id;

    @Column(name = "rota_apelido", nullable = false)
    private String apelido;

    @Column(name = "rota_origem", nullable = false)
    private String origem;

    @Column(name = "rota_destino", nullable = false)
    private String destino;

    @Column(name = "rota_em_andamento", nullable = false)
    private boolean emAndamento;

    @Column(name = "rota_quantidade_viagens", nullable = false)
    private int quantidadeViagens;

    @Column(name = "rota_tempo_medio_minutos", nullable = false)
    private int tempoMedioMinutos;

    @Column(name = "rota_hora_inicio")
    private LocalTime horaInicio;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "rota_latitude_origem", nullable = false)),
            @AttributeOverride(name = "longitude", column = @Column(name = "rota_longitude_origem", nullable = false))
    })
    private Coordenada coordenadaOrigem;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "rota_latitude_destino", nullable = false)),
            @AttributeOverride(name = "longitude", column = @Column(name = "rota_longitude_destino", nullable = false))
    })
    private Coordenada coordenadaDestino;

    @Enumerated(EnumType.STRING)
    @Column(name = "rota_status", nullable = false)
    private StatusAtividade status;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @OneToMany(mappedBy = "rota")
    @JsonIgnore
    private List<Alerta> alertas;

    @OneToMany(mappedBy = "rota")
    @JsonIgnore
    private List<Transporte> transportes;

}
