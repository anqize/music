package cn.edu.seig.vibemusic.repository;

import cn.edu.seig.vibemusic.model.entity.EsSong;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

/**
 * 搜索歌曲ES操作类
 */
public interface EsSongRepository extends ElasticsearchRepository<EsSong, Long> {

    /**
     * 搜索查询
     */
    Page<EsSong> findBySongNameOrAlbumOrLyricOrArtistName(String songName, String album, String lyric, String artistName, Pageable pageable);

    /**
     * 根据歌手名称搜索
     */
    Page<EsSong> findByArtistName(String artistName, Pageable pageable);

    /**
     * 根据风格搜索
     */
    Page<EsSong> findByStyle(String style, Pageable pageable);
}