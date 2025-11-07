package cn.edu.seig.vibemusic.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 搜索歌曲的信息
 */
@Data
@EqualsAndHashCode
@Document(indexName = "vibe_songs")
public class EsSong implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private Long songId;

    @Field(type = FieldType.Long)
    private Long artistId;

    @Field(analyzer = "ik_max_word", type = FieldType.Text)
    private String artistName;

    @Field(analyzer = "ik_max_word", type = FieldType.Text)
    private String songName;

    @Field(analyzer = "ik_max_word", type = FieldType.Text)
    private String album;

    @Field(analyzer = "ik_max_word", type = FieldType.Text)
    private String lyric;

    @Field(type = FieldType.Keyword)
    private String duration;

    @Field(type = FieldType.Keyword)
    private String style;

    @Field(type = FieldType.Keyword)
    private String coverUrl;

    @Field(type = FieldType.Keyword)
    private String audioUrl;

    @Field(type = FieldType.Date)
    private LocalDate releaseTime;
}
