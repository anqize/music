package cn.edu.seig.vibemusic.service;

import cn.edu.seig.vibemusic.model.entity.EsSong;
import cn.edu.seig.vibemusic.model.entity.EsSongRelatedInfo;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 搜索歌曲管理Service
 */
public interface EsSongService {

    /**
     * 从数据库中导入所有歌曲到ES
     */
    int importAll();

    /**
     * 根据id删除歌曲
     */
    void delete(Long id);

    /**
     * 根据id创建歌曲
     */
    EsSong create(Long id);

    /**
     * 批量删除歌曲
     */
    void delete(List<Long> ids);

    /**
     * 根据关键字搜索歌曲
     */
    Page<EsSong> search(String keyword, Integer pageNum, Integer pageSize);

    /**
     * 综合搜索、筛选、排序
     */
    Page<EsSong> search(String keyword, Long artistId,
                        Integer pageNum, Integer pageSize, Integer sort);

    /**
     * 根据歌曲id推荐相关歌曲
     */
    Page<EsSong> recommend(Long songId, Integer pageNum, Integer pageSize);

    /**
     * 获取搜索的相关歌手、风格及专辑信息
     */
    EsSongRelatedInfo searchRelatedInfo(String keyword);
}