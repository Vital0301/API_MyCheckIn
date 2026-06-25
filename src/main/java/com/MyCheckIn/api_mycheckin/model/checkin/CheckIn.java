package com.MyCheckIn.api_mycheckin.model.checkin;

import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "checkins")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "funcionario_id", nullable = false)
    private Usuario funcionario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "gerente_id", nullable = false)
    private Usuario gerente;

    @Column(nullable = false)
    private LocalDateTime data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusCheckIn status;

    public void cancelarPeloFuncionario() {
        this.status = StatusCheckIn.CANCELADO_PELO_FUNCIONARIO;
    }

    public void cancelarPeloGerente() {
        this.status = StatusCheckIn.CANCELADO_PELO_GERENTE;
    }

    public void confirmarRealizacao() {
        this.status = StatusCheckIn.REALIZADO;
    }

    public boolean estaCancelado() {
        return this.status == StatusCheckIn.CANCELADO_PELO_FUNCIONARIO
                || this.status == StatusCheckIn.CANCELADO_PELO_GERENTE;
    }
}