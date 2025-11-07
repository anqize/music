package cn.edu.seig.vibemusic.listener;

import cn.edu.seig.vibemusic.model.dto.UploadDTO;
import cn.edu.seig.vibemusic.model.entity.Artist;
import cn.edu.seig.vibemusic.model.entity.Playlist;
import cn.edu.seig.vibemusic.model.entity.Song;
import cn.edu.seig.vibemusic.service.IArtistService;
import cn.edu.seig.vibemusic.service.IPlaylistService;
import cn.edu.seig.vibemusic.service.ISongService;
import cn.edu.seig.vibemusic.service.MinioService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * 支付状态监听器，用于监听消息队列传来的消息
 */
@Component
@RequiredArgsConstructor
public class ResourceListener {
    private final IArtistService artistService;
    private final ISongService songService;
    private final IPlaylistService playlistService;
    private final MinioService minioService;

    //注解方式创建消息队列
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "artistAvatar.upload.queue", durable = "true"),
            exchange = @Exchange(value = "artist.topic", type = "topic"),
            key = {"artist.upload"}
    ))
    public void ArtistAvatarUploadListener(UploadDTO uploadDTO){
        //确保业务幂等性：方式一：给消息队列的消息加上唯一id；方式二：业务逻辑保证幂等性
        //1、查询歌手
        Artist artist = artistService.getById(uploadDTO.getId());
        //2、判断歌手是否存在
        if(artist == null){
            //不处理
            return;
        }
        //3、上传并修改url
        artistService.updateArtistAvatar(uploadDTO.getId(), uploadDTO.getUrl());
    }

    //注解方式创建消息队列
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "songCover.upload.queue", durable = "true"),
            exchange = @Exchange(value = "song.topic", type = "topic"),
            key = {"song.upload"}
    ))
    public void SongCoverUploadListener(UploadDTO uploadDTO){
        //确保业务幂等性：方式一：给消息队列的消息加上唯一id；方式二：业务逻辑保证幂等性
        //1、查询歌曲
        Song song = songService.getById(uploadDTO.getId());
        //2、判断歌曲是否存在
        if(song == null){
            //不处理
            return;
        }
        //3、上传并修改url
        songService.updateSongCover(uploadDTO.getId(), uploadDTO.getUrl());
    }

    //注解方式创建消息队列
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "songAudio.upload.queue", durable = "true"),
            exchange = @Exchange(value = "song.topic", type = "topic"),
            key = {"song.upload"}
    ))
    public void SongAudioUploadListener(UploadDTO uploadDTO){
        //确保业务幂等性：方式一：给消息队列的消息加上唯一id；方式二：业务逻辑保证幂等性
        //1、查询歌曲
        Song song = songService.getById(uploadDTO.getId());
        //2、判断歌曲是否存在
        if(song == null){
            //不处理
            return;
        }
        //3、上传并修改url
        songService.updateSongAudio(uploadDTO.getId(), uploadDTO.getUrl());
    }

    //注解方式创建消息队列
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "playlistCover.upload.queue", durable = "true"),
            exchange = @Exchange(value = "playlist.topic", type = "topic"),
            key = {"playlist.upload"}
    ))
    public void PlaylistCoverUploadListener(UploadDTO uploadDTO){
        //确保业务幂等性：方式一：给消息队列的消息加上唯一id；方式二：业务逻辑保证幂等性
        //1、查询歌单
        Playlist playlist = playlistService.getById(uploadDTO.getId());
        //2、判断歌单是否存在
        if(playlist == null){
            //不处理
            return;
        }
        //3、上传并修改url
        playlistService.updatePlaylistCover(uploadDTO.getId(), uploadDTO.getUrl());
    }
}
