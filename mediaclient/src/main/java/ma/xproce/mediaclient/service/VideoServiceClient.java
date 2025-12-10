package ma.xproce.mediaclient.service;

import ma.xproce.mediaappgrpc.proto.UploadVideoRequest;
import ma.xproce.mediaappgrpc.proto.Video;
import ma.xproce.mediaappgrpc.proto.VideoIdRequest;
import ma.xproce.mediaappgrpc.proto.VideoServiceGrpc;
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

    public VideoDto uploadVideo(UploadVideoRequest videoRequest) {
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