package com.pinai.rcs.entity.dto;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

@Slf4j
public class AlgorithmMapInfoEntityTest {

    @Test
    public void testInit() {
        int lineNum = 5;
        int colNum = 4;
        AlgorithmMapInfo mapInfoEntity
                = new AlgorithmMapInfo(lineNum, colNum);
        for (int i = 0; i < lineNum; i++) {
            for (int j = 0; j < colNum; j++) {
                int dir = mapInfoEntity.getDir(j, i);
                int weight = mapInfoEntity.getWeight(j, i);
                log.info("[ {}, {} ] --- dir [ {} ] --- weight [ {} ]",
                        j, i, dir, weight);
            }
        }

    }

}
