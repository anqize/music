package cn.edu.seig.vibemusic.service.impl;

import cn.edu.seig.vibemusic.mapper.EsSongDao;
import cn.edu.seig.vibemusic.model.entity.EsSong;
import cn.edu.seig.vibemusic.model.entity.EsSongRelatedInfo;
import cn.edu.seig.vibemusic.repository.EsSongRepository;
import cn.edu.seig.vibemusic.service.EsSongService;
import cn.hutool.core.util.StrUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 搜索歌曲管理Service实现类
 */
@Slf4j
@Service
public class EsSongServiceImpl implements EsSongService {

    @Autowired
    private EsSongDao songDao;

    @Autowired
    private EsSongRepository songRepository;

    @Autowired
    private ElasticsearchTemplate elasticsearchTemplate;
    @Autowired
    private ElasticsearchClient elasticsearchClient;

    @Override
    public int importAll() {
        List<EsSong> esSongList = songDao.getAllEsSongList(null);
        Iterable<EsSong> esSongIterable = songRepository.saveAll(esSongList);
        Iterator<EsSong> iterator = esSongIterable.iterator();
        int result = 0;
        while (iterator.hasNext()) {
            result++;
            iterator.next();
        }
        return result;
    }

    @Override
    public void delete(Long id) {
        songRepository.deleteById(id);
    }

    @Override
    public EsSong create(Long id) {
        EsSong result = null;
        List<EsSong> esSongList = songDao.getAllEsSongList(id);
        if (!esSongList.isEmpty()) {
            EsSong esSong = esSongList.get(0);
            result = songRepository.save(esSong);
        }
        return result;
    }

    @Override
    public void delete(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            List<EsSong> esSongList = new ArrayList<>();
            for (Long id : ids) {
                EsSong esSong = new EsSong();
                esSong.setSongId(id);
                esSongList.add(esSong);
            }
            songRepository.deleteAll(esSongList);
        }
    }

    @Override
    public Page<EsSong> search(String keyword, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum, pageSize);
        return songRepository.findBySongNameOrAlbumOrLyricOrArtistName(keyword, keyword, keyword, keyword, pageable);
    }

    @Override
    public Page<EsSong> search(String keyword, Long artistId,
                               Integer pageNum, Integer pageSize, Integer sort) {
        Pageable pageable = PageRequest.of(pageNum, pageSize);

        NativeQueryBuilder nativeQueryBuilder = new NativeQueryBuilder();
        nativeQueryBuilder.withPageable(pageable);

        // 构建过滤条件
        List<Query> filterQueries = new ArrayList<>();
        if (artistId != null) {
            filterQueries.add(Query.of(q -> q.term(t -> t.field("artistId").value(artistId))));
        }

        if (!filterQueries.isEmpty()) {
            BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
            for (Query filterQuery : filterQueries) {
                boolQueryBuilder.filter(filterQuery);
            }
            nativeQueryBuilder.withFilter(boolQueryBuilder.build()._toQuery());
        }

        // 构建搜索条件
        if (!StringUtils.hasText(keyword)) {
            nativeQueryBuilder.withQuery(Query.of(q -> q.matchAll(m -> m)));
        } else {
            List<FunctionScore> functions = new ArrayList<>();
            functions.add(FunctionScore.of(f -> f
                    .filter(Query.of(q -> q.match(m -> m.field("songName").query(keyword))))
                    .weight(10.0)
            ));
            functions.add(FunctionScore.of(f -> f
                    .filter(Query.of(q -> q.match(m -> m.field("artistName").query(keyword))))
                    .weight(8.0)
            ));
            functions.add(FunctionScore.of(f -> f
                    .filter(Query.of(q -> q.match(m -> m.field("album").query(keyword))))
                    .weight(5.0)
            ));
            functions.add(FunctionScore.of(f -> f
                    .filter(Query.of(q -> q.match(m -> m.field("lyric").query(keyword))))
                    .weight(3.0)
            ));

            FunctionScoreQuery functionScoreQuery = FunctionScoreQuery.of(f -> f
                    .functions(functions)
                    .scoreMode(FunctionScoreMode.Sum)
                    .minScore(2.0)
            );
            nativeQueryBuilder.withQuery(functionScoreQuery._toQuery());
        }

        // 构建排序条件
        switch (sort) {
            case 1: // 按发行时间从新到旧
                nativeQueryBuilder.withSort(s -> s.field(f -> f.field("releaseTime").order(SortOrder.Desc)));
                break;
            case 2: // 按歌曲名称A-Z
                nativeQueryBuilder.withSort(s -> s.field(f -> f.field("songName.keyword").order(SortOrder.Asc)));
                break;
            case 3: // 按歌手名称A-Z
                nativeQueryBuilder.withSort(s -> s.field(f -> f.field("artistName.keyword").order(SortOrder.Asc)));
                break;
            default: // 按相关度
                nativeQueryBuilder.withSort(s -> s.score(sc -> sc.order(SortOrder.Desc)));
        }

        NativeQuery searchQuery = nativeQueryBuilder.build();
        log.info("DSL: {}", searchQuery.getQuery());

        SearchHits<EsSong> searchHits = elasticsearchTemplate.search(searchQuery, EsSong.class);

        if (searchHits.getTotalHits() <= 0) {
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }

        List<EsSong> searchSongList = searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());

        return new PageImpl<>(searchSongList, pageable, searchHits.getTotalHits());
    }

    @Override
    public Page<EsSong> recommend(Long id, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum, pageSize);
        List<EsSong> esSongList = songDao.getAllEsSongList(id);

        if (!esSongList.isEmpty()) {
            EsSong esSong = esSongList.get(0);
            String keyword = esSong.getSongName();
            Long artistId = esSong.getArtistId();
            String style = esSong.getStyle();

            // 构建函数评分查询
            List<FunctionScore> functions = new ArrayList<>();
            functions.add(FunctionScore.of(f -> f
                    .filter(Query.of(q -> q.match(m -> m.field("songName").query(keyword))))
                    .weight(8.0)
            ));
            functions.add(FunctionScore.of(f -> f
                    .filter(Query.of(q -> q.match(m -> m.field("artistName").query(esSong.getArtistName()))))
                    .weight(6.0)
            ));
            functions.add(FunctionScore.of(f -> f
                    .filter(Query.of(q -> q.match(m -> m.field("style").query(style))))
                    .weight(5.0)
            ));
            functions.add(FunctionScore.of(f -> f
                    .filter(Query.of(q -> q.match(m -> m.field("album").query(esSong.getAlbum()))))
                    .weight(3.0)
            ));

            FunctionScoreQuery functionScoreQuery = FunctionScoreQuery.of(f -> f
                    .functions(functions)
                    .scoreMode(FunctionScoreMode.Sum)
                    .minScore(2.0)
            );

            // 排除当前歌曲
            BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
            boolQueryBuilder.mustNot(Query.of(q -> q.term(t -> t.field("songId").value(id))));

            NativeQuery searchQuery = new NativeQueryBuilder()
                    .withQuery(functionScoreQuery._toQuery())
                    .withFilter(boolQueryBuilder.build()._toQuery())
                    .withPageable(pageable)
                    .build();

            log.info("Recommend DSL: {}", searchQuery.getQuery());

            SearchHits<EsSong> searchHits = elasticsearchTemplate.search(searchQuery, EsSong.class);

            if (searchHits.getTotalHits() <= 0) {
                return new PageImpl<>(new ArrayList<>(), pageable, 0);
            }

            List<EsSong> searchSongList = searchHits.getSearchHits().stream()
                    .map(SearchHit::getContent)
                    .collect(Collectors.toList());

            return new PageImpl<>(searchSongList, pageable, searchHits.getTotalHits());
        }

        return new PageImpl<>(new ArrayList<>());
    }

    @Override
    public EsSongRelatedInfo searchRelatedInfo(String keyword) {
        try {
            // 构建搜索请求
            SearchRequest.Builder searchRequestBuilder = new SearchRequest.Builder()
                    .index("vibe_music")
                    .size(0); // 不需要返回具体文档，只需要聚合结果

            // 构建查询条件
            Query query;
            if (StrUtil.isEmpty(keyword)) {
                query = Query.of(q -> q.matchAll(m -> m));
            } else {
                query = Query.of(q -> q.multiMatch(m -> m
                        .query(keyword)
                        .fields("songName", "artistName", "lyric", "keywords")
                ));
            }
            searchRequestBuilder.query(query);

            // 添加聚合
            // 1. 类型聚合
            searchRequestBuilder.aggregations("types", a -> a
                    .terms(t -> t.field("type"))
            );

            // 2. 风格聚合
            searchRequestBuilder.aggregations("styles", a -> a
                    .terms(t -> t.field("style"))
            );

            // 3. 地区聚合
            searchRequestBuilder.aggregations("areas", a -> a
                    .terms(t -> t.field("area"))
            );

            SearchRequest searchRequest = searchRequestBuilder.build();

            // 执行搜索
            SearchResponse<EsSong> response = elasticsearchClient.search(searchRequest, EsSong.class);

            return convertMusicRelatedInfo(response);

        } catch (IOException e) {
            log.error("获取搜索相关聚合信息失败, 关键词: {}", keyword, e);
            return new EsSongRelatedInfo();
        }
    }

    /**
     * 将聚合结果转换为对象
     */
    private EsSongRelatedInfo convertMusicRelatedInfo(SearchResponse<EsSong> response) {
        EsSongRelatedInfo songRelatedInfo = new EsSongRelatedInfo();

        if (response.aggregations() == null) {
            return songRelatedInfo;
        }

        Map<String, Aggregate> aggregations = response.aggregations();

        // 1. 处理类型聚合
        if (aggregations.containsKey("types")) {
            List<String> typeList = aggregations.get("types").sterms().buckets().array().stream()
                    .map(bucket -> bucket.key().stringValue())
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toList());
            songRelatedInfo.setTypes(typeList);
        }

        // 2. 处理风格聚合
        if (aggregations.containsKey("styles")) {
            List<String> styleList = aggregations.get("styles").sterms().buckets().array().stream()
                    .map(bucket -> bucket.key().stringValue())
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toList());
            songRelatedInfo.setStyles(styleList);
        }

        // 3. 处理地区聚合
        if (aggregations.containsKey("areas")) {
            List<String> areaList = aggregations.get("areas").sterms().buckets().array().stream()
                    .map(bucket -> bucket.key().stringValue())
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toList());
            songRelatedInfo.setAreas(areaList);
        }

        return songRelatedInfo;
    }

    /**
     * 将聚合结果转换为对象
     */
}
