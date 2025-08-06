package com.pinai.rcs.repository;

import com.pinai.rcs.entity.db.AmrEnclosure;

import java.util.List;

public interface AmrEnclosureRepository {
    List<AmrEnclosure> getEnclosureListByMapId(Long mapId);
}
