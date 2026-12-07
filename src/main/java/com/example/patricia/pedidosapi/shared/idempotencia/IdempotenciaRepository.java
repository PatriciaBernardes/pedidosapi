package com.example.patricia.pedidosapi.shared.idempotencia;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IdempotenciaRepository extends JpaRepository<Idempotencia, String> {
}