package com.pinai.rcs.repository;

import com.pinai.rcs.entity.db.Shelf;

import java.util.List;

public interface ShelfRepository {

    List<Shelf> getShelfListByShelfCodes(List<String> shelfCodeList);

    Shelf getShelfByShelfCode(String shelfCode);

    int assignTaskToShelf(String taskId, String shelfId);

    int updateTaskComplete(String shelfCode);

    List<Shelf> getAllShelfs();

}
