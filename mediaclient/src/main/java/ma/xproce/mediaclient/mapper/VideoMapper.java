package ma.xproce.mediaclient.mapper;
import ma.xproce.mediaappgrpc.proto.Creator;
import ma.xproce.mediaappgrpc.proto.Video;
import ma.xproce.mediaclient.dto.CreatorDto;
import ma.xproce.mediaclient.dto.VideoDto;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class VideoMapper {

    private final ModelMapper modelMapper;

    @Autowired
    private CreatorMapper creatorMapper;

    public VideoMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public VideoDto fromVideoProtoToVideoDto(Video video) {
        if (video == null) return null;
        VideoDto dto = new VideoDto();
        dto.setId(video.getId());
        dto.setName(video.getTitle());
        dto.setDescription(video.getDescription());
        dto.setUrl(video.getUrl());
        if (video.hasCreator()) {
            dto.setCreator(creatorMapper.fromCreatorProtoToCreatorDto(video.getCreator()));
        }
        return dto;
    }

    public CreatorDto fromCreatorProtoToCreatorDto(Creator creator) {
        if (creator == null) return null;
        return modelMapper.map(creator, CreatorDto.class);
    }
}