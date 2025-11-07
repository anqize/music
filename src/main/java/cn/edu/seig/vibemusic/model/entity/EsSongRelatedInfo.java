package cn.edu.seig.vibemusic.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 歌曲相关搜索信息
 */
@Data
@EqualsAndHashCode
public class EsSongRelatedInfo {
    private List<String> types;
    private List<String> styles;
    private List<String> areas;
    private List<StyleWithCount> styleWithCounts;

    @Data
    public static class StyleWithCount {
        private String style;
        private Long count;
    }

}
