package ma.xproce.mediaclient.mapper;

import ma.xproce.mediaappgrpc.proto.Creator;
import ma.xproce.mediaclient.dto.CreatorDto;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class CreatorMapper {

    private final ModelMapper modelMapper;

    public CreatorMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public CreatorDto fromCreatorProtoToCreatorDto(Creator creator) {
        if (creator == null) return null;
        return modelMapper.map(creator, CreatorDto.class);
    }
}

