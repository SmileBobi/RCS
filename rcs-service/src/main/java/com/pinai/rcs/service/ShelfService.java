package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.common.page.ShelfPageQuery;
import com.pinai.rcs.entity.db.Shelf;
import com.pinai.rcs.entity.dto.ShelfDrawDto;
import com.pinai.rcs.entity.dto.ShelfNumDto;
import com.pinai.rcs.entity.dto.ShelfQueryDto;
import com.pinai.rcs.entity.req.ShelfUpdateReq;

import java.util.List;

public interface ShelfService extends IService<Shelf> {

    Page<Shelf> pageQueryList(ShelfPageQuery shelfPageQuery);

    List<ShelfQueryDto> addDetails(List<Shelf> records);

    Boolean updateShelf(ShelfUpdateReq shelfUpdateReq);

    /**
     * @param type 0:只查询启用中的货架总数 1:货架总数，以及任务中的货架
     * @return
     */
    ShelfNumDto selectEnabledNum(Integer type);

    /**
     * 获取要绘制的货架数据
     *
     * @param mapId 地图id
     * @return
     */
    List<ShelfDrawDto> getDrawShelfs(Long mapId);


    /**
     * 二维码查询货架数据
     *
     * @param shelfQrcode 二维码
     * @return
     */
    Shelf getByQrcode(String shelfQrcode);
    /**
     * 通过点ID获取货架信息
     *
     * @param pointId
     * @return {@link Shelf}
     */
    Shelf getShelfByPoints(Long pointId);
}
