package ma.xproce.mediaclient.service;

import ma.xproce.mediaappgrpc.proto.Creator;
import ma.xproce.mediaappgrpc.proto.UploadVideoRequest;
import ma.xproce.mediaappgrpc.proto.Video;
import ma.xproce.mediaappgrpc.proto.VideoIdRequest;
import ma.xproce.mediaappgrpc.proto.VideoServiceGrpc;
import ma.xproce.mediaclient.dto.UploadVideoRequestDto;
import ma.xproce.mediaclient.dto.VideoDto;
import ma.xproce.mediaclient.mapper.VideoMapper;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VideoServiceClient {

    @GrpcClient("mediaserver")
    private VideoServiceGrpc.VideoServiceBlockingStub stub;

    @Autowired
    private VideoMapper mapper;

    public VideoDto uploadVideo(UploadVideoRequestDto uploadVideoRequestDto) {
        // Conversion du DTO vers la classe gRPC
        // defensive null handling: protobuf builders throw NPE on null values
        ma.xproce.mediaappgrpc.proto.Creator.Builder creatorBuilder = Creator.newBuilder();
        if (uploadVideoRequestDto.getCreator() != null) {
            if (uploadVideoRequestDto.getCreator().getId() != null) {
                creatorBuilder.setId(uploadVideoRequestDto.getCreator().getId());
            }
            if (uploadVideoRequestDto.getCreator().getName() != null) {
                creatorBuilder.setName(uploadVideoRequestDto.getCreator().getName());
            } else {
                creatorBuilder.setName("");
            }
            if (uploadVideoRequestDto.getCreator().getEmail() != null) {
                creatorBuilder.setEmail(uploadVideoRequestDto.getCreator().getEmail());
            } else {
                creatorBuilder.setEmail("");
            }
        } else {
            // empty creator
            creatorBuilder.setName("").setEmail("");
        }

        Creator creator = creatorBuilder.build();

        UploadVideoRequest.Builder videoReqBuilder = UploadVideoRequest.newBuilder();
        videoReqBuilder.setTitle(uploadVideoRequestDto.getTitle() != null ? uploadVideoRequestDto.getTitle() : "");
        videoReqBuilder.setDescription(uploadVideoRequestDto.getDescription() != null ? uploadVideoRequestDto.getDescription() : "");
        videoReqBuilder.setUrl(uploadVideoRequestDto.getUrl() != null ? uploadVideoRequestDto.getUrl() : "");
        // durationSeconds is Integer now; set 0 if null
        videoReqBuilder.setDurationSeconds(uploadVideoRequestDto.getDurationSeconds() != null ? uploadVideoRequestDto.getDurationSeconds() : 0);
        videoReqBuilder.setCreator(creator);

        UploadVideoRequest videoRequest = videoReqBuilder.build();

        Video video = stub.uploadVideo(videoRequest);
        VideoDto videoDto = mapper.fromVideoProtoToVideoDto(video);
        return videoDto;
    }

    public VideoDto getVideo(String videoId) {
        VideoIdRequest request = VideoIdRequest.newBuilder()
                .setId(videoId)
                .build();
        Video video = stub.getVideo(request);
        VideoDto videoDto = mapper.fromVideoProtoToVideoDto(video);
        return videoDto;
    }
}