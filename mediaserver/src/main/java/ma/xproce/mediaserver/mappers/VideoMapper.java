package ma.xproce.mediaserver.mappers;

import ma.xproce.mediaappgrpc.proto.UploadVideoRequest;
import ma.xproce.mediaserver.dao.entities.Video;
import ma.xproce.mediaserver.dao.entities.Creator;
import ma.xproce.mediaserver.dto.VideoDto;
import ma.xproce.mediaserver.dto.VideoNewDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class VideoMapper {

    @Autowired
    private CreatorMapper creatorMapper;

    public VideoDto fromVideoToVideoDto(Video video) {
        VideoDto videodto=new VideoDto();
        videodto.setName(video.getName());
        videodto.setDescription(video.getDescription());
        return videodto;

    }
    public Video fromVideoDtoToVideo(VideoDto videodto) {
        Video videod=new Video();
        videod.setName(videodto.getName());
        videod.setDescription(videodto.getDescription());
        return videod;
    }
    public Video fromVideoDtoNewtoVideo(VideoNewDto videodtonew) {
        Video videod=new Video();
        videod.setName(videodtonew.getName());
        videod.setDescription(videodtonew.getDescription());
        videod.setUrl(videodtonew.getUrl());
        return videod;
    }

    public ma.xproce.mediaappgrpc.proto.Video fromVideoEntityToVideoProto(Video videoEntity) {
        if (videoEntity == null) return null;
        
        ma.xproce.mediaappgrpc.proto.Video.Builder videoBuilder = ma.xproce.mediaappgrpc.proto.Video.newBuilder()
                .setId(String.valueOf(videoEntity.getId()))
                .setTitle(videoEntity.getName())
                .setDescription(videoEntity.getDescription() != null ? videoEntity.getDescription() : "")
                .setUrl(videoEntity.getUrl() != null ? videoEntity.getUrl() : "")
                .setDurationSeconds(0); // Default value as entity doesn't have this field
        
        if (videoEntity.getCreator() != null) {
            ma.xproce.mediaappgrpc.proto.Creator creatorProto = creatorMapper.fromCreatorEntityToCreatorProto(videoEntity.getCreator());
            videoBuilder.setCreator(creatorProto);
        }
        
        return videoBuilder.build();
    }

    public Video fromVideoProtoToVideoEntity(UploadVideoRequest request, Creator creatorEntity) {
        if (request == null) return null;
        
        Video videoEntity = new Video();
        videoEntity.setName(request.getTitle());
        videoEntity.setDescription(request.getDescription());
        videoEntity.setUrl(request.getUrl());
        videoEntity.setCreator(creatorEntity);
        
        return videoEntity;
    }
}