package com.bank.ms_transactions.domain.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bank.ms_transactions.domain.model.Cuenta;

import java.util.List;
import java.util.Optional;

@Repository
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    // --- PARA REPORTES (sin lock)
    List<Cuenta> findByClienteId(String clienteId);

    // --- OPCIONAL: versión con lock si algún caso lo requiere
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select c from Cuenta c where c.clienteId = :clienteId")
    List<Cuenta> findByClienteIdForUpdate(String clienteId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Cuenta c WHERE c.clienteId = :clienteId")
    void deleteByClienteId(String clienteId);

    // --- Por defecto SIN lock
    Optional<Cuenta> findByNumeroCuenta(String numeroCuenta);

    // --- Con lock SOLO para débito/crédito (MovimientoService)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Cuenta c where c.numeroCuenta = :num")
    Optional<Cuenta> findByNumeroCuentaForUpdate(String num);
}
