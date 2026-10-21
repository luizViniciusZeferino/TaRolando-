package org.example.tarolando.GestaoPostagens.Repository;


import org.example.tarolando.GestaoPostagens.Entity.GestaoPostagensEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GestaoPostagensRepository extends JpaRepository<GestaoPostagensEntity, UUID>,
        JpaSpecificationExecutor<GestaoPostagensEntity> {

    // Em minúsculas para "Evento" e "evento" virarem uma opção só no filtro
    @Query("select distinct lower(p.tipo) as tipo from GestaoPostagensEntity p where p.ativa = true order by tipo")
    List<String> findTiposDasPostagensAtivas();

    List<GestaoPostagensEntity> findByEstabelecimentoId(UUID estabelecimentoId);

    List<GestaoPostagensEntity> findByAtivaTrue();

    List<GestaoPostagensEntity> findByEstabelecimentoIdAndAtivaTrue(UUID estabelecimentoId);




}