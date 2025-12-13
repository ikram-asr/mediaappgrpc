package ma.xproce.mediaserver.mappers;

import ma.xproce.mediaappgrpc.proto.UploadVideoRequest;
import ma.xproce.mediaserver.dao.entities.Video;
import ma.xproce.mediaserver.dao.entities.Creator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class VideoMapper {

    @Autowired
    private CreatorMapper creatorMapper;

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