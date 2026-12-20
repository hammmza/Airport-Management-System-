package com.airport.operations.repository;

import com.airport.operations.entity.MouvementVol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MouvementVolRepository extends JpaRepository<MouvementVol, Long> {

    @Query("select m from MouvementVol m join fetch m.vol order by m.dateHeure desc, m.id desc")
    List<MouvementVol> findAllWithVol();
}
