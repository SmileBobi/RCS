package com.pinai.rcs.repository;

import com.pinai.rcs.entity.db.Charger;

public interface ChargerRepository {

    Charger getChargerByPointId(Long pointId);

}
