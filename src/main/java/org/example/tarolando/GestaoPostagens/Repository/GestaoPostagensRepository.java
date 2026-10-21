package org.example.tarolando.GestaoPostagens.Repository;


import org.example.tarolando.GestaoPostagens.Entity.GestaoPostagensEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GestaoPostagensRepository extends JpaRepository<GestaoPostagensEntity, UUID> {

    List<GestaoPostagensEntity> findByEstabelecimentoId(UUID estabelecimentoId);

    List<GestaoPostagensEntity> findByAtivaTrue();

    List<GestaoPostagensEntity> findByEstabelecimentoIdAndAtivaTrue(UUID estabelecimentoId);




}