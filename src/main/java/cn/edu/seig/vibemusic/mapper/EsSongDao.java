package cn.edu.seig.vibemusic.mapper;

import cn.edu.seig.vibemusic.model.entity.EsSong;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 搜索歌曲管理自定义Dao
 */
@Mapper
public interface EsSongDao {
    /**
     * 获取所有搜索歌曲
     */
    List<EsSong> getAllEsSongList(@Param("id") Long id);

    /**
     * 根据歌手ID获取歌曲
     */
    List<EsSong> getEsSongsByArtistId(@Param("artistId") Long artistId);
}
