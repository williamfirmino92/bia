package com.senac.loopi.model.alerta;

import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.rota.Rota;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "alerta")
@Getter
@Setter
public class Alerta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "alerta_id", nullable = false)
    private Integer id;

    @Column(name = "alerta_horario_chegada", nullable = false)
    private LocalTime horarioChegada;

    @Column(name = "alerta_dias_semana", nullable = false)
    private String diasSemana;

    @Column(name = "alerta_antecedencia_minutos", nullable = false)
    private int antecedenciaMinutos;

    @Enumerated(EnumType.STRING)
    @Column(name = "alerta_status", nullable = false)
    private StatusAtividade status;

    @Column(name = "alerta_horario_notificacao")
    private LocalTime horarioNotificacao;

    @ManyToOne
    @JoinColumn(name = "rota_id", nullable = false)
    private Rota rota;


}
