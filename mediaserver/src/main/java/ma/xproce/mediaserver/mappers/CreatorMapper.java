package ma.xproce.mediaserver.mappers;

import ma.xproce.mediaserver.dao.entities.Creator;
import ma.xproce.mediaserver.dto.CreatorDto;
import ma.xproce.mediaserver.dto.CreatorNewDto;
import org.springframework.stereotype.Component;

@Component
public class CreatorMapper {

    public CreatorDto fromCreatorToCreatorDto(Creator creator) {
        CreatorDto creatorDto = new CreatorDto();
        creatorDto.setName(creator.getName());
        creatorDto.setEmail(creator.getEmail());
        return creatorDto;
    }
    public Creator fromCretorDtoToCreator(CreatorDto creatorDto){
        Creator creator = new Creator();
        creator.setName(creatorDto.getName());
        creator.setEmail(creatorDto.getEmail());
        return creator;
    }
    public Creator fromCreatorDtoNewToUser(CreatorNewDto creatorNewDto) {
        Creator creator = new Creator();
        creator.setName(creatorNewDto.getName());
        creator.setEmail(creatorNewDto.getEmail());
        return creator;
    }

    public ma.xproce.mediaappgrpc.proto.Creator fromCreatorEntityToCreatorProto(Creator creatorEntity) {
        if (creatorEntity == null) return null;
        
        return ma.xproce.mediaappgrpc.proto.Creator.newBuilder()
                .setId(String.valueOf(creatorEntity.getId()))
                .setName(creatorEntity.getName() != null ? creatorEntity.getName() : "")
                .setEmail(creatorEntity.getEmail() != null ? creatorEntity.getEmail() : "")
                .build();
    }

    public Creator fromCreatorProtoToCreatorEntity(ma.xproce.mediaappgrpc.proto.Creator creatorProto) {
        if (creatorProto == null) return null;
        
        Creator creatorEntity = new Creator();
        if (!creatorProto.getId().isEmpty()) {
            try {
                creatorEntity.setId(Integer.parseInt(creatorProto.getId()));
            } catch (NumberFormatException e) {
                // If ID is not a valid integer, leave it null (will be auto-generated)
            }
        }
        creatorEntity.setName(creatorProto.getName());
        creatorEntity.setEmail(creatorProto.getEmail());
        
        return creatorEntity;
    }
}