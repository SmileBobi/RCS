package com.pinai.rcs.service.algo;

import cn.hutool.json.JSONUtil;
import com.pinai.rcs.entity.dto.AlgorithmMapInfo;
import com.pinai.rcs.netty.reply.Coordinate;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.List;

@Slf4j
public class AStarTest {

    @Test
    public void testGetShortPath() {
        int lineNum = 5;
        int colNum = 4;
        AlgorithmMapInfo mapInfoEntity
                = new AlgorithmMapInfo(lineNum, colNum);
        for (int i = 0; i < lineNum; i++) {
            for (int j = 0; j < colNum; j++) {
                mapInfoEntity.setDir(j, i, 15);
            }
        }

        Coordinate src = new Coordinate(0, 0);
        Coordinate des = new Coordinate(3, 4);

        List<Coordinate> shortestPath = AStarAlgoFibonacci.getShortestPath(src, des, mapInfoEntity);
        log.info(JSONUtil.toJsonPrettyStr(shortestPath));
    }

}
